package com.example.springbootdemo.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a write would violate (or did violate) a DB constraint — unique, FK, not-null, etc. */
public class DataIntegrityException extends ApiException {
    public DataIntegrityException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
