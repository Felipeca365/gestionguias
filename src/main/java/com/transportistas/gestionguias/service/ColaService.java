package com.transportistas.gestionguias.service;

import com.transportistas.gestionguias.config.RabbitMQConfig;
import com.transportistas.gestionguias.model.GuiaDespacho;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class ColaService {

    private final RabbitTemplate rabbitTemplate;
    private final GuiaConsumer guiaConsumer;

    public ColaService(
            RabbitTemplate rabbitTemplate,
            GuiaConsumer guiaConsumer) {

        this.rabbitTemplate = rabbitTemplate;
        this.guiaConsumer = guiaConsumer;
    }

    public String procesarMensaje() {

        Object mensaje = rabbitTemplate.receiveAndConvert(
                RabbitMQConfig.COLA_GUIAS
        );

        if (mensaje == null) {
            return "No existen mensajes pendientes en la cola principal.";
        }

        if (!(mensaje instanceof GuiaDespacho guia)) {
            return "El mensaje recibido no corresponde a una guía de despacho.";
        }

        guiaConsumer.procesarGuia(guia);

        return "Guía procesada correctamente desde la cola: "
                + guia.getNumeroGuia();
    }
}