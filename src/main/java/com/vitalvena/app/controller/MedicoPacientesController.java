package com.vitalvena.app.controller;

import com.vitalvena.app.dto.PacienteHistoriaDto;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/medico/pacientes")
@PreAuthorize("hasRole('MEDICO')")
public class MedicoPacientesController {

    private final CitaRepository citas;
    private final UsuarioRepository usuarios;

    public MedicoPacientesController(CitaRepository citas, UsuarioRepository usuarios) {
        this.citas = citas;
        this.usuarios = usuarios;
    }

    @GetMapping
    public String listar(Authentication auth, Model model) {
        Usuario medico = usuarios.findByEmail(auth.getName()).orElseThrow();
        List<PacienteHistoriaDto> pacientes = citas.findByMedico(medico).stream()
                .filter(c -> c.getEstado() != null)
                .map(cita -> cita.getPaciente())
                .collect(Collectors.toMap(
                        paciente -> paciente.getId(),
                        PacienteHistoriaDto::de,
                        (primero, segundo) -> primero,
                        LinkedHashMap::new))
                .values().stream()
                .sorted(Comparator.comparing(PacienteHistoriaDto::nombre)
                        .thenComparing(PacienteHistoriaDto::documento))
                .toList();

        model.addAttribute("pacientes", pacientes);
        return "medico/pacientes";
    }
}
