package com.piyush.miniPaymentService.component;

import com.piyush.miniPaymentService.services.RateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.Principal;

@Component
@Order(1)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final org.slf4j.Logger logger =
            org.slf4j.LoggerFactory.getLogger(RateLimitFilter.class);

    @Autowired
    private RateLimiterService rateLimiterService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Principal username = request.getUserPrincipal();
        if (username != null){
            String endpoint = request.getRequestURI().replaceAll(".*/", "");
            String userId = username.getName();
            String uri = request.getRequestURI();

            logger.debug("Rate limit check — URI: {}, endpoint: {}", uri, endpoint);

            if (!rateLimiterService.tryConsume(userId, endpoint)){
                logger.warn("Rate limit EXCEEDED — user: {}, endpoint: {}", userId, endpoint);
                response.setStatus(429);
                response.setContentType("application/json");
                response.addHeader("Retry-after", "60");
                response.getWriter().write(
                        "{\"error\":\"Rate limit exceeded\",\"retryAfter\":60}"
                );
                return;
            }

        }
        filterChain.doFilter(request, response);
    }


}
