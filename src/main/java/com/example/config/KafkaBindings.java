package com.example.config;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import com.example.processor.MessageProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaBindings {
    private static final Logger log = LoggerFactory.getLogger(KafkaBindings.class);
    private final AtomicLong sampleCounter = new AtomicLong();

    @Bean
    public Function<String, String> processMessage(MessageProcessor messageProcessor) {
        return messageProcessor::processMessage;
    }

    @Bean
    public Supplier<String> sampleSupplier() {
        return () -> "Sample message " + sampleCounter.incrementAndGet() + " at " + Instant.now();
    }

    @Bean
    public Consumer<String> logOutput() {
        return message -> log.info("Consumed from output-topic: {}", message);
    }
}
