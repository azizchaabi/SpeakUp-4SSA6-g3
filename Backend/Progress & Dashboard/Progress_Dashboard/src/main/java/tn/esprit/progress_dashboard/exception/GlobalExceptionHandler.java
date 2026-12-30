package tn.esprit.progress_dashboard.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage(),
                null,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(BusinessConflictException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessConflict(
            BusinessConflictException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage(),
                null,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            BadRequestException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getMessage(),
                null,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(err.getField(), err.getDefaultMessage());
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", "Erreur de validation des données fournies.");
        body.put("details", fieldErrors);
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> handleFeignDecodeException(
            DecodeException ex,
            HttpServletRequest request
    ) {
        String serviceName = resolveRemoteServiceName(request.getRequestURI());
        log.error("[OpenFeign] Unreadable JSON response from '{}' on {}: {}",
                serviceName, request.getRequestURI(), ex.getMessage());

        return buildErrorResponse(
                HttpStatus.BAD_GATEWAY,
                "Bad Gateway",
                "Réponse JSON illisible ou incompatible reçue du microservice " + serviceName + ".",
                serviceName,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, Object>> handleFeignRetryableException(
            RetryableException ex,
            HttpServletRequest request
    ) {
        String serviceName = resolveRemoteServiceName(request.getRequestURI());
        log.error("[OpenFeign] Service '{}' unreachable or timed out on {}: {}", serviceName, request.getRequestURI(), ex.getMessage());

        return buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service Unavailable",
                "Le microservice " + serviceName + " est temporairement indisponible ou n'a pas répondu dans le délai imparti.",
                serviceName,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeignException(
            FeignException ex,
            HttpServletRequest request
    ) {
        String serviceName = resolveRemoteServiceName(request.getRequestURI());
        int remoteStatus = ex.status();

        if (remoteStatus <= 0
                || remoteStatus == HttpStatus.SERVICE_UNAVAILABLE.value()
                || remoteStatus == HttpStatus.BAD_GATEWAY.value()
                || remoteStatus == HttpStatus.GATEWAY_TIMEOUT.value()) {
            log.error("[OpenFeign] Service '{}' unavailable (remoteStatus={}) on {}: {}",
                    serviceName, remoteStatus, request.getRequestURI(), ex.getMessage());
            return buildErrorResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service Unavailable",
                    "Le microservice " + serviceName + " est actuellement inaccessible. Veuillez réessayer ultérieurement.",
                    serviceName,
                    request.getRequestURI()
            );
        }

        HttpStatus resolvedStatus = HttpStatus.resolve(remoteStatus);
        if (resolvedStatus == null) {
            resolvedStatus = HttpStatus.BAD_GATEWAY;
        }

        log.warn("[OpenFeign] Remote service '{}' returned HTTP {} on {}: {}",
                serviceName, resolvedStatus.value(), request.getRequestURI(), ex.getMessage());

        String detailMessage = ex.contentUTF8();
        String message = (detailMessage != null && !detailMessage.isBlank())
                ? "Erreur retournée par le microservice " + serviceName + " (HTTP " + resolvedStatus.value() + ") : " + detailMessage
                : "Erreur retournée par le microservice " + serviceName + " (HTTP " + resolvedStatus.value() + ").";

        return buildErrorResponse(
                resolvedStatus,
                resolvedStatus.getReasonPhrase(),
                message,
                serviceName,
                request.getRequestURI()
        );
    }

    @ExceptionHandler({ConnectException.class, SocketTimeoutException.class})
    public ResponseEntity<Map<String, Object>> handleNetworkExceptions(
            Exception ex,
            HttpServletRequest request
    ) {
        String serviceName = resolveRemoteServiceName(request.getRequestURI());
        log.error("[OpenFeign] Network/timeout error calling '{}' on {}: {}", serviceName, request.getRequestURI(), ex.getMessage());

        return buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service Unavailable",
                "Impossible de communiquer avec le microservice " + serviceName + " (erreur réseau ou délai dépassé).",
                serviceName,
                request.getRequestURI()
        );
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status,
            String error,
            String message,
            String remoteService,
            String path
    ) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        if (remoteService != null) {
            body.put("remoteService", remoteService);
        }
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }

    private String resolveRemoteServiceName(String uri) {
        if (uri != null && (uri.startsWith("/api/exam-history") || uri.startsWith("/api/goals"))) {
            return "exam-simulation";
        }
        if (uri != null && uri.startsWith("/api/oral-history")) {
            return "oral-practice";
        }
        return "distant";
    }
}
