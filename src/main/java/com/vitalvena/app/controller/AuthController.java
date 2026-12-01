package com.vitalvena.app.controller;

import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.InsumoRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    private final UsuarioRepository repo;
    private final InsumoRepository insumos;

    public AuthController(UsuarioRepository repo, InsumoRepository insumos) {
        this.repo = repo;
        this.insumos = insumos;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Usuario u = repo.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("nombre", u.getNombre());
        model.addAttribute("rol", u.getRol().name());
        model.addAttribute("rolEtiqueta", u.getRol().getEtiqueta());
        model.addAttribute("alertasInsumos", insumos.findEnAlerta().size());
        return "dashboard";
    }
}
