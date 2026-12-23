package com.company.andy.common.exception;

// 400: Bad request
// 401: Authentication failed
// 403: Authorization failed
// 404: Not found
// 409: Conflict
// 429: Too many requests
// 500: System error
public enum CommonErrorCode implements ErrorCode {
    BAD_REQUEST(400),
    AUTHENTICATION_FAILED(401),
    ACCESS_DENIED(403),
    NOT_FOUND(404),
    METHOD_NOT_ALLOWED(405),
    CONFLICT(409),
    NOT_SAME_ORG(409),
    TOO_MANY_REQUESTS(429),
    SYSTEM_ERROR(500);

    private final int status;

    CommonErrorCode(int status) {
        this.status = status;
    }

    @Override
    public String getStringCode() {
        return this.name();
    }

    @Override
    public int getStatus() {
        return this.status;
    }
}
