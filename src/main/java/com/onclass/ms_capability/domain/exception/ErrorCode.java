package com.onclass.ms_capability.domain.exception;

public enum ErrorCode {
    CAPABILITY_ALREADY_EXISTS("SE_001", "Capability name already exists", 409),
    INVALID_TECHNOLOGY_COUNT("SE_002", "A capability must have between 3 and 20 technologies", 400),
    DUPLICATE_TECHNOLOGIES("SE_003", "Technologies list cannot contain duplicate IDs", 400),
    ASSOCIATE_TECHNOLOGY_ERROR("SE004", "Error associating technologies in technology service", 500),
    INTERNAL_SERVER_ERROR("SE005", "Unexpected internal server error", 500),
    VALIDATION_ERROR("SE_006", "Validation error", 400),
    TECHNOLOGY_SERVICE_UNAVAILABLE("SE007", "Technology service is currently unavailable", 503),
    INVALID_PAGINATION_PARAMS("SE008", "Page must be >= 0 and size must be > 0", 400),
    INVALID_SORT_PARAMS("SE009", "Invalid sortBy value(name, technologyCount) or sortDirection(ASC, DESC)", 400),
    RETRIEVE_TECHNOLOGIES_ERROR("SE010", "Error retrieving technology", 500),
    CAPABILITY_NOT_FOUND("SE011", "Capability don't exists", 400),
    INVALID_BOOTCAMP_ID("SE012", "Invalid bootcamp id param", 400),
    ERROR_DELETE_TECHNOLOGIES("SE012", "Error deleting in technology service", 500);


    private final String code;
    private final String message;
    private final int statusCode;

    ErrorCode(String code, String message, int statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getStatusCode() {
        return statusCode;
    }
}