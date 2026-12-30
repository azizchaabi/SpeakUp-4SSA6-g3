package tn.esprit.evaluation_feedback.client;

import tn.esprit.evaluation_feedback.exception.RemoteServiceException;
import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class OralPracticeFallback implements FallbackFactory<OralPracticeClient> {

    @Override
    public OralPracticeClient create(Throwable cause) {
        return userId -> {
            boolean badResponse = cause instanceof DecodeException
                    || (cause instanceof FeignException e && e.status() >= 500 && e.status() != 503);
            throw new RemoteServiceException(
                    badResponse ? HttpStatus.BAD_GATEWAY : HttpStatus.SERVICE_UNAVAILABLE,
                    "Oral Practice est indisponible, réessayez plus tard");
        };
    }
}
