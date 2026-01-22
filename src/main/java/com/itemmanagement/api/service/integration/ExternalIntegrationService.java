package com.itemmanagement.api.service.integration;

import com.itemmanagement.api.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


/**
 * Structural service for external system integration.
 * Currently simulates I/O overhead to demonstrate Virtual Thread efficiency.
 * In a production environment, this would implement REST or gRPC clients.
 */
@Service
public class ExternalIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(ExternalIntegrationService.class);

    public void integrateItem(Item item) {
        log.debug("Integrating item with external system - id: {}, name: {}", item.getId(), item.getName());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Integration interrupted for item - id: {}", item.getId());
        }
        
        log.debug("Item integrated successfully with external system - id: {}", item.getId());
    }
}

