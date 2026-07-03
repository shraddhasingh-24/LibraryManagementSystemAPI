package com.userauthproject.api.controller;
import com.userauthproject.api.dto.ErrorResponse;
import com.userauthproject.api.dto.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<StandardResponse> handleException(IllegalArgumentException ex) {

        StandardResponse response = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();
        status.put("statusCode", -1);
        status.put("statusMessage", ex.getMessage());

        response.setStatus(status);
        response.setDetails(null);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
