package com.itemmanagement.api.service;

import com.itemmanagement.api.model.Item;
import com.itemmanagement.api.service.integration.ExternalIntegrationService;
import com.itemmanagement.api.service.notification.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ItemProcessingService {

    private static final Logger log = LoggerFactory.getLogger(ItemProcessingService.class);
    private final ExternalIntegrationService externalIntegrationService;
    private final NotificationService notificationService;

    public ItemProcessingService(ExternalIntegrationService externalIntegrationService,
                                 NotificationService notificationService) {
        this.externalIntegrationService = externalIntegrationService;
        this.notificationService = notificationService;
    }

    @Async("taskExecutor")
    public void processItemCreated(Item item, String requestId) {
        executeAsync(requestId, "post-processing for created item", item.getId(), () -> {
            externalIntegrationService.integrateItem(item);
            invalidateCache(item.getId());
            notificationService.sendItemCreatedNotification(item);
        });
    }

    @Async("taskExecutor")
    public void processItemDeleted(Long itemId, String requestId) {
        executeAsync(requestId, "post-processing for deleted item", itemId, () -> {
            invalidateCache(itemId);
            cleanupRelatedResources(itemId);
        });
    }

    @Async("taskExecutor")
    public void processBatchDeletion(long countBefore, String requestId) {
        executeAsync(requestId, "batch deletion post-processing", countBefore, () -> {
            invalidateAllCache();
            cleanupAllRelatedResources();
        });
    }

    private void executeAsync(String requestId, String actionName, Object id, Runnable task) {
        try {
            log.info("Starting async {} - id: {}", actionName, id);
            task.run();
            log.info("Completed async {} - id: {}", actionName, id);
        } catch (Exception e) {
            log.error("Error during async {} - id: {}", actionName, id, e);
            throw e;
        }
    }

    private void invalidateCache(Long itemId) {
        log.debug("Invalidating cache for item - id: {}", itemId);
    }

    private void invalidateAllCache() {
        log.debug("Invalidating all item cache");
    }

    private void cleanupRelatedResources(Long itemId) {
        log.debug("Cleaning up related resources for item - id: {}", itemId);
    }

    private void cleanupAllRelatedResources() {
        log.debug("Cleaning up all related resources");
    }
}

