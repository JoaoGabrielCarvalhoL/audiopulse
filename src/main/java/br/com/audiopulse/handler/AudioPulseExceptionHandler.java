package br.com.audiopulse.handler;

import br.com.audiopulse.exception.BusinessException;
import br.com.audiopulse.exception.RateLimitExceededException;
import br.com.audiopulse.exception.response.ExceptionResponse;
import io.github.bucket4j.Bucket;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class AudioPulseExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ExceptionResponse> handleBusinessException(BusinessException exception) {
        ExceptionResponse response = new ExceptionResponse("UNPROCESSABLE_ENTITY", exception.getMessage(),
                HttpStatus.UNPROCESSABLE_ENTITY.value(), LocalDateTime.now());
        return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ExceptionResponse> handleRateLimitExceededException(RateLimitExceededException exception) {
        Bucket bucket = exception.getBucket();
        long remainingTokens = bucket.getAvailableTokens();
        long resetSeconds = 60;

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("X-Rate-Limit-Limit", "5");
        httpHeaders.add("X-Rate-Limit-Remaining", String.valueOf(remainingTokens));
        httpHeaders.add("X-Rate-Limit-Reset", String.valueOf(resetSeconds));

        ExceptionResponse response = new ExceptionResponse("TOO_MANY_REQUESTS", exception.getMessage(),
                HttpStatus.TOO_MANY_REQUESTS.value(), LocalDateTime.now());
        return new ResponseEntity<>(response, httpHeaders, HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        List<FieldError> fields = ex.getFieldErrors();
        for (FieldError field : fields) {
            errors.put(field.getField(), field.getDefaultMessage());
        }
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleException(Exception exception) {
        ExceptionResponse response = new ExceptionResponse("Internal Server Error", exception.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(), LocalDateTime.now());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
