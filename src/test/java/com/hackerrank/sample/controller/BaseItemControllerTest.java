package com.hackerrank.sample.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.sample.service.ItemService;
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
    @Autowired protected ObjectMapper objectMapper;
}