package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.config.Parametros;
import com.vitalvena.app.dto.CitaDto;
import com.vitalvena.app.dto.NotaPreparacionDto;
import com.vitalvena.app.dto.TriajeDto;
import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.NotaPreparacion;
import com.vitalvena.app.model.Triaje;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.NotaPreparacionRepository;
import com.vitalvena.app.repository.TriajeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Controller
@RequestMapping("/enfermeria")
@PreAuthorize("hasRole('AUXILIAR_ENFERMERIA')")
public class TriajeController {

    private final CitaRepository citas;
    private final TriajeRepository triajes;
    private final NotaPreparacionRepository notas;
    private final Parametros params;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public TriajeController(CitaRepository citas, TriajeRepository triajes,
                            NotaPreparacionRepository notas, Parametros params,
                            UsuarioActual usuarioActual, Auditor auditor) {
        this.citas = citas;
        this.triajes = triajes;
        this.notas = notas;
        this.params = params;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @GetMapping("/citas")
    public String citasDelDia(Model model) {
        model.addAttribute("citas",
                citas.findByFechaAndEstadoNotOrderByHoraAsc(LocalDate.now(), EstadoCita.CANCELADA)
                        .stream().map(CitaDto::de).toList());
        model.addAttribute("hoy", LocalDate.now());
        return "enfermeria/citas";
    }

    @GetMapping("/citas/{id}/triaje")
    public String triajeForm(@PathVariable Long id, Model model) {
        Cita cita = cita(id);
        model.addAttribute("cita", CitaDto.de(cita));
        model.addAttribute("triajes", triajes.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        model.addAttribute("pesoMin", params.getPesoMin());
        model.addAttribute("pesoMax", params.getPesoMax());
        model.addAttribute("sistolicaMin", params.getSistolicaMin());
        model.addAttribute("sistolicaMax", params.getSistolicaMax());
        model.addAttribute("diastolicaMin", params.getDiastolicaMin());
        model.addAttribute("diastolicaMax", params.getDiastolicaMax());
        model.addAttribute("correccion", cita.getEstado() == EstadoCita.EN_TRIAJE);
        return "enfermeria/triaje-form";
    }

    @PostMapping("/citas/{id}/triaje")
    @Transactional
    public String guardarTriaje(@PathVariable Long id,
                                @RequestParam(required = false) BigDecimal peso,
                                @RequestParam(required = false) Integer sistolica,
                                @RequestParam(required = false) Integer diastolica,
                                @RequestParam(required = false) String motivo,
                                Authentication auth,
                                Model model,
                                RedirectAttributes flash) {
        Usuario enfermeria = usuarioActual.obtener(auth);
        Cita cita = cita(id);

        String error = validarTriaje(cita, peso, sistolica, diastolica, motivo);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("cita", CitaDto.de(cita));
            model.addAttribute("triajes", triajes.findByCitaOrderByCreadoEnAsc(cita).stream()
                    .map(this::aDto).toList());
            model.addAttribute("pesoMin", params.getPesoMin());
            model.addAttribute("pesoMax", params.getPesoMax());
            model.addAttribute("sistolicaMin", params.getSistolicaMin());
            model.addAttribute("sistolicaMax", params.getSistolicaMax());
            model.addAttribute("diastolicaMin", params.getDiastolicaMin());
            model.addAttribute("diastolicaMax", params.getDiastolicaMax());
            model.addAttribute("correccion", cita.getEstado() == EstadoCita.EN_TRIAJE);
            return "enfermeria/triaje-form";
        }

        boolean correccion = cita.getEstado() == EstadoCita.EN_TRIAJE;
        triajes.save(new Triaje(cita, peso, sistolica, diastolica,
                motivo == null || motivo.isBlank() ? null : motivo.trim(),
                enfermeria, Instant.now()));

        if (!correccion) {
            cita.setEstado(EstadoCita.EN_TRIAJE);
            citas.save(cita);
        }
        auditor.registrar(correccion ? "CORRECCION_TRIAJE" : "CREACION_TRIAJE",
                "Triaje", cita.getId(), cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", correccion
                ? "Corrección registrada. El triaje anterior se conserva."
                : "Triaje guardado. La cita pasó a En triaje.");
        return "redirect:/enfermeria/citas";
    }

    @GetMapping("/citas/{id}/preparacion")
    public String preparacionForm(@PathVariable Long id, Model model) {
        Cita cita = cita(id);
        model.addAttribute("cita", CitaDto.de(cita));
        model.addAttribute("notas", notas.findByCitaOrderByCreadoEnAsc(cita).stream()
                .map(this::aDto).toList());
        return "enfermeria/preparacion-form";
    }

    @PostMapping("/citas/{id}/preparacion")
    @Transactional
    public String guardarPreparacion(@PathVariable Long id,
                                     @RequestParam(required = false) String texto,
                                     Authentication auth,
                                     Model model,
                                     RedirectAttributes flash) {
        Usuario enfermeria = usuarioActual.obtener(auth);
        Cita cita = cita(id);
        String error = validarNota(cita, texto);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("cita", CitaDto.de(cita));
            model.addAttribute("notas", notas.findByCitaOrderByCreadoEnAsc(cita).stream()
                    .map(this::aDto).toList());
            return "enfermeria/preparacion-form";
        }

        notas.save(new NotaPreparacion(cita, texto.trim(), enfermeria, Instant.now()));
        auditor.registrar("CREACION_NOTA_PREPARACION", "NotaPreparacion", cita.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Preparación registrada sin opción de edición.");
        return "redirect:/enfermeria/citas";
    }

    // RN-09
    private String validarTriaje(Cita cita, BigDecimal peso, Integer sistolica,
                                 Integer diastolica, String motivo) {
        if (!cita.getFecha().equals(LocalDate.now())) {
            return "El triaje solo se registra para citas del día.";
        }
        if (cita.getEstado() == EstadoCita.CANCELADA || cita.getEstado() == EstadoCita.ATENDIDA) {
            return "La cita no permite registrar triaje en su estado actual.";
        }
        if (cita.getEstado() != EstadoCita.AGENDADA && cita.getEstado() != EstadoCita.EN_TRIAJE) {
            return "El triaje solo se registra para citas Agendadas del día.";
        }
        boolean correccion = cita.getEstado() == EstadoCita.EN_TRIAJE;
        if (correccion && (motivo == null || motivo.isBlank())) {
            return "Para corregir un triaje debes indicar el motivo.";
        }
        if (peso == null || sistolica == null || diastolica == null) {
            return "Peso, sistólica y diastólica son obligatorios.";
        }
        if (peso.compareTo(params.getPesoMin()) < 0 || peso.compareTo(params.getPesoMax()) > 0) {
            return "El peso debe estar entre " + params.getPesoMin()
                    + " y " + params.getPesoMax() + " kg.";
        }
        if (sistolica < params.getSistolicaMin() || sistolica > params.getSistolicaMax()) {
            return "La sistólica debe estar entre " + params.getSistolicaMin()
                    + " y " + params.getSistolicaMax() + " mmHg.";
        }
        if (diastolica < params.getDiastolicaMin() || diastolica > params.getDiastolicaMax()) {
            return "La diastólica debe estar entre " + params.getDiastolicaMin()
                    + " y " + params.getDiastolicaMax() + " mmHg.";
        }
        return null;
    }

    // RN-12
    private String validarNota(Cita cita, String texto) {
        if (!cita.getFecha().equals(LocalDate.now())) {
            return "La preparación solo se documenta para citas del día.";
        }
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            return "Una cita cancelada no admite preparación.";
        }
        if (texto == null || texto.isBlank()) {
            return "El texto de preparación es obligatorio.";
        }
        return null;
    }

    private Cita cita(Long id) {
        return citas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private TriajeDto aDto(Triaje t) {
        return new TriajeDto(t.getId(), t.getPeso(), t.getSistolica(), t.getDiastolica(),
                t.getMotivo(), t.getAutor().getNombre(), Fechas.bogota(t.getCreadoEn()));
    }

    private NotaPreparacionDto aDto(NotaPreparacion n) {
        return new NotaPreparacionDto(n.getId(), n.getTexto(), n.getAutor().getNombre(),
                Fechas.bogota(n.getCreadoEn()));
    }
}
