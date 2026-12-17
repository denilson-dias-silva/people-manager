package com.peoplemanager.peopleapi.exception;

public class ResetPasswordException extends RuntimeException {
    public ResetPasswordException(String message) {
        super(message);
    }
}