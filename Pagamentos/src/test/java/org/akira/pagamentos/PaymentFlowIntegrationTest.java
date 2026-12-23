package org.akira.pagamentos;

import org.akira.pagamentos.models.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Usa um broker ActiveMQ embutido e mensagens no formato JSON trocado entre os serviços. */
@SpringBootTest(properties = "spring.activemq.broker-url=vm://pagamentos-test?broker.persistent=false")
class PaymentFlowIntegrationTest {
    @Autowired
    private JmsTemplate jmsTemplate;

    @Test
    void pedidoConfirmadoGeraPagamentoConfirmado() {
        enviar("orders-confirmed", 1, 50);

        Order pago = receber("payment-confirmed", 5000);

        assertNotNull(pago);
        assertEquals(1L, pago.getId());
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
