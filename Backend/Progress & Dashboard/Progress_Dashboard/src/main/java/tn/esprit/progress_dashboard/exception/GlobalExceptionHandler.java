package tn.esprit.progress_dashboard.exception;

import feign.FeignException;
import feign.RetryableException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

        // Unavailable / no LoadBalancer instance / connection failure / gateway timeout -> 503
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

        // Preserve client/business HTTP status codes (4xx) and other valid remote status codes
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
        body.put("remoteService", remoteService);
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }

    private String resolveRemoteServiceName(String uri) {
        if (uri != null && uri.startsWith("/api/exam-history")) {
            return "exam-simulation";
        }
        if (uri != null && uri.startsWith("/api/oral-history")) {
            return "oral-practice";
        }
        return "distant";
    }
}
