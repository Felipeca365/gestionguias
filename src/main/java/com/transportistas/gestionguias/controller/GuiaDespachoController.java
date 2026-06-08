package com.transportistas.gestionguias.controller;

import com.transportistas.gestionguias.model.GuiaDespacho;
import com.transportistas.gestionguias.service.GuiaDespachoService;
import com.transportistas.gestionguias.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;

@RestController
@RequestMapping("/api/guias")
public class GuiaDespachoController {

    @Autowired
    private GuiaDespachoService service;

    @Autowired
    private S3Service s3Service;

    @PostMapping
    public GuiaDespacho crearGuia(@RequestBody GuiaDespacho guia) {
        return service.guardarGuia(guia);
    }

    @GetMapping
    public List<GuiaDespacho> obtenerTodas() {
        return service.obtenerTodas();
    }

    @GetMapping("/{id}")
    public GuiaDespacho obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @GetMapping("/buscar")
    public List<GuiaDespacho> buscarPorTransportistaYFecha(
            @RequestParam String transportista,
            @RequestParam String fecha) {

        return service.buscarPorTransportistaYFecha(transportista, fecha);
    }

    @PostMapping("/{id}/subir-s3")
    public ResponseEntity<String> subirGuiaAS3(@PathVariable Long id) {

        GuiaDespacho guia = service.obtenerPorId(id);

        if (guia == null) {
            return ResponseEntity.notFound().build();
        }

        File archivo = service.obtenerArchivoGuia(id);

        if (archivo == null) {
            return ResponseEntity.notFound().build();
        }

        String rutaS3 = s3Service.subirArchivo(
                archivo,
                guia.getFecha(),
                guia.getTransportista()
        );

        return ResponseEntity.ok("Guia subida correctamente a S3 en: " + rutaS3);
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<Resource> descargarGuia(
            @PathVariable Long id,
            @RequestParam String permiso) {

        if (!permiso.equals("admin")) {
            return ResponseEntity.status(403).build();
        }

        File archivo = service.obtenerArchivoGuia(id);

        if (archivo == null) {
            return ResponseEntity.notFound().build();
        }

        Resource recurso = new FileSystemResource(archivo);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + archivo.getName())
                .body(recurso);
    }

    @PutMapping("/{id}")
    public GuiaDespacho actualizarGuia(
            @PathVariable Long id,
            @RequestBody GuiaDespacho guia) {

        return service.actualizarGuia(id, guia);
    }

    @DeleteMapping("/{id}")
    public void eliminarGuia(@PathVariable Long id) {
        service.eliminarGuia(id);
    }
}