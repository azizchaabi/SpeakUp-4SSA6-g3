package com.speakup.oralpractice.exception;

// 503 : un microservice distant ne répond pas
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
