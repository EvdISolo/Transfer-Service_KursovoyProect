package com.example.transferservice.OperationLogger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class OperationLogger {
    private static final Logger log = LoggerFactory.getLogger(OperationLogger.class);

    public void logOperation(String operationId, String message) {
        log.info("Operation {}: {}", operationId, message);
    }

    public void logError(String operationId, String errorMessage) {
        log.error("Operation {} ERROR: {}", operationId, errorMessage);
    }
}
