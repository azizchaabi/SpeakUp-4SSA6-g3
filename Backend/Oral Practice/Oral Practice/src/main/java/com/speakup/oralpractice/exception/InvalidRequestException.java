package com.speakup.oralpractice.exception;

// 400 : requête refusée par AI Speech Analysis
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
