package br.com.audiopulse.filter;

import br.com.audiopulse.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket create() {
        logger.info("Creating a bucket with a limit of 5 requests per minute.");
        Bandwidth limit = Bandwidth.classic(5,
                Refill.intervally(5, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!request.getRequestURI().startsWith("/video") || !request.getRequestURI().startsWith("/audio")) {
            filterChain.doFilter(request, response);
        }

        String ip = request.getRemoteAddr();

        Bucket bucket = buckets.computeIfAbsent(ip, key -> create());

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            logger.warn("The user {} has no more tokens available to realize request on URI {}.", ip,
                    request.getRequestURI());
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            throw new RateLimitExceededException("Request limit reached. Please try again in a few moments.", bucket);
        }
    }
}
