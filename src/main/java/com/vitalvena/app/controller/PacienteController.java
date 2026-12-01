package com.vitalvena.app.controller;

import com.vitalvena.app.model.Paciente;
import com.vitalvena.app.repository.PacienteRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;

@Controller
@RequestMapping("/recepcion/pacientes")
@PreAuthorize("hasRole('RECEPCIONISTA')")
public class PacienteController {

    private static final Set<String> TIPOS_DOCUMENTO = Set.of("CC", "TI", "CE", "PA");

    private final PacienteRepository repo;

    public PacienteController(PacienteRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pacientes", repo.findAll());
        return "recepcion/pacientes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("tipoDocumento", "CC");
        return "recepcion/paciente-form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String tipoDocumento,
                          @RequestParam String nombres,
                          @RequestParam String apellidos,
                          @RequestParam(required = false) LocalDate fechaNacimiento,
                          @RequestParam String documento,
                          @RequestParam String telefono,
                          @RequestParam(required = false) String email,
                          Model model,
                          RedirectAttributes flash) {

        String tipo = tipoDocumento.trim().toUpperCase(Locale.ROOT);
        String doc = documento.trim();
        String error = null;

        if (tipo.isBlank() || !TIPOS_DOCUMENTO.contains(tipo)) {
            error = "El tipo de documento no es válido.";
        } else if (nombres.isBlank()) {
            error = "Los nombres son obligatorios.";
        } else if (apellidos.isBlank()) {
            error = "Los apellidos son obligatorios.";
        } else if (doc.isBlank()) {
            error = "El documento es obligatorio.";
        } else if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            error = "La fecha de nacimiento no puede ser futura.";
        } else if (telefono.isBlank()) {
            error = "El teléfono es obligatorio.";
        } else if (repo.existsByTipoDocumentoAndDocumento(tipo, doc)) {
            error = "Ya existe un paciente con ese tipo y número de documento.";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("tipoDocumento", tipoDocumento);
            model.addAttribute("nombres", nombres);
            model.addAttribute("apellidos", apellidos);
            model.addAttribute("fechaNacimiento", fechaNacimiento);
            model.addAttribute("documento", documento);
            model.addAttribute("telefono", telefono);
            model.addAttribute("email", email);
            return "recepcion/paciente-form";
        }

        repo.save(new Paciente(tipo, doc, nombres.trim(), apellidos.trim(),
                fechaNacimiento, telefono.trim(), email == null ? "" : email.trim()));
        flash.addFlashAttribute("mensaje", "Paciente registrado correctamente.");
        return "redirect:/recepcion/pacientes";
    }
}