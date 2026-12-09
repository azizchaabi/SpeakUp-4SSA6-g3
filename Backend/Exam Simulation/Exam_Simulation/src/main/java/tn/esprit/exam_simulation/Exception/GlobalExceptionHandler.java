package tn.esprit.exam_simulation.Exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, Object>> handleUnavailable(
            RetryableException ex) {

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "AI Speech Analysis est indisponible ou ne répond pas à temps."
        );
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            FeignException.NotFound ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "La ressource demandée est introuvable."
        );
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> handleDecodeException(
            DecodeException ex) {

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "La réponse de AI Speech Analysis est invalide."
        );
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeignException(
            FeignException ex) {

        if (ex.status() == 400 || ex.status() == 422) {
            return buildResponse(
                    HttpStatus.BAD_REQUEST,
                    "Les données envoyées sont invalides."
            );
        }

        if (ex.status() == 503) {
            return buildResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI Speech Analysis est indisponible."
            );
        }

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "Erreur de communication avec AI Speech Analysis."
        );
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String message) {

        return ResponseEntity.status(status).body(
                Map.of(
                        "status", status.value(),
                        "error", status.getReasonPhrase(),
                        "message", message
                )
        );
    }
}