package com.company.andy.common.exception;

public enum BusinessErrorCode implements ErrorCode {

    EQUIPMENT_NAME_ALREADY_EXISTS;

    @Override
    public String getStringCode() {
        return this.name();
    }

    @Override
    public int getStatus() {
        return 409; // All business error codes return 409, which means business rule violation.
    }
}
