package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.config.Parametros;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Paciente;
import com.vitalvena.app.model.Rol;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.PacienteRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/usuarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioAdminController {

    private final UsuarioRepository repo;
    private final PacienteRepository pacienteRepo;
    private final PasswordEncoder enc;
    private final Parametros params;
    private final Auditor auditor;

    public UsuarioAdminController(UsuarioRepository repo, PacienteRepository pacienteRepo, PasswordEncoder enc,
                                  Parametros params, Auditor auditor) {
        this.repo = repo;
        this.pacienteRepo = pacienteRepo;
        this.enc = enc;
        this.params = params;
        this.auditor = auditor;
    }

    @GetMapping
    public String listar(Authentication auth, Model model) {
        model.addAttribute("usuarios", repo.findAll());
        model.addAttribute("actual", auth.getName());
        return "admin/usuarios";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        cargarFormulario(model);
        return "admin/usuario-form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String nombre,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam Rol rol,
                          @RequestParam(required = false) Long pacienteId,
                          Model model,
                          RedirectAttributes flash) {

        String correo = email.trim().toLowerCase();
        List<Paciente> pacientes = pacienteRepo.findAtendidosSinUsuario(EstadoCita.ATENDIDA);
        Paciente paciente = resolverPaciente(rol, pacienteId, pacientes);
        String error = validarGuardado(nombre, correo, password, rol, pacienteId, paciente);

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("nombre", nombre);
            model.addAttribute("email", email);
            model.addAttribute("rolSel", rol);
            model.addAttribute("pacienteIdSel", pacienteId);
            cargarFormulario(model);
            return "admin/usuario-form";
        }

        Usuario creado = repo.save(new Usuario(nombre.trim(), correo, enc.encode(password), rol, rol == Rol.PACIENTE ? paciente : null));
        auditor.registrar("CREACION_USUARIO", "Usuario", creado.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Usuario creado correctamente.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                Authentication auth,
                                RedirectAttributes flash) {
        Usuario u = repo.findById(id).orElseThrow();

        if (u.getEmail().equals(auth.getName())) {
            flash.addFlashAttribute("error", "No puedes desactivar tu propia cuenta.");
            return "redirect:/admin/usuarios";
        }

        u.setActivo(!u.isActivo());
        repo.save(u);
        auditor.registrar("CAMBIO_ESTADO_USUARIO", "Usuario", u.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje",
                u.isActivo() ? "Usuario activado." : "Usuario desactivado.");
        return "redirect:/admin/usuarios";
    }

    private String validarGuardado(String nombre, String correo, String password, Rol rol, Long pacienteId, Paciente paciente) {
        if (nombre.isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (correo.isBlank()) {
            return "El correo es obligatorio.";
        }
        if (repo.existsByEmail(correo)) {
            return "Ya existe un usuario con ese correo.";
        }
        if (!cumplePoliticaPassword(password)) {
            return "La contraseña debe tener al menos " + params.getPasswordMinLongitud()
                    + " caracteres e incluir al menos una letra y un número.";
        }
        if (rol == Rol.PACIENTE && (pacienteId == null || paciente == null || repo.existsByPacienteId(pacienteId))) {
            return "Debe seleccionar un paciente atendido que no tenga usuario asociado.";
        }
        return null;
    }

    private Paciente resolverPaciente(Rol rol, Long pacienteId, List<Paciente> pacientes) {
        if (rol != Rol.PACIENTE || pacienteId == null) {
            return null;
        }
        for (Paciente p : pacientes) {
            if (pacienteId.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }

    private void cargarFormulario(Model model) {
        model.addAttribute("roles", Rol.values());
        model.addAttribute("pacientes", pacienteRepo.findAtendidosSinUsuario(EstadoCita.ATENDIDA));
    }

    private boolean cumplePoliticaPassword(String password) {
        return password != null
                && password.length() >= params.getPasswordMinLongitud()
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*[0-9].*");
    }
}