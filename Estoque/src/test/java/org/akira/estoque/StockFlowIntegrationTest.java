package org.akira.estoque;

import org.akira.estoque.models.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Usa um broker ActiveMQ embutido e mensagens no formato JSON trocado entre os serviços. */
@SpringBootTest(properties = "spring.activemq.broker-url=vm://estoque-test?broker.persistent=false")
class StockFlowIntegrationTest {
    @Autowired
    private JmsTemplate jmsTemplate;

    @Test
    void pedidoComEstoqueSegueParaPagamento() {
        enviar("new-orders", 1, 50);

        Order confirmado = receber("orders-confirmed", 5000);

        assertNotNull(confirmado);
        assertEquals(1L, confirmado.getId());
        assertEquals(50, confirmado.getQuantity());
    }

    @Test
    void pedidoSemEstoqueNaoSegueParaPagamento() {
        enviar("new-orders", 2, 51);

        assertNull(receber("orders-confirmed", 1000));
    }


    private void enviar(String fila, long id, int quantidade) {
        jmsTemplate.send(fila, session -> {
            var message = session.createTextMessage(
                    "{\"id\": " + id + ", \"description\": \"Teste\", \"quantity\": " + quantidade + "}");
            message.setStringProperty("_type", "order");
            return message;
        });
    }

    private Order receber(String fila, long timeoutMs) {
        jmsTemplate.setReceiveTimeout(timeoutMs);
        return (Order) jmsTemplate.receiveAndConvert(fila);
    }
}
