package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.dto.CitaDto;
import com.vitalvena.app.dto.DiagnosticoDto;
import com.vitalvena.app.dto.SesionTratamientoDto;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Paciente;
import com.vitalvena.app.model.SesionTratamiento;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.DiagnosticoRepository;
import com.vitalvena.app.repository.SesionTratamientoRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
@RequestMapping("/paciente")
@PreAuthorize("hasRole('PACIENTE')")
public class PacientePortalController {

    private final UsuarioActual usuarioActual;
    private final CitaRepository citas;
    private final SesionTratamientoRepository sesiones;
    private final DiagnosticoRepository diagnosticos;
    private final Auditor auditor;

    public PacientePortalController(UsuarioActual usuarioActual, CitaRepository citas,
                                    SesionTratamientoRepository sesiones,
                                    DiagnosticoRepository diagnosticos, Auditor auditor) {
        this.usuarioActual = usuarioActual;
        this.citas = citas;
        this.sesiones = sesiones;
        this.diagnosticos = diagnosticos;
        this.auditor = auditor;
    }

    @GetMapping("/citas")
    public String citas(Authentication auth, Model model) {
        Paciente paciente = paciente(auth);
        model.addAttribute("citas", citas
                .findByPacienteAndFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                        paciente, LocalDate.now(), EstadoCita.AGENDADA).stream()
                .map(CitaDto::de)
                .toList());
        return "paciente/citas";
    }

    @GetMapping("/documentos")
    public String documentos(Authentication auth, Model model) {
        Paciente paciente = paciente(auth);
        model.addAttribute("documentos", sesiones
                .findByCitaPacienteIdOrderByCreadoEnAsc(paciente.getId()).stream()
                .map(SesionTratamientoDto::de)
                .toList());
        model.addAttribute("diagnosticos", diagnosticos
                .findByCitaPacienteIdOrderByCreadoEnAsc(paciente.getId()).stream()
                .map(DiagnosticoDto::de)
                .toList());
        return "paciente/documentos";
    }

    @GetMapping("/documentos/{id}/pdf")
    public ResponseEntity<Resource> pdf(@PathVariable Long id, Authentication auth) {
        Paciente paciente = paciente(auth);
        SesionTratamiento sesion = sesiones.findByIdAndPacienteId(id, paciente.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));

        Resource pdf = new ClassPathResource("documentos/recomendaciones-postoperatorias.pdf");
        if (!pdf.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        auditor.registrar("DESCARGA_DOCUMENTO", "SesionTratamiento", sesion.getId(),
                paciente.getId(), "PERMITIDO");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"documento-post-operatorio-" + sesion.getId() + ".pdf\"")
                .body(pdf);
    }

    private Paciente paciente(Authentication auth) {
        Paciente paciente = usuarioActual.obtener(auth).getPaciente();
        if (paciente == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return paciente;
    }
}
