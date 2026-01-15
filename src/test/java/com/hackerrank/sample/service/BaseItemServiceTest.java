package com.hackerrank.sample.service;

import com.hackerrank.sample.builder.ItemTestBuilder;
import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import com.hackerrank.sample.security.JwtAuthenticationFilter;
import com.hackerrank.sample.security.JwtTokenProvider;
import com.hackerrank.sample.service.validator.ItemValidator;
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