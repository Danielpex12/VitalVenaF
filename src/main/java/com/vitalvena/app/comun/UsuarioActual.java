package com.vitalvena.app.comun;

import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UsuarioActual {

    private final UsuarioRepository repo;

    public UsuarioActual(UsuarioRepository repo) {
        this.repo = repo;
    }

    public Usuario obtener(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return repo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
