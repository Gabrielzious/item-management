package com.itemmanagement.api.service;

import com.itemmanagement.api.builder.ItemTestBuilder;
import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.mapper.ItemMapper;
import com.itemmanagement.api.model.Item;
import com.itemmanagement.api.repository.ItemRepository;
import com.itemmanagement.api.security.JwtAuthenticationFilter;
import com.itemmanagement.api.security.JwtTokenProvider;
import com.itemmanagement.api.service.validator.ItemValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;

@ExtendWith(MockitoExtension.class)
public abstract class BaseItemServiceTest {

    @MockBean
    protected JwtTokenProvider jwtTokenProvider;

    @MockBean
    protected JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    protected org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    @Mock
    protected ItemRepository itemRepository;

    @Mock
    protected ItemMapper itemMapper;

    @Mock
    protected ItemValidator itemValidator;

    @Mock
    protected ItemProcessingService itemProcessingService;

    @InjectMocks
    protected ItemServiceImpl itemService;

    protected ItemRequestDTO defaultRequest;
    protected Item defaultEntity;

    @BeforeEach
    void setUp() {
        ItemTestBuilder builder = ItemTestBuilder.unusedItem();
        defaultRequest = builder.buildRequestDTO();
        defaultEntity = builder.buildEntity();
    }
}