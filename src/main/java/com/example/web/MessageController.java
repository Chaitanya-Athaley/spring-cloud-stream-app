package com.example.web;

import java.util.Map;

import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
public class MessageController {
    private static final String MANUAL_PRODUCER_BINDING = "manualProducer-out-0";

    private final StreamBridge streamBridge;

    public MessageController(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of(
                "status", "running",
                "inputTopic", "input-topic",
                "outputTopic", "output-topic"
        );
    }

    @PostMapping
    public ResponseEntity<String> publish(@RequestBody String message) {
        if (!StringUtils.hasText(message)) {
            return ResponseEntity.badRequest().body("Message body must not be blank.");
        }

        boolean sent = streamBridge.send(MANUAL_PRODUCER_BINDING, message.trim());
        if (!sent) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Message could not be sent.");
        }

        return ResponseEntity.accepted().body("Sent to input-topic: " + message.trim());
    }
}
