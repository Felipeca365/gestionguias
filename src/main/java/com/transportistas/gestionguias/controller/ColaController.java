package com.transportistas.gestionguias.controller;

import com.transportistas.gestionguias.service.ColaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/colas")
public class ColaController {

    @Autowired
    private ColaService colaService;

    @PostMapping("/procesar")
    public ResponseEntity<String> procesarCola() {

        String resultado = colaService.procesarMensaje();

        return ResponseEntity.ok(resultado);
    }
}