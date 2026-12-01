package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.model.*;
import com.vitalvena.app.repository.AdendaRepository;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.DiagnosticoRepository;
import com.vitalvena.app.repository.SesionTratamientoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;

@Controller
@RequestMapping("/medico/citas")
@PreAuthorize("hasRole('MEDICO')")
public class DiagnosticoController {

    private final CitaRepository citas;
    private final DiagnosticoRepository diagnosticos;
    private final SesionTratamientoRepository sesiones;
    private final AdendaRepository adendas;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public DiagnosticoController(CitaRepository citas, DiagnosticoRepository diagnosticos,
                                 SesionTratamientoRepository sesiones, AdendaRepository adendas,
                                 UsuarioActual usuarioActual, Auditor auditor) {
        this.citas = citas;
        this.diagnosticos = diagnosticos;
        this.sesiones = sesiones;
        this.adendas = adendas;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @PostMapping("/{id}/diagnosticos")
    @Transactional
    public String registrar(@PathVariable Long id,
                            @RequestParam(required = false) CeapC ceapC,
                            @RequestParam(required = false) CeapE ceapE,
                            @RequestParam(required = false) CeapA ceapA,
                            @RequestParam(required = false) CeapP ceapP,
                            @RequestParam(required = false) String observaciones,
                            Authentication auth,
                            RedirectAttributes flash) {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);

        // RN-10
        if (cita.getEstado() != EstadoCita.EN_CONSULTA) {
            flash.addFlashAttribute("error",
                    "El diagnóstico solo se registra con la consulta En curso.");
            return "redirect:/medico/citas/" + id;
        }
        // RN-11
        if (ceapC == null || ceapE == null || ceapA == null || ceapP == null) {
            flash.addFlashAttribute("error",
                    "El diagnóstico CEAP exige las cuatro dimensiones (C, E, A, P).");
            return "redirect:/medico/citas/" + id;
        }

        Diagnostico diagnostico = diagnosticos.save(new Diagnostico(cita, ceapC, ceapE, ceapA,
                ceapP, observaciones == null || observaciones.isBlank() ? null : observaciones.trim(),
                medico, Instant.now()));
        auditor.registrar("CREACION_DIAGNOSTICO", "Diagnostico", diagnostico.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Diagnóstico CEAP registrado sin opción de edición.");
        return "redirect:/medico/citas/" + id;
    }

    @PostMapping("/{id}/adendas")
    @Transactional
    public String adenda(@PathVariable Long id,
                         @RequestParam String entidadTipo,
                         @RequestParam Long entidadId,
                         @RequestParam(required = false) String motivo,
                         @RequestParam(required = false) String texto,
                         Authentication auth,
                         RedirectAttributes flash) {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);

        // RF-09.4: la consulta Atendida se cierra salvo adendas.
        if (cita.getEstado() != EstadoCita.EN_CONSULTA
                && cita.getEstado() != EstadoCita.ATENDIDA) {
            flash.addFlashAttribute("error", "La cita no admite adendas en su estado actual.");
            return "redirect:/medico/citas/" + id;
        }
        if (motivo == null || motivo.isBlank() || texto == null || texto.isBlank()) {
            flash.addFlashAttribute("error", "El motivo y el texto de la adenda son obligatorios.");
            return "redirect:/medico/citas/" + id;
        }
                if (!"DIAGNOSTICO".equals(entidadTipo) && !"SESION_TRATAMIENTO".equals(entidadTipo)) {
            flash.addFlashAttribute("error", "Solo se corrigen diagnósticos o sesiones de tratamiento con adenda.");
            return "redirect:/medico/citas/" + id;
        }
        if ("DIAGNOSTICO".equals(entidadTipo)) {
            Diagnostico original = diagnosticos.findById(entidadId).orElse(null);
            if (original == null || !original.getCita().getId().equals(cita.getId())) {
                flash.addFlashAttribute("error", "El diagnóstico indicado no pertenece a esta consulta.");
                return "redirect:/medico/citas/" + id;
            }
        } else {
            SesionTratamiento original = sesiones.findByIdAndPacienteId(entidadId, cita.getPaciente().getId()).orElse(null);
            if (original == null || !original.getCita().getId().equals(cita.getId())) {
                flash.addFlashAttribute("error", "La sesión indicada no pertenece a esta consulta.");
                return "redirect:/medico/citas/" + id;
            }
        }
        Adenda adenda = adendas.save(new Adenda(cita, entidadTipo, entidadId,
                motivo.trim(), texto.trim(), medico, Instant.now()));
        auditor.registrar("CREACION_ADENDA", "Adenda", adenda.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        String etiqueta = "DIAGNOSTICO".equals(entidadTipo) ? "diagnóstico" : "sesión";
        flash.addFlashAttribute("mensaje", "Adenda registrada; el " + etiqueta + " original se conserva.");
        return "redirect:/medico/citas/" + id;    }

    private Cita citaPropia(Long id, Usuario medico) {
        Cita cita = citas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!cita.getMedico().getId().equals(medico.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return cita;
    }
}
