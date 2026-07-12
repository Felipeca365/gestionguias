package com.transportistas.gestionguias.service;

import com.transportistas.gestionguias.config.RabbitMQConfig;
import com.transportistas.gestionguias.model.GuiaDespacho;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class GuiaProducer {

    private final RabbitTemplate rabbitTemplate;

    public GuiaProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void enviarGuia(GuiaDespacho guia) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.COLA_GUIAS,
                guia
        );

        System.out.println(
                "Guía enviada a RabbitMQ: " + guia.getNumeroGuia()
        );
    }
}