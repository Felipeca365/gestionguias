package com.transportistas.gestionguias.config;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;

@Configuration
public class RabbitMQConfig {

    public static final String COLA_GUIAS = "guias.queue";
    public static final String COLA_ERRORES = "guias.errores.queue";

    @Bean
    public Queue colaGuias() {
        return new Queue(COLA_GUIAS, true);
    }

    @Bean
    public Queue colaErrores() {
        return new Queue(COLA_ERRORES, true);
    }

    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public ApplicationRunner inicializarRabbitMQ(
            AmqpAdmin amqpAdmin,
            Queue colaGuias,
            Queue colaErrores) {

        return args -> {
            String resultadoGuias = amqpAdmin.declareQueue(colaGuias);
            String resultadoErrores = amqpAdmin.declareQueue(colaErrores);

            System.out.println("=== RABBITMQ INICIALIZADO ===");
            System.out.println("Cola principal: " + resultadoGuias);
            System.out.println("Cola de errores: " + resultadoErrores);
        };
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
}

    @Bean
    public RabbitTemplate rabbitTemplate(
        ConnectionFactory connectionFactory,
        MessageConverter jsonMessageConverter) {

    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(jsonMessageConverter);

    return template;
}
    @Bean
    public SimpleRabbitListenerContainerFactory
        rabbitListenerContainerFactory(
                ConnectionFactory connectionFactory,
                MessageConverter jsonMessageConverter) {

    SimpleRabbitListenerContainerFactory factory =
            new SimpleRabbitListenerContainerFactory();

    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(jsonMessageConverter);

    return factory;
}
}