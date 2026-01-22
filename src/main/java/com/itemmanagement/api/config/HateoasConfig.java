package com.itemmanagement.api.config;

import com.itemmanagement.api.assembler.ItemResourceAssembler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Configuration for HATEOAS components.
 * Creates ItemResourceAssembler as a bean to allow mocking in tests.
 * 
 * This configuration is excluded from test profile to allow mocking.
 */
@Configuration
@Profile("!test")
public class HateoasConfig {

    @Bean
    @ConditionalOnMissingBean(name = "itemResourceAssembler")
    public ItemResourceAssembler itemResourceAssembler() {
        return new ItemResourceAssembler();
    }
}

