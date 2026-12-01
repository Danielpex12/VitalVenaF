package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.dto.EventoAuditoriaDto;
import com.vitalvena.app.model.EventoAuditoria;
import com.vitalvena.app.repository.EventoAuditoriaRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/auditoria")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminAuditoriaController {

    private final EventoAuditoriaRepository repo;
    private final Auditor auditor;

    public AdminAuditoriaController(EventoAuditoriaRepository repo, Auditor auditor) {
        this.repo = repo;
        this.auditor = auditor;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String usuario,
                         @RequestParam(required = false) String accion,
                         @RequestParam(required = false) LocalDate desde,
                         @RequestParam(required = false) LocalDate hasta,
                         Model model) {
        String usuarioFiltro = normalizar(usuario);
        String accionFiltro = normalizar(accion);
        Instant desdeUtc = desde == null ? null : desde.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant hastaUtc = hasta == null ? null : hasta.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusNanos(1);

        List<EventoAuditoriaDto> eventos = repo.buscar(usuarioFiltro, accionFiltro, desdeUtc, hastaUtc).stream()
                .map(this::dto)
                .toList();
        auditor.registrar("ACCESO_AUDITORIA", "EventoAuditoria", null, null, "PERMITIDO");

        Map<String, Object> filtros = new HashMap<>();
        filtros.put("usuario", usuarioFiltro == null ? "" : usuarioFiltro);
        filtros.put("accion", accionFiltro == null ? "" : accionFiltro);
        filtros.put("desde", desde);
        filtros.put("hasta", hasta);
        model.addAttribute("eventos", eventos);
        model.addAttribute("filtros", filtros);
        return "admin/auditoria";
    }

    private EventoAuditoriaDto dto(EventoAuditoria e) {
        return EventoAuditoriaDto.de(e);
    }

    private String normalizar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
