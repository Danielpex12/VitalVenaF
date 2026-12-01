package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.config.Parametros;
import com.vitalvena.app.dto.CitaDto;
import com.vitalvena.app.model.*;
import com.vitalvena.app.repository.CitaHistorialRepository;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.PacienteRepository;
import com.vitalvena.app.repository.ServicioRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/recepcion/citas")
@PreAuthorize("hasRole('RECEPCIONISTA')")
public class CitaController {

    private final CitaRepository citas;
    private final PacienteRepository pacientes;
    private final UsuarioRepository usuarios;
    private final ServicioRepository servicios;
    private final CitaHistorialRepository historial;
    private final Parametros params;
    private final Auditor auditor;
    private final UsuarioActual usuarioActual;

    public CitaController(CitaRepository citas, PacienteRepository pacientes,
                          UsuarioRepository usuarios, ServicioRepository servicios,
                          CitaHistorialRepository historial,
                          Parametros params, Auditor auditor, UsuarioActual usuarioActual) {
        this.citas = citas;
        this.pacientes = pacientes;
        this.usuarios = usuarios;
        this.servicios = servicios;
        this.historial = historial;
        this.params = params;
        this.auditor = auditor;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("citas", citas.findAllByOrderByFechaAscHoraAsc()
                .stream().map(CitaDto::de).toList());
        return "recepcion/citas";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Long medicoId,
                        @RequestParam(required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        Model model) {
        cargarFormulario(model, medicoId, fecha, null, null);
        return "recepcion/cita-form";
    }

    @PostMapping("/guardar")
    @Transactional
    public String guardar(@RequestParam Long medicoId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          @RequestParam String hora,
                          @RequestParam Long pacienteId,
                          @RequestParam(required = false) Long servicioId,
                          @RequestParam(required = false) String motivo,
                          Model model,
                          RedirectAttributes flash) {

        LocalTime h = LocalTime.parse(hora);
        Usuario medico = usuarios.findById(medicoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Paciente paciente = pacientes.findById(pacienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (servicioId == null) {
            model.addAttribute("error", "El servicio es obligatorio.");
            cargarFormulario(model, medicoId, fecha, null, null);
            return "recepcion/cita-form";
        }
        Servicio servicio = servicios.findById(servicioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!servicio.isActivo()) {
            model.addAttribute("error", "El servicio seleccionado no está activo.");
            cargarFormulario(model, medicoId, fecha, null, servicioId);
            return "recepcion/cita-form";
        }

        String error = validarBloque(medico, paciente, fecha, h, null);
        if (error != null) {
            model.addAttribute("error", error);
            cargarFormulario(model, medicoId, fecha, null, servicioId);
            return "recepcion/cita-form";
        }

        Cita cita;
        try {
            // RN-07: la restricción UNIQUE de BD cubre solicitudes simultáneas.
            cita = citas.saveAndFlush(new Cita(paciente, medico, fecha, h,
                    motivo == null ? "" : motivo.trim(), servicio, servicio.getPrecioActual()));
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", "Ese horario acaba de ser ocupado. Elige otro bloque.");
            cargarFormulario(model, medicoId, fecha, null, servicioId);
            return "recepcion/cita-form";
        }
        auditor.registrar("CREACION_CITA", "Cita", cita.getId(),
                paciente.getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Cita agendada correctamente.");
        return "redirect:/recepcion/citas";
    }

    @GetMapping("/{id}/cancelar")
    public String cancelarForm(@PathVariable Long id, Model model) {
        model.addAttribute("cita", CitaDto.de(cita(id)));
        return "recepcion/cancelar";
    }

    @PostMapping("/{id}/cancelar")
    @Transactional
    public String cancelar(@PathVariable Long id,
                           @RequestParam(required = false) String motivo,
                           Model model,
                           RedirectAttributes flash) {
        Cita cita = cita(id);

        String error = validarOperacionSobreAgendada(cita, motivo);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("cita", CitaDto.de(cita));
            return "recepcion/cancelar";
        }

        cita.setEstado(EstadoCita.CANCELADA);
        // RN-07: al liberar el bloque, el UNIQUE permite reutilizarlo.
        cita.setBloqueActivo(null);
        citas.save(cita);
        auditor.registrar("CANCELACION_CITA", "Cita", cita.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "La cita fue cancelada y el bloque quedó libre.");
        return "redirect:/recepcion/citas";
    }

    @GetMapping("/{id}/reprogramar")
    public String reprogramarForm(@PathVariable Long id,
                                  @RequestParam(required = false) Long medicoId,
                                  @RequestParam(required = false)
                                  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                  Model model) {
        Cita cita = cita(id);
        model.addAttribute("cita", CitaDto.de(cita));
        cargarFormulario(model, medicoId == null ? cita.getMedico().getId() : medicoId,
                fecha, cita.getId(),
                cita.getServicio() == null ? null : cita.getServicio().getId());
        return "recepcion/reprogramar";
    }

    @PostMapping("/{id}/reprogramar")
    @Transactional
    public String reprogramar(@PathVariable Long id,
                              @RequestParam Long medicoId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                              @RequestParam String hora,
                              @RequestParam(required = false) String motivo,
                              Authentication auth,
                              Model model,
                              RedirectAttributes flash) {
        Usuario recepcionista = usuarioActual.obtener(auth);
        Cita cita = cita(id);
        LocalTime h = LocalTime.parse(hora);
        Usuario medico = usuarios.findById(medicoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String error = validarOperacionSobreAgendada(cita, motivo);
        if (error == null) {
            error = validarBloque(medico, cita.getPaciente(), fecha, h, cita.getId());
        }
        if (error == null && cita.getFecha().equals(fecha) && cita.getHora().equals(h)) {
            error = "La nueva cita debe ser diferente al bloque actual.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("cita", CitaDto.de(cita));
            cargarFormulario(model, medicoId, fecha, cita.getId(), null);
            return "recepcion/reprogramar";
        }

        historial.save(new CitaHistorial(cita, cita.getFecha(), cita.getHora(),
                fecha, h, motivo.trim(), recepcionista, Instant.now()));
        cita.setMedico(medico);
        cita.setFecha(fecha);
        cita.setHora(h);
        citas.save(cita);
        auditor.registrar("REPROGRAMACION_CITA", "Cita", cita.getId(),
                cita.getPaciente().getId(), "PERMITIDO");
        flash.addFlashAttribute("mensaje", "La cita fue reprogramada y se conservó el bloque anterior.");
        return "redirect:/recepcion/citas";
    }

    private Cita cita(Long id) {
        return citas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // RN-08
    private String validarOperacionSobreAgendada(Cita cita, String motivo) {
        if (cita.getEstado() != EstadoCita.AGENDADA) {
            return "Solo se pueden cancelar o reprogramar citas Agendadas.";
        }
        if (motivo == null || motivo.isBlank()) {
            return "El motivo es obligatorio.";
        }
        LocalDateTime inicio = LocalDateTime.of(cita.getFecha(), cita.getHora());
        if (LocalDateTime.now().plusHours(params.getAntelacionMinimaHoras()).isAfter(inicio)) {
            return "La operación exige al menos " + params.getAntelacionMinimaHoras()
                    + " horas de antelación.";
        }
        return null;
    }

    // RN-07
    private String validarBloque(Usuario medico, Paciente paciente, LocalDate fecha,
                                 LocalTime hora, Long excluirCitaId) {
        if (medico.getRol() != Rol.MEDICO || !medico.isActivo()) {
            return "El médico seleccionado no está disponible.";
        }
        LocalDate hoy = LocalDate.now();
        if (fecha.isBefore(hoy)) {
            return "La fecha no puede ser anterior a hoy.";
        }
        if (fecha.isAfter(hoy.plusDays(params.getAnticipacionMaximaDias()))) {
            return "No se puede agendar con más de "
                    + params.getAnticipacionMaximaDias() + " días de anticipación.";
        }
        if (esFinDeSemana(fecha)) {
            return "La clínica atiende de lunes a viernes.";
        }
        if (hora.isBefore(params.getHorarioInicio()) || !hora.isBefore(params.getHorarioFin())) {
            return "El horario debe estar entre " + params.getHorarioInicio()
                    + " y " + params.getHorarioFin() + ".";
        }
        long minutos = java.time.Duration.between(params.getHorarioInicio(), hora).toMinutes();
        if (minutos % params.getBloqueMinutos() != 0) {
            return "El horario debe coincidir con un bloque de "
                    + params.getBloqueMinutos() + " minutos.";
        }
        if (fecha.equals(hoy) && hora.isBefore(LocalTime.now())) {
            return "No se puede agendar en una hora que ya pasó.";
        }
        boolean medicoOcupado = excluirCitaId == null
                ? citas.existsByMedicoAndFechaAndHoraAndEstadoNot(medico, fecha, hora, EstadoCita.CANCELADA)
                : citas.existsByMedicoAndFechaAndHoraAndEstadoNotAndIdNot(medico, fecha, hora, EstadoCita.CANCELADA, excluirCitaId);
        if (medicoOcupado) {
            return "Ese bloque ya está ocupado para el médico.";
        }
        boolean pacienteOcupado = excluirCitaId == null
                ? citas.existsByPacienteAndFechaAndHoraAndEstadoNot(paciente, fecha, hora, EstadoCita.CANCELADA)
                : citas.existsByPacienteAndFechaAndHoraAndEstadoNotAndIdNot(paciente, fecha, hora, EstadoCita.CANCELADA, excluirCitaId);
        if (pacienteOcupado) {
            return "El paciente ya tiene una cita que se traslapa.";
        }
        return null;
    }

    private void cargarFormulario(Model model, Long medicoId, LocalDate fecha,
                                  Long excluirCitaId, Long servicioId) {
        model.addAttribute("medicos", usuarios.findByRolAndActivoTrue(Rol.MEDICO));
        model.addAttribute("pacientes", pacientes.findAll());
        model.addAttribute("servicios", servicios.findAllByOrderByNombreAsc());
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("medicoSel", medicoId);
        model.addAttribute("fechaSel", fecha);
        model.addAttribute("servicioSel", servicioId);

        if (medicoId != null && fecha != null) {
            if (fecha.isBefore(LocalDate.now())) {
                model.addAttribute("aviso", "La fecha no puede ser anterior a hoy.");
            } else if (fecha.isAfter(LocalDate.now().plusDays(params.getAnticipacionMaximaDias()))) {
                model.addAttribute("aviso", "La fecha supera la anticipación máxima permitida.");
            } else if (esFinDeSemana(fecha)) {
                model.addAttribute("aviso", "La clínica atiende de lunes a viernes.");
            } else {
                model.addAttribute("horarios", horariosLibres(medicoId, fecha, excluirCitaId));
            }
        }
    }

    private boolean esFinDeSemana(LocalDate fecha) {
        return fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private List<LocalTime> horariosLibres(Long medicoId, LocalDate fecha, Long excluirCitaId) {
        List<LocalTime> libres = new ArrayList<>();
        if (fecha.isBefore(LocalDate.now()) || esFinDeSemana(fecha)) {
            return libres;
        }

        Usuario medico = usuarios.findById(medicoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Set<LocalTime> ocupados = citas.findByMedicoAndFecha(medico, fecha).stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA)
                .filter(c -> excluirCitaId == null || !c.getId().equals(excluirCitaId))
                .map(Cita::getHora)
                .collect(Collectors.toSet());

        for (LocalTime h = params.getHorarioInicio();
             h.isBefore(params.getHorarioFin());
             h = h.plusMinutes(params.getBloqueMinutos())) {
            boolean yaPaso = fecha.equals(LocalDate.now()) && h.isBefore(LocalTime.now());
            if (!ocupados.contains(h) && !yaPaso) {
                libres.add(h);
            }
        }
        return libres;
    }
}
