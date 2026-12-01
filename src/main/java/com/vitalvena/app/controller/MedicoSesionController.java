package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Servicio;
import com.vitalvena.app.model.SesionTratamiento;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.ServicioRepository;
import com.vitalvena.app.repository.SesionTratamientoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;

@Controller
@RequestMapping("/medico/citas")
@PreAuthorize("hasRole('MEDICO')")
public class MedicoSesionController {

    private final CitaRepository citas;
    private final SesionTratamientoRepository sesiones;
    private final ServicioRepository servicios;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public MedicoSesionController(CitaRepository citas, SesionTratamientoRepository sesiones,
                                  ServicioRepository servicios, UsuarioActual usuarioActual,
                                  Auditor auditor) {
        this.citas = citas;
        this.sesiones = sesiones;
        this.servicios = servicios;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @PostMapping("/{id}/sesiones")
    @Transactional
    public String registrar(@PathVariable Long id,
                            @RequestParam(required = false) Long servicioId,
                            @RequestParam(required = false) String zona,
                            @RequestParam(required = false) String observaciones,
                            Authentication auth,
                            RedirectAttributes flash) {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);

        if (cita.getEstado() != EstadoCita.EN_CONSULTA) {
            flash.addFlashAttribute("error", "La sesión solo se registra con la consulta En curso.");
            return "redirect:/medico/citas/" + id;
        }

        Servicio servicio = servicioId == null ? null : servicios.findById(servicioId).orElse(null);
        if (servicio == null || !servicio.isActivo()) {
            flash.addFlashAttribute("error", "El servicio indicado no está disponible.");
            return "redirect:/medico/citas/" + id;
        }

        if (zona == null || zona.isBlank()) {
            flash.addFlashAttribute("error", "La zona de tratamiento es obligatoria.");
            return "redirect:/medico/citas/" + id;
        }

        int numero = (int) sesiones.countByPacienteIdAndServicioId(
                cita.getPaciente().getId(), servicio.getId()) + 1;
        SesionTratamiento sesion = sesiones.save(new SesionTratamiento(
                cita, cita.getPaciente(), servicio, servicio.getPrecioActual(),
                zona.trim(), observaciones == null || observaciones.isBlank()
                        ? null : observaciones.trim(),
                numero, medico, Instant.now()));

        auditor.registrar("CREACION_SESION", "SesionTratamiento", sesion.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Sesión de tratamiento registrada sin opción de edición.");
        return "redirect:/medico/citas/" + id;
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
