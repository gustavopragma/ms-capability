package com.onclass.ms_capability.infrastructure;

import com.onclass.ms_capability.application.usecase.*;
import com.onclass.ms_capability.domain.exception.BusinessException;
import com.onclass.ms_capability.domain.exception.ErrorCode;
import com.onclass.ms_capability.domain.model.Capability;
import com.onclass.ms_capability.domain.model.Technology;
import com.onclass.ms_capability.infrastructure.adapter.rest.dto.AssociateBootcampRequestDto;
import com.onclass.ms_capability.infrastructure.adapter.rest.dto.RegisterCapabilityRequestDto;
import com.onclass.ms_capability.infrastructure.adapter.rest.mapper.CapabilityRestMapper;
import com.onclass.ms_capability.infrastructure.exceptionHandler.GlobalErrorWebExceptionHandler;
import com.onclass.ms_capability.infrastructure.handler.CapabilityHandler;
import com.onclass.ms_capability.infrastructure.router.CapabilityRouter;
import com.onclass.ms_capability.infrastructure.validation.ValidationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({
    CapabilityRouter.class,
    CapabilityHandler.class,
    CapabilityRestMapper.class,
    ValidationDto.class,
    GlobalErrorWebExceptionHandler.class,
    WebProperties.Resources.class
})
public class CapabilityRouterTest {

    private static final String REGISTER_CAPABILITY_PATH = "/api/v1/capabilities";
    private static final String GET_CAPABILITIES_PATH = "/api/v1/capabilities";
    private static final String ASSOCIATE_BOOTCAMP_PATH = "/api/v1/capabilities/associate-bootcamp";
    private static final String DELETE_BY_CAPABILITIES = "/api/v1/technologies/delete-by-capabilities";

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ListCapabilitiesUseCase listCapabilitiesUseCase;

    @MockitoBean
    private ListCapabilitiesByBootcampUseCase listCapabilitiesByBootcampUseCase;

    @MockitoBean
    private RegisterCapabilityUseCase registerCapabilityUseCase;

    @MockitoBean
    private AssociateBootcampCapabilitiesUseCase associateBootcampCapabilitiesUseCase;

    @MockitoBean
    private DeleteCapabilitiesByBootcampUseCase deleteCapabilitiesByBootcampUseCase;

    @MockitoBean
    private TransactionalOperator transactionalOperator;

    @BeforeEach
    void setUp() {
        when(transactionalOperator.transactional(any(Mono.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registerCapabilitySuccess() {
        RegisterCapabilityRequestDto request = new RegisterCapabilityRequestDto(
            "Backend Java",
            "Desarrollo de APIs reactivas",
            List.of(1L, 2L, 3L)
        );
        Capability savedCapability = new Capability(
            1L,
            "Backend Java",
            "Desarrollo de APIs reactivas",
            List.of(1L, 2L, 3L)
        );

        when(registerCapabilityUseCase.registerCapability(any(Capability.class)))
            .thenReturn(Mono.just(savedCapability));

        webTestClient.post()
            .uri(REGISTER_CAPABILITY_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id").isEqualTo(1)
            .jsonPath("$.name").isEqualTo("Backend Java");
    }

    @Test
    void errorWhenBusinessExceptionOccurs() {
        RegisterCapabilityRequestDto request = new RegisterCapabilityRequestDto(
            "Backend Java",
            "Desarrollo de APIs reactivas",
            List.of(1L, 2L, 3L)
        );

        ErrorCode expectedError = ErrorCode.CAPABILITY_ALREADY_EXISTS;

        when(registerCapabilityUseCase.registerCapability(any(Capability.class)))
            .thenReturn(Mono.error(new BusinessException(expectedError)));

        webTestClient.post()
            .uri(REGISTER_CAPABILITY_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(expectedError.getStatusCode())
            .expectBody()
            .jsonPath("$.statusCode").isEqualTo(expectedError.getStatusCode())
            .jsonPath("$.code").isEqualTo(expectedError.getCode());
    }

    @Test
    void getCapabilitiesSuccess() {
        List<Capability> capabilities = List.of(
            new Capability(
                "Backend Java",
                1L,
                "APIs reactivas",
                null,
                List.of(
                    new Technology(1L, "Java"),
                    new Technology(2L, "WebFlux")
                )
            )
        );

        when(listCapabilitiesUseCase.getCapabilities(0, 10, "name", "ASC"))
            .thenReturn(Flux.fromIterable(capabilities));

        webTestClient.get()
            .uri(uriBuilder -> uriBuilder
                .path(GET_CAPABILITIES_PATH)
                .queryParam("page", 0)
                .queryParam("size", 10)
                .queryParam("sortBy", "name")
                .queryParam("sortDirection", "ASC")
                .build()
            )
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.length()").isEqualTo(1)
            .jsonPath("$[0].name").isEqualTo("Backend Java");
    }

    @Test
    void errorWhenPaginationParamsAreIncorrect() {
        ErrorCode expectedError = ErrorCode.INVALID_PAGINATION_PARAMS;

        webTestClient.get()
            .uri("/api/v1/capabilities?page=abc&size=10")
            .exchange()
            .expectStatus().isEqualTo(expectedError.getStatusCode())
            .expectBody()
            .jsonPath("$.code").isEqualTo(expectedError.getCode());
    }

    @Test
    void associateBootcampSuccess() {
        AssociateBootcampRequestDto request = new AssociateBootcampRequestDto(1L, List.of(1L, 2L));

        when(associateBootcampCapabilitiesUseCase.associate(1L, List.of(1L, 2L)))
            .thenReturn(Mono.empty());

        webTestClient.post()
            .uri(ASSOCIATE_BOOTCAMP_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isOk();
    }

    @Test
    void getCapabilitiesByBootcampIdSuccess() {
        List<Capability> capabilities = List.of(
            new Capability( "Backend Java", 1L, "APIs", null, List.of())
        );

        when(listCapabilitiesByBootcampUseCase.getCapabilitiesByBootcampId(1L))
            .thenReturn(Flux.fromIterable(capabilities));

        webTestClient.get()
            .uri("/api/v1/capabilities/by-bootcamp/{bootcampId}", 1L)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.length()").isEqualTo(1)
            .jsonPath("$[0].id").isEqualTo(1);
    }

    @Test
    void deleteByBootcampIdSuccess() {
        when(deleteCapabilitiesByBootcampUseCase.deleteByBootcampId(1L))
            .thenReturn(Mono.empty());

        webTestClient.delete()
            .uri("/api/v1/capabilities/by-bootcamp/{bootcampId}", 1L)
            .exchange()
            .expectStatus().isNoContent();
    }
}
