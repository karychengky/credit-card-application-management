package com.project.cardapplication.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class ApiLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();

        response.setHeader("X-Request-ID", requestId);

        logger.info(
                "REQUEST | requestId={} | method={} | path={}",
                requestId,
                request.getMethod(),
                request.getRequestURI()
        );

        boolean completed = false;

        try {
            filterChain.doFilter(request, response);
            completed = true;
        } finally {

            long duration = System.currentTimeMillis() - startTime;

            logger.info(
                    "RESPONSE | requestId={} | path={} | status={} | duration={}ms | completed={}",
                    requestId,
                    request.getRequestURI(),
                    response.getStatus(),
                    duration,
                    completed
            );
        }
    }
}