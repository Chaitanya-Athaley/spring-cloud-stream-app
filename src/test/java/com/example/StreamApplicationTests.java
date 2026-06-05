package com.example;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.GenericMessage;

@SpringBootTest(
        properties = "spring.cloud.function.definition=processMessage",
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@EnableTestBinder
class StreamApplicationTests {

    @Autowired
    private InputDestination input;

    @Autowired
    private OutputDestination output;

    @Test
    void processMessageFromInputTopicToOutputTopic() {
        input.send(new GenericMessage<>("hello".getBytes(StandardCharsets.UTF_8)), "input-topic");

        Message<byte[]> message = output.receive(1000, "output-topic");

        assertThat(message).isNotNull();
        assertThat(new String(message.getPayload(), StandardCharsets.UTF_8))
                .isEqualTo("Processed message: hello");
    }
}
