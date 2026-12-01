package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.dto.RegistroHistoria;
import com.vitalvena.app.model.*;
import com.vitalvena.app.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/medico/pacientes")
@PreAuthorize("hasRole('MEDICO')")
public class HistoriaController {

    private final PacienteRepository pacientes;
    private final CitaRepository citas;
    private final TriajeRepository triajes;
    private final DiagnosticoRepository diagnosticos;
    private final AdjuntoRepository adjuntos;
    private final AdendaRepository adendas;
    private final SesionTratamientoRepository sesiones;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public HistoriaController(PacienteRepository pacientes, CitaRepository citas,
                              TriajeRepository triajes, DiagnosticoRepository diagnosticos,
                              AdjuntoRepository adjuntos, AdendaRepository adendas,
                              SesionTratamientoRepository sesiones, UsuarioActual usuarioActual,
                              Auditor auditor) {
        this.pacientes = pacientes;
        this.citas = citas;
        this.triajes = triajes;
        this.diagnosticos = diagnosticos;
        this.adjuntos = adjuntos;
        this.adendas = adendas;
        this.sesiones = sesiones;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @GetMapping("/{id}/historia")
    public String historia(@PathVariable Long id, Authentication auth, Model model) {
        Usuario medico = usuarioActual.obtener(auth);
        Paciente paciente = pacientes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // Decisión 6 [POR CONFIRMAR]: médico accede a historia solo por cita propia, cualquier estado.
        boolean tieneCitaPropia = citas.findByMedico(medico).stream()
                .anyMatch(c -> c.getPaciente() != null && c.getPaciente().getId().equals(id));
        if (!tieneCitaPropia) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        // RN-13 / RN-18: cada acceso a una historia queda auditado.
        auditor.registrar("ACCESO_HISTORIA", "Paciente", paciente.getId(),
                paciente.getId(), "PERMITIDO");

        List<ConFecha> eventos = new ArrayList<>();

        for (Triaje t : triajes.findByCitaPacienteIdOrderByCreadoEnAsc(id)) {
            String detalle = t.getPeso() + " kg, " + t.getSistolica() + "/"
                    + t.getDiastolica() + " mmHg";
            if (t.getMotivo() != null && !t.getMotivo().isBlank()) {
                detalle += " (corrección: " + t.getMotivo() + ")";
            }
            eventos.add(new ConFecha(t.getCreadoEn(),
                    new RegistroHistoria(Fechas.bogota(t.getCreadoEn()), "Triaje",
                            detalle, t.getAutor().getNombre())));
        }
        for (Diagnostico d : diagnosticos.findByCitaPacienteIdOrderByCreadoEnAsc(id)) {
            String detalle = d.getResumen();
            if (d.getObservaciones() != null && !d.getObservaciones().isBlank()) {
                detalle += " — " + d.getObservaciones();
            }
            eventos.add(new ConFecha(d.getCreadoEn(),
                    new RegistroHistoria(Fechas.bogota(d.getCreadoEn()), "Diagnóstico CEAP",
                            detalle, d.getAutor().getNombre())));
        }
                for (SesionTratamiento s : sesiones.findByCitaPacienteIdOrderByCreadoEnAsc(id)) {
            String detalle = "Sesión " + s.getNumeroSesion() + " de "
                    + s.getServicio().getNombre() + " en " + s.getZona()
                    + " por " + s.getPrecioRegistrado();
            eventos.add(new ConFecha(s.getCreadoEn(),
                    new RegistroHistoria(Fechas.bogota(s.getCreadoEn()),
                            "Sesión de tratamiento", detalle, s.getAutor().getNombre())));
        }
        for (Adjunto a : adjuntos.findByCitaPacienteIdOrderByCreadoEnAsc(id)) {
            eventos.add(new ConFecha(a.getCreadoEn(),
                    new RegistroHistoria(Fechas.bogota(a.getCreadoEn()), "Adjunto",
                            a.getNombreOriginal(), a.getAutor().getNombre())));
        }
        for (Adenda a : adendas.findByCitaPacienteIdOrderByCreadoEnAsc(id)) {
            eventos.add(new ConFecha(a.getCreadoEn(),
                    new RegistroHistoria(Fechas.bogota(a.getCreadoEn()), "Adenda",
                            "Sobre " + a.getEntidadTipo() + " #" + a.getEntidadId()
                                    + ": " + a.getTexto() + " (motivo: " + a.getMotivo() + ")",
                            a.getAutor().getNombre())));
        }

        eventos.sort(Comparator.comparing(ConFecha::fecha));
        model.addAttribute("pacienteNombre", paciente.getNombre());
        model.addAttribute("pacienteDocumento", paciente.getDocumento());
        model.addAttribute("pacienteId", paciente.getId());
        model.addAttribute("registros", eventos.stream().map(ConFecha::registro).toList());
        return "medico/historia";
    }

    private record ConFecha(Instant fecha, RegistroHistoria registro) {
    }
}
