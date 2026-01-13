package com.hackerrank.sample.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Filter responsible for setting up MDC context for request tracing.
 * Automatically generates requestId and extracts itemId from URL path variables.
 * This centralizes the MDC management logic, eliminating boilerplate from controllers.
 */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final String REQUEST_ID = "requestId";
    private static final String ITEM_ID = "itemId";
    
    // Pattern to match /item/{id} paths
    private static final Pattern ITEM_ID_PATTERN = Pattern.compile("/item/(\\d+)");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        String requestPath = request.getRequestURI();
        
        try {
            // Set requestId in MDC for all logs in this request
            MDC.put(REQUEST_ID, requestId);
            
            // Extract itemId from URL if present (e.g., /item/123)
            String itemId = extractItemIdFromPath(requestPath);
            if (itemId != null) {
                MDC.put(ITEM_ID, itemId);
            }
            
            filterChain.doFilter(request, response);
        } finally {
            // Always clear MDC to prevent context leakage between requests
            MDC.clear();
        }
    }

    /**
     * Extracts item ID from URL path patterns like /item/{id}
     * 
     * @param path the request path
     * @return the item ID if found, null otherwise
     */
    private String extractItemIdFromPath(String path) {
        Matcher matcher = ITEM_ID_PATTERN.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
