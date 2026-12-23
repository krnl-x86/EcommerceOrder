package org.akira.pagamentos.config;

import org.akira.pagamentos.models.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

import java.util.Map;

/**
 * Envia e recebe pedidos como JSON. O tipo vai na mensagem como "order", e não como o nome da
 * classe Java, para que cada serviço use a sua própria classe Order.
 */
@Configuration
public class JmsConfig {

    @Bean
    public MessageConverter jmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        converter.setTypeIdMappings(Map.of("order", Order.class));
        return converter;
    }
}
