package org.akira.pedidos;

import jakarta.jms.TextMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Usa um broker ActiveMQ embutido para conferir o que realmente é publicado na fila. */
@SpringBootTest(properties = "spring.activemq.broker-url=vm://pedidos-test?broker.persistent=false")
@AutoConfigureMockMvc
class OrderPublishingIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Test
    void publicaPedidoComoJsonNaFila() throws Exception {
        mockMvc.perform(post("/pedidos/novo")
                .contentType("application/json")
                .content("{\"id\": 1, \"description\": \"Teclado\", \"quantity\": 10}"))
                .andExpect(status().isOk());

        jmsTemplate.setReceiveTimeout(5000);
        TextMessage message = assertInstanceOf(TextMessage.class, jmsTemplate.receive("new-orders"));

        assertEquals("order", message.getStringProperty("_type"));
        assertTrue(message.getText().contains("\"description\":\"Teclado\""), message.getText());
    }
}
