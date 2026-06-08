package com.transportistas.gestionguias.repository;

import com.transportistas.gestionguias.model.GuiaDespacho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuiaDespachoRepository extends JpaRepository<GuiaDespacho, Long> {

    List<GuiaDespacho> findByTransportistaAndFecha(String transportista, String fecha);

}