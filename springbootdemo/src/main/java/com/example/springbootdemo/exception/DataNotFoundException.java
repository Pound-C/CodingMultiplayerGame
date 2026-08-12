package com.example.springbootdemo.exception;

import org.springframework.http.HttpStatus;

public class DataNotFoundException extends ApiException {
    public DataNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
