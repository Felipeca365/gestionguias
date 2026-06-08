package com.transportistas.gestionguias.service;

import com.transportistas.gestionguias.model.GuiaDespacho;
import com.transportistas.gestionguias.repository.GuiaDespachoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Service
public class GuiaDespachoService {

    @Autowired
    private GuiaDespachoRepository repository;

    public GuiaDespacho guardarGuia(GuiaDespacho guia) {
        GuiaDespacho guiaGuardada = repository.save(guia);
        generarArchivo(guiaGuardada);
        return guiaGuardada;
    }

    public List<GuiaDespacho> obtenerTodas() {
        return repository.findAll();
    }

    public GuiaDespacho obtenerPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public List<GuiaDespacho> buscarPorTransportistaYFecha(String transportista, String fecha) {
        return repository.findByTransportistaAndFecha(transportista, fecha);
    }

    public File obtenerArchivoGuia(Long id) {
        GuiaDespacho guia = repository.findById(id).orElse(null);

        if (guia == null || guia.getRutaArchivo() == null) {
            return null;
        }

        File archivo = new File(guia.getRutaArchivo());

        if (!archivo.exists()) {
            return null;
        }

        return archivo;
    }

    public GuiaDespacho actualizarGuia(Long id, GuiaDespacho guiaActualizada) {
        GuiaDespacho guiaExistente = repository.findById(id).orElse(null);

        if (guiaExistente == null) {
            return null;
        }

        guiaExistente.setNumeroGuia(guiaActualizada.getNumeroGuia());
        guiaExistente.setTransportista(guiaActualizada.getTransportista());
        guiaExistente.setCliente(guiaActualizada.getCliente());
        guiaExistente.setDireccionEntrega(guiaActualizada.getDireccionEntrega());
        guiaExistente.setFecha(guiaActualizada.getFecha());
        guiaExistente.setEstado(guiaActualizada.getEstado());

        GuiaDespacho guiaGuardada = repository.save(guiaExistente);
        generarArchivo(guiaGuardada);

        return guiaGuardada;
    }

    public void eliminarGuia(Long id) {
        GuiaDespacho guia = repository.findById(id).orElse(null);

        if (guia != null && guia.getRutaArchivo() != null) {
            File archivo = new File(guia.getRutaArchivo());

            if (archivo.exists()) {
                archivo.delete();
            }
        }

        repository.deleteById(id);
    }

    private void generarArchivo(GuiaDespacho guiaGuardada) {
        try {
            String nombreArchivo = "guias-temp/" + guiaGuardada.getNumeroGuia() + ".txt";

            FileWriter writer = new FileWriter(nombreArchivo);

            writer.write("NumeroGuia: " + guiaGuardada.getNumeroGuia() + "\n");
            writer.write("Transportista: " + guiaGuardada.getTransportista() + "\n");
            writer.write("Cliente: " + guiaGuardada.getCliente() + "\n");
            writer.write("DireccionEntrega: " + guiaGuardada.getDireccionEntrega() + "\n");
            writer.write("Fecha: " + guiaGuardada.getFecha() + "\n");
            writer.write("Estado: " + guiaGuardada.getEstado() + "\n");

            writer.close();

            guiaGuardada.setRutaArchivo(nombreArchivo);
            repository.save(guiaGuardada);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}