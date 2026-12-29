package com.senla.test.exception;

public class ForeignServiceException extends RuntimeException {
    public ForeignServiceException(String message) {
        super(message);
    }
}
