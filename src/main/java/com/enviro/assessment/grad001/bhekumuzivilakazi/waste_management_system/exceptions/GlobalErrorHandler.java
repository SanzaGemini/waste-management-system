package com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.enviro.assessment.grad001.bhekumuzivilakazi.waste_management_system.response.ApiResponse;

@RestControllerAdvice
public class GlobalErrorHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFoundException(NotFoundException eNotFoundException) {
        return NotFoundException.handleNotFoundException(eNotFoundException);
    }

    
}
