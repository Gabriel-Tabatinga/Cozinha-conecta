package com.cozinhaconecta.infra;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitConfig {

    public static final String CHAT_EXCHANGE = "chat.exchange";

    @Bean
    public TopicExchange chatExchange() {
        // durable=true, autoDelete=false
        return new TopicExchange(CHAT_EXCHANGE, true, false);
    }

    // Fila anônima: não-durável, exclusiva e auto-delete (por instância)
    @Bean
    public Queue chatQueue() {
        return new AnonymousQueue();
    }

    // Recebe todas as mensagens com routing key "chat.#"
    @Bean
    public Binding chatBinding(Queue chatQueue, TopicExchange chatExchange) {
        return BindingBuilder.bind(chatQueue).to(chatExchange).with("chat.#");
    }

    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        // Garante (de/para) JSON com suporte a JavaTime (Instant sai como ISO-8601)
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}