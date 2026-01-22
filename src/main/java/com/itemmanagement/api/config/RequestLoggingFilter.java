package com.itemmanagement.api.config;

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

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final String REQUEST_ID = "requestId";
    private static final String ITEM_ID = "itemId";
    private static final Pattern ITEM_ID_PATTERN = Pattern.compile("/item/(\\d+)");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        String requestPath = request.getRequestURI();
        
        try {
            MDC.put(REQUEST_ID, requestId);
            
            String itemId = extractItemIdFromPath(requestPath);
            if (itemId != null) {
                MDC.put(ITEM_ID, itemId);
            }
            
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    private String extractItemIdFromPath(String path) {
        Matcher matcher = ITEM_ID_PATTERN.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
