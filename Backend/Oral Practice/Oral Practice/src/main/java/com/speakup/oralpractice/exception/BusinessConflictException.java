package com.speakup.oralpractice.exception;

// 409 : une règle métier est violée
public class BusinessConflictException extends RuntimeException {

    public BusinessConflictException(String message) {
        super(message);
    }
}
