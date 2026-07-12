package com.transportistas.gestionguias.service;

import com.transportistas.gestionguias.config.RabbitMQConfig;
import com.transportistas.gestionguias.model.GuiaDespacho;
import com.transportistas.gestionguias.model.GuiaProcesada;
import com.transportistas.gestionguias.repository.GuiaProcesadaRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class GuiaConsumer {

    private final GuiaProcesadaRepository guiaProcesadaRepository;
    private final RabbitTemplate rabbitTemplate;

    public GuiaConsumer(
            GuiaProcesadaRepository guiaProcesadaRepository,
            RabbitTemplate rabbitTemplate) {

        this.guiaProcesadaRepository = guiaProcesadaRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    // @RabbitListener(queues = RabbitMQConfig.COLA_GUIAS)
    public void procesarGuia(GuiaDespacho guia) {

        try {

            if (guia.getNumeroGuia() == null
                    || guia.getNumeroGuia().isBlank()) {

                throw new IllegalArgumentException(
                        "La guía no tiene número"
                );
            }

            GuiaProcesada guiaProcesada = new GuiaProcesada();

            guiaProcesada.setNumeroGuia(
                    guia.getNumeroGuia()
            );

            guiaProcesada.setCliente(
                    guia.getCliente()
            );

            guiaProcesada.setDireccionEntrega(
                    guia.getDireccionEntrega()
            );

            guiaProcesada.setTransportista(
                    guia.getTransportista()
            );

            guiaProcesada.setFecha(
                    guia.getFecha()
            );

            guiaProcesada.setEstado(
                    guia.getEstado()
            );

            guiaProcesada.setFechaProcesamiento(
                    LocalDateTime.now()
            );

            guiaProcesadaRepository.save(guiaProcesada);

            System.out.println(
                    "Guía procesada desde RabbitMQ: "
                    + guia.getNumeroGuia()
            );

        } catch (Exception e) {

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.COLA_ERRORES,
                    guia
            );

            System.out.println(
                    "Guía enviada a cola de errores: "
                    + guia.getNumeroGuia()
            );

            System.out.println(
                    "Motivo del error: "
                    + e.getMessage()
            );
        }
    }
}