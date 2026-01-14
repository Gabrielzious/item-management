package com.hackerrank.sample.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.sample.service.ItemService;
import com.hackerrank.sample.service.ItemProcessingService;
import com.hackerrank.sample.service.integration.ExternalIntegrationService;
import com.hackerrank.sample.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ItemController.class)
public abstract class BaseItemControllerTest {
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