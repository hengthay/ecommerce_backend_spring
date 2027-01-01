package com.hengthay.ecommercebackendspring.rateLimit;

import com.hengthay.ecommercebackendspring.config.ErrorDto;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    private final RateLimitConfig rateLimitConfig;
    private final ObjectMapper objectMapper;

    // Only apply rate limit on api endpoints
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/")
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Get client IP
        String clientIp = request.getRemoteAddr();

        // Identify the correct policy and register
        RateLimitPolicy policy = rateLimitConfig.getPolicy(
                request.getMethod(),
                request.getRequestURI()
        );

        // Check and consume one token in use
        ConsumptionProbe probe = rateLimitService.consume(
                clientIp,
                policy
        );

        // Add rate-limit information to response header
        response.setHeader(
                "X-RateLimit-Limit",
                String.valueOf(policy.getCapacity())
        );

        response.setHeader(
                "X-RateLimit-Limit",
                String.valueOf(probe.getRemainingTokens())
        );

        // Allow request if a token is available
        if(probe.isConsumed()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Calculate retry time in seconds
        long retryAfter = Math.max(
                1,
                (long) Math.ceil(
                        probe.getNanosToWaitForRefill() / 1_000_000_000.0
                )
        );

        // Return HTTP 429
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");

        response.setHeader(
                "Retry-After",
                String.valueOf(retryAfter)
        );

        ErrorDto error = new ErrorDto(
                429,
                "Too many requests. Please try again later.",
                null,
                Instant.now()
        );

        objectMapper.writeValue(
                response.getOutputStream(),
                error
        );
    }
}
