package com.example.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MessageProcessor {
    private static final Logger log = LoggerFactory.getLogger(MessageProcessor.class);

    public String processMessage(String message) {
        String processedMessage = "Processed message: " + message;
        log.info("Processed Kafka message: {}", processedMessage);
        return processedMessage;
    }
}
