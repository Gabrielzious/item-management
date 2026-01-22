package com.itemmanagement.api.service.notification;

import com.itemmanagement.api.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


/**
 * Structural service for outgoing notifications (Email, SMS, Push).
 * Simulated delay represents network latency. Designed to be triggered 
 * asynchronously to avoid blocking the main execution flow.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void sendItemCreatedNotification(Item item) {
        log.debug("Sending notification for created item - id: {}, name: {}", item.getId(), item.getName());
        
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Notification interrupted for item - id: {}", item.getId());
        }
        
        log.debug("Notification sent successfully for item - id: {}", item.getId());
    }
}

