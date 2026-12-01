package com.vitalvena.app.auditoria;

import com.vitalvena.app.model.EventoAuditoria;
import com.vitalvena.app.repository.EventoAuditoriaRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class Auditor {

    private final EventoAuditoriaRepository repo;

    public Auditor(EventoAuditoriaRepository repo) {
        this.repo = repo;
    }

    // RN-18
    public void registrar(String accion, String entidad, Long entidadId,
                          Long pacienteId, String resultado) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String usuario = null;
        String rol = null;
        if (auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {
            usuario = auth.getName();
            rol = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(a -> a.startsWith("ROLE_"))
                    .map(a -> a.substring("ROLE_".length()))
                    .findFirst()
                    .orElse(null);
        }

        repo.save(new EventoAuditoria(recortar(usuario, 255), recortar(rol, 50),
                recortar(accion, 100), recortar(entidad, 100), entidadId,
                pacienteId, recortar(resultado, 30), Instant.now()));
    }

    private String recortar(String valor, int maximo) {
        if (valor == null || valor.length() <= maximo) {
            return valor;
        }
        return valor.substring(0, maximo);
    }
}
