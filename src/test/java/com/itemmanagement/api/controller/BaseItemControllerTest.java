package com.itemmanagement.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itemmanagement.api.security.JwtAuthenticationFilter;
import com.itemmanagement.api.security.JwtTokenProvider;
import com.itemmanagement.api.security.SecurityConfig;
import com.itemmanagement.api.service.ItemService;
import com.itemmanagement.api.service.ItemProcessingService;
import com.itemmanagement.api.service.integration.ExternalIntegrationService;
import com.itemmanagement.api.service.notification.NotificationService;
import com.itemmanagement.api.dto.ItemResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(
    controllers = ItemController.class,
    excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.hateoas.HypermediaAutoConfiguration.class
    }
)
@org.springframework.test.context.ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
public abstract class BaseItemControllerTest {
    @MockBean
    protected JwtTokenProvider jwtTokenProvider;

    @MockBean
    protected JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    protected org.springframework.security.core.userdetails.UserDetailsService userDetailsService;
    @Autowired
    protected MockMvc mockMvc;
    @MockBean
    protected ItemService itemService;
    @MockBean
    protected ItemProcessingService itemProcessingService;
    @MockBean
    protected ExternalIntegrationService externalIntegrationService;
    @MockBean
    protected NotificationService notificationService;

    @Autowired
    protected ObjectMapper objectMapper;
}