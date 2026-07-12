package com.transportistas.gestionguias.repository;

import com.transportistas.gestionguias.model.GuiaProcesada;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuiaProcesadaRepository
        extends JpaRepository<GuiaProcesada, Long> {
}