package com.zkxproject.project_display.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

    private final HttpStatus httpStatus;
    public BusinessException(HttpStatus httpStatus,String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return this.httpStatus;
    }

    public HttpStatus getStatus() {
        return this.httpStatus;
    }
}
