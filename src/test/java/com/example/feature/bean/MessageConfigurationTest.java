package com.example.feature.bean;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class MessageConfigurationTest {

    @Test
    void registersMessageBeanAndRunsItsLifecycle() {
        try (var context = new AnnotationConfigApplicationContext(MessageConfiguration.class)) {
            var message = context.getBean("helloWorldBean", Message.class);
            assertNotNull(message);
            message.hi();
        }
    }

    @Test
    void mainRunsAndClosesTheDemoContext() {
        MessageApplication.main(new String[0]);
    }
}

