package com.example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.http.MediaType;
import org.springframework.messaging.Message;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(
        properties = "spring.cloud.function.definition=processMessage",
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@EnableTestBinder
class MessageControllerTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private OutputDestination output;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void statusReturnsTopicNames() throws Exception {
        mockMvc.perform(get("/messages/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("running"))
                .andExpect(jsonPath("$.inputTopic").value("input-topic"))
                .andExpect(jsonPath("$.outputTopic").value("output-topic"));
    }

    @Test
    void publishSendsMessageToStream() throws Exception {
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("from-web"))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Sent to input-topic: from-web"));

        Message<byte[]> message = output.receive(1000, "output-topic");

        assertThat(message).isNotNull();
        assertThat(new String(message.getPayload(), StandardCharsets.UTF_8))
                .isEqualTo("Processed message: from-web");
    }
}
