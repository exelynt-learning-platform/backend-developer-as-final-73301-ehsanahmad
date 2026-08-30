package com.exelynt.booking.exception;

/** Thrown when an authenticated user attempts an action they don't own/have rights to. */
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
