package com.zkxproject.project_display.exception;

import com.zkxproject.project_display.common.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e) {
        int code =e.getHttpStatus().value();

        return ResponseEntity
                .status(e.getHttpStatus())
                .body(new Result<>(code,e.getMessage(),null));
    }
}
