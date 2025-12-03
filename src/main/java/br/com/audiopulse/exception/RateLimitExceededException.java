package br.com.audiopulse.exception;

import io.github.bucket4j.Bucket;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
public class RateLimitExceededException extends RuntimeException {

    private final Bucket bucket;

    public RateLimitExceededException(String message, Bucket bucket) {
        super(message);
        this.bucket = bucket;
    }

    public Bucket getBucket() {
        return this.bucket;
    }
}
