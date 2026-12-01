package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.dto.AdendaDto;
import com.vitalvena.app.dto.AdjuntoDto;
import com.vitalvena.app.dto.CitaDto;
import com.vitalvena.app.dto.DiagnosticoDto;
import com.vitalvena.app.dto.NotaPreparacionDto;
import com.vitalvena.app.dto.RegistroHistoria;
import com.vitalvena.app.dto.ServicioDto;
import com.vitalvena.app.dto.SesionTratamientoDto;
import com.vitalvena.app.dto.TriajeDto;
import com.vitalvena.app.model.*;
import com.vitalvena.app.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/medico")
@PreAuthorize("hasRole('MEDICO')")
public class MedicoAgendaController {

    private final CitaRepository citas;
    private final TriajeRepository triajes;
    private final NotaPreparacionRepository notas;
    private final DiagnosticoRepository diagnosticos;
    private final AdjuntoRepository adjuntos;
    private final AdendaRepository adendas;
    private final SesionTratamientoRepository sesiones;
    private final ServicioRepository servicios;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public MedicoAgendaController(CitaRepository citas, TriajeRepository triajes,
                                  NotaPreparacionRepository notas, DiagnosticoRepository diagnosticos,
                                  AdjuntoRepository adjuntos, AdendaRepository adendas,
                                  SesionTratamientoRepository sesiones, ServicioRepository servicios,
                                  UsuarioActual usuarioActual, Auditor auditor) {
        this.citas = citas;
        this.triajes = triajes;
        this.notas = notas;
        this.diagnosticos = diagnosticos;
        this.adjuntos = adjuntos;
        this.adendas = adendas;
        this.sesiones = sesiones;
        this.servicios = servicios;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @GetMapping("/agenda")
    public String agenda(Authentication auth, Model model) {
        Usuario medico = usuarioActual.obtener(auth);
        model.addAttribute("citas", citas.findByMedicoAndFechaOrderByHoraAsc(medico, LocalDate.now())
                .stream().map(CitaDto::de).toList());
        model.addAttribute("hoy", LocalDate.now());
        return "medico/agenda";
    }

    @PostMapping("/citas/{id}/iniciar")
    @Transactional
    public String iniciar(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);
        if (cita.getEstado() != EstadoCita.EN_TRIAJE) {
            flash.addFlashAttribute("error", "La consulta solo puede iniciar desde En triaje.");
            return "redirect:/medico/agenda";
        }
        cita.setEstado(EstadoCita.EN_CONSULTA);
        cita.setHoraInicio(Instant.now());
        citas.save(cita);
        auditor.registrar("INICIO_CONSULTA", "Cita", cita.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        return "redirect:/medico/citas/" + id;
    }

    @GetMapping("/citas/{id}")
    public String consulta(@PathVariable Long id, Authentication auth, Model model) {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);

        auditor.registrar("ACCESO_HISTORIA", "Paciente", cita.getPaciente().getId(),
                cita.getPaciente().getId(), "PERMITIDO");

        model.addAttribute("cita", CitaDto.de(cita));
        model.addAttribute("triajes", triajes.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        model.addAttribute("notas", notas.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        model.addAttribute("diagnosticos", diagnosticos.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        model.addAttribute("adjuntos", adjuntos.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        model.addAttribute("adendas", adendas.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        model.addAttribute("sesiones", sesiones.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(SesionTratamientoDto::de).toList());
        model.addAttribute("sesionesHistorial", sesiones
                .findByCitaPacienteIdOrderByCreadoEnAsc(cita.getPaciente().getId()).stream()
                .map(SesionTratamientoDto::de).toList());
        model.addAttribute("serviciosActivos", servicios.findByActivoTrueOrderByNombreAsc().stream()
                .map(ServicioDto::de).toList());
        model.addAttribute("historial", historialPaciente(cita.getPaciente().getId()));
        model.addAttribute("ceapsC", CeapC.values());
        model.addAttribute("ceapsE", CeapE.values());
        model.addAttribute("ceapsA", CeapA.values());
        model.addAttribute("ceapsP", CeapP.values());
        model.addAttribute("enConsulta", cita.getEstado() == EstadoCita.EN_CONSULTA);
        return "medico/consulta";
    }

    @PostMapping("/citas/{id}/finalizar")
    @Transactional
    public String finalizar(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        Usuario medico = usuarioActual.obtener(auth);
        Cita cita = citaPropia(id, medico);
        if (cita.getEstado() != EstadoCita.EN_CONSULTA) {
            flash.addFlashAttribute("error", "Solo se puede finalizar una consulta En curso.");
            return "redirect:/medico/agenda";
        }
        cita.setEstado(EstadoCita.ATENDIDA);
        cita.setHoraFin(Instant.now());
        citas.save(cita);
        auditor.registrar("FIN_CONSULTA", "Cita", cita.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Consulta finalizada. La cita quedó Atendida.");
        return "redirect:/medico/agenda";
    }

    private Cita citaPropia(Long id, Usuario medico) {
        Cita cita = citas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!cita.getMedico().getId().equals(medico.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return cita;
    }

    private TriajeDto aDto(Triaje t) {
        return new TriajeDto(t.getId(), t.getPeso(), t.getSistolica(), t.getDiastolica(),
                t.getMotivo(), t.getAutor().getNombre(), Fechas.bogota(t.getCreadoEn()));
    }

    private NotaPreparacionDto aDto(NotaPreparacion n) {
        return new NotaPreparacionDto(n.getId(), n.getTexto(), n.getAutor().getNombre(),
                Fechas.bogota(n.getCreadoEn()));
    }

    private DiagnosticoDto aDto(Diagnostico d) {
        return DiagnosticoDto.de(d);
    }

    private AdjuntoDto aDto(Adjunto a) {
        return new AdjuntoDto(a.getId(), a.getNombreOriginal(), a.getTamano(),
                a.getAutor().getNombre(), Fechas.bogota(a.getCreadoEn()));
    }

    private AdendaDto aDto(Adenda a) {
        return new AdendaDto(a.getId(), a.getEntidadTipo(), a.getEntidadId(), a.getMotivo(),
                a.getTexto(), a.getAutor().getNombre(), Fechas.bogota(a.getCreadoEn()));
    }

    private List<RegistroHistoria> historialPaciente(Long pacienteId) {
        List<ConFecha> eventos = new ArrayList<>();
        triajes.findByCitaPacienteIdOrderByCreadoEnAsc(pacienteId).forEach(t -> {
            String detalle = t.getPeso() + " kg, " + t.getSistolica() + "/"
                    + t.getDiastolica() + " mmHg";
            eventos.add(new ConFecha(t.getCreadoEn(), new RegistroHistoria(
                    Fechas.bogota(t.getCreadoEn()), "Triaje", detalle, t.getAutor().getNombre())));
        });
        diagnosticos.findByCitaPacienteIdOrderByCreadoEnAsc(pacienteId).forEach(d -> {
            String detalle = d.getResumen();
            if (d.getObservaciones() != null && !d.getObservaciones().isBlank()) {
                detalle += " — " + d.getObservaciones();
            }
            eventos.add(new ConFecha(d.getCreadoEn(), new RegistroHistoria(
                    Fechas.bogota(d.getCreadoEn()), "Diagnóstico CEAP",
                    detalle, d.getAutor().getNombre())));
        });
        sesiones.findByCitaPacienteIdOrderByCreadoEnAsc(pacienteId).forEach(s ->
                eventos.add(new ConFecha(s.getCreadoEn(), new RegistroHistoria(
                        Fechas.bogota(s.getCreadoEn()), "Sesión de tratamiento",
                        "Sesión " + s.getNumeroSesion() + " de " + s.getServicio().getNombre()
                                + " en " + s.getZona() + " por " + s.getPrecioRegistrado(),
                        s.getAutor().getNombre()))));
        adjuntos.findByCitaPacienteIdOrderByCreadoEnAsc(pacienteId).forEach(a ->
                eventos.add(new ConFecha(a.getCreadoEn(), new RegistroHistoria(
                        Fechas.bogota(a.getCreadoEn()), "Adjunto",
                        a.getNombreOriginal(), a.getAutor().getNombre()))));
        adendas.findByCitaPacienteIdOrderByCreadoEnAsc(pacienteId).forEach(a ->
                eventos.add(new ConFecha(a.getCreadoEn(), new RegistroHistoria(
                        Fechas.bogota(a.getCreadoEn()), "Adenda",
                        "Sobre " + a.getEntidadTipo() + " #" + a.getEntidadId()
                                + ": " + a.getTexto() + " (motivo: " + a.getMotivo() + ")",
                        a.getAutor().getNombre()))));
        eventos.sort(Comparator.comparing(ConFecha::fecha));
        return eventos.stream().map(ConFecha::registro).toList();
    }

    private record ConFecha(Instant fecha, RegistroHistoria registro) {
    }
}
