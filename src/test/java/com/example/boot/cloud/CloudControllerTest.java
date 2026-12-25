package com.example.boot.cloud;

import com.example.boot.kafka.KafkaProducer;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CloudControllerTest {

    private HttpServer server;
    private TypicodeProperties properties;
    private KafkaProducer kafkaProducer;
    private CloudController controller;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        properties = new TypicodeProperties();
        properties.setHost("http://127.0.0.1:" + server.getAddress().getPort());
        kafkaProducer = mock(KafkaProducer.class);
        controller = new CloudController(kafkaProducer, properties);
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void restConvertsRemotePostsToList() {
        respond(200, "[{\"id\":1,\"userId\":\"2\",\"title\":\"hello\",\"body\":\"world\"}]");

        var result = controller.rest();

        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getId());
        assertEquals("world", result.getFirst().getBody());
    }

    @Test
    void restReturnsEmptyListWhenRemoteBodyIsEmpty() {
        respond(204, "");

        assertEquals(java.util.List.of(), controller.rest());
    }

    @Test
    void kafkaEndpointDelegatesMessage() {
        controller.sendMessage();

        verify(kafkaProducer).sendMessage("Kafka says hello");
    }

    private void respond(int status, String body) {
        server.createContext("/posts", exchange -> {
            var bytes = body.getBytes(StandardCharsets.UTF_8);
            if (status == 204) {
                exchange.sendResponseHeaders(status, -1);
            } else {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(status, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
            exchange.close();
        });
        server.start();
    }
}

