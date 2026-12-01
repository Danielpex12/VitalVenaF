package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.config.Parametros;
import com.vitalvena.app.model.Adjunto;
import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.AdjuntoRepository;
import com.vitalvena.app.repository.CitaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.UUID;

@Controller
@RequestMapping("/medico/citas")
@PreAuthorize("hasRole('MEDICO')")
public class AdjuntoController {

    private final CitaRepository citas;
    private final AdjuntoRepository adjuntos;
    private final Parametros params;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public AdjuntoController(CitaRepository citas, AdjuntoRepository adjuntos,
                             Parametros params, UsuarioActual usuarioActual, Auditor auditor) {
        this.citas = citas;
        this.adjuntos = adjuntos;
        this.params = params;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @PostMapping("/{id}/adjuntos")
    @Transactional
    public String adjuntar(@PathVariable Long id,
                           @RequestParam("archivo") MultipartFile archivo,
                           Authentication auth,
                           RedirectAttributes flash) throws IOException {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);

        // RN-10
        if (cita.getEstado() != EstadoCita.EN_CONSULTA) {
            flash.addFlashAttribute("error",
                    "Solo se adjuntan archivos con la consulta En curso.");
            return "redirect:/medico/citas/" + id;
        }
        if (archivo == null || archivo.isEmpty()) {
            flash.addFlashAttribute("error", "El archivo está vacío.");
            return "redirect:/medico/citas/" + id;
        }

        String original = archivo.getOriginalFilename() == null
                ? "adjunto" : Path.of(archivo.getOriginalFilename()).getFileName().toString();
        String extension = extension(original);
        String guardado = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);

        Path directorio = Path.of(params.getAdjuntosDirectorio()).toAbsolutePath().normalize();
        Files.createDirectories(directorio);
        Path destino = directorio.resolve(guardado).normalize();
        if (!destino.startsWith(directorio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        }

        Adjunto adjunto = adjuntos.save(new Adjunto(cita, original, guardado,
                archivo.getContentType() == null ? "application/octet-stream" : archivo.getContentType(),
                archivo.getSize(), medico, Instant.now()));
        auditor.registrar("CREACION_ADJUNTO", "Adjunto", adjunto.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Adjunto guardado sin opción de reemplazo ni borrado.");
        return "redirect:/medico/citas/" + id;
    }

    private String extension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        if (punto < 0 || punto == nombre.length() - 1) {
            return "";
        }
        String ext = nombre.substring(punto + 1);
        return ext.matches("[A-Za-z0-9]{1,10}") ? ext.toLowerCase() : "";
    }

    private Cita citaPropia(Long id, Usuario medico) {
        Cita cita = citas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!cita.getMedico().getId().equals(medico.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return cita;
    }
}
