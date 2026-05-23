package com.nuaa.uav.fpm.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationListenerTest {

    @Test
    void onMessageShouldForwardPayloadToSse() throws Exception {
        NotificationSseService sseService = mock(NotificationSseService.class);
        ObjectMapper objectMapper = new ObjectMapper();
        NotificationListener listener = new NotificationListener(sseService, objectMapper);

        String message = "{\"userId\":5,\"title\":\"测试\",\"content\":\"你好\",\"type\":0}";
        listener.onMessage(message);

        verify(sseService).sendToUser(eq(5L), eq("{\"userId\":5,\"title\":\"测试\",\"content\":\"你好\",\"type\":0}"));
    }
}