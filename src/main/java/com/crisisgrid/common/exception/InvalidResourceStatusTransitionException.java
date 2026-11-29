package com.crisisgrid.common.exception;

public class InvalidResourceStatusTransitionException extends RuntimeException {

    public InvalidResourceStatusTransitionException(String message) {
        super(message);
    }
}