package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.comun.UsuarioActual;
import com.vitalvena.app.dto.CitaDto;
import com.vitalvena.app.dto.InsumoDto;
import com.vitalvena.app.dto.MovimientoInventarioDto;
import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Insumo;
import com.vitalvena.app.model.MovimientoInventario;
import com.vitalvena.app.model.TipoMovimiento;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.InsumoRepository;
import com.vitalvena.app.repository.MovimientoInventarioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/enfermeria/inventario")
@PreAuthorize("hasRole('AUXILIAR_ENFERMERIA')")
public class EnfermeriaInventarioController {

    private final InsumoRepository insumos;
    private final MovimientoInventarioRepository movimientos;
    private final CitaRepository citas;
    private final UsuarioActual usuarioActual;
    private final Auditor auditor;

    public EnfermeriaInventarioController(InsumoRepository insumos,
                                          MovimientoInventarioRepository movimientos,
                                          CitaRepository citas,
                                          UsuarioActual usuarioActual,
                                          Auditor auditor) {
        this.insumos = insumos;
        this.movimientos = movimientos;
        this.citas = citas;
        this.usuarioActual = usuarioActual;
        this.auditor = auditor;
    }

    @GetMapping("")
    public String inventario(Model model) {
        Set<Long> alertas = insumos.findEnAlerta().stream()
                .map(Insumo::getId)
                .collect(Collectors.toSet());
        model.addAttribute("insumos", insumos.findAllByOrderByNombreAsc().stream()
                .map(i -> new InsumoDto(i.getId(), i.getNombre(), i.getStock(),
                        i.getStockMinimo(), alertas.contains(i.getId())))
                .toList());
        model.addAttribute("movimientos", movimientos.findAll(
                        PageRequest.of(0, 20, Sort.by("creadoEn").descending()))
                .getContent().stream()
                .map(this::aDto)
                .toList());
        model.addAttribute("citasHoy", citas.findByFechaAndEstadoNotOrderByHoraAsc(
                        LocalDate.now(), EstadoCita.CANCELADA).stream()
                .map(CitaDto::de)
                .toList());
        return "enfermeria/inventario";
    }

    @GetMapping("/nuevo")
    public String nuevo() {
        return "enfermeria/insumo-form";
    }

    @PostMapping("/insumos")
    public String crearInsumo(@RequestParam String nombre,
                              @RequestParam int stockActual,
                              @RequestParam int stockMinimo,
                              Model model,
                              RedirectAttributes flash) {
        String limpio = nombre == null ? "" : nombre.trim();
        String error = null;

        if (limpio.isBlank()) {
            error = "El nombre del insumo es obligatorio.";
        } else if (insumos.existsByNombreIgnoreCase(limpio)) {
            error = "Ya existe un insumo con ese nombre.";
        } else if (stockActual < 0 || stockMinimo < 0) {
            error = "El stock y el mínimo no pueden ser negativos.";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("nombre", nombre);
            model.addAttribute("stockActual", stockActual);
            model.addAttribute("stockMinimo", stockMinimo);
            return "enfermeria/insumo-form";
        }

        Insumo nuevo = insumos.save(new Insumo(limpio, stockActual, stockMinimo));
        auditor.registrar("CREACION_INSUMO", "Insumo", nuevo.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Insumo registrado correctamente.");
        return "redirect:/enfermeria/inventario";
    }

    @PostMapping("/movimiento")
    @Transactional
    public String movimiento(@RequestParam Long insumoId,
                             @RequestParam TipoMovimiento tipo,
                             @RequestParam int cantidad,
                             @RequestParam(required = false) Long citaId,
                             @RequestParam(required = false) String motivo,
                             Authentication auth,
                             RedirectAttributes flash) {
        Usuario usuario = usuarioActual.obtener(auth);
        Insumo insumo = insumos.findById(insumoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Cita cita = null;
        if (tipo == TipoMovimiento.CONSUMO) {
            if (cantidad <= 0) {
                return error(flash, "La cantidad de consumo debe ser mayor a cero.");
            }
            if (citaId == null) {
                return error(flash, "El consumo requiere una cita del día.");
            }
            cita = citas.findById(citaId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (!cita.esDelDia(LocalDate.now()) || cita.getEstado() == EstadoCita.CANCELADA) {
                return error(flash, "El consumo requiere una cita del día no cancelada.");
            }
            if (cantidad > insumo.getStock()) {
                return errorStock(flash, "No hay stock suficiente para el consumo.");
            }
        } else if (tipo == TipoMovimiento.REPOSICION) {
            if (cantidad <= 0) {
                return error(flash, "La cantidad de reposición debe ser mayor a cero.");
            }
        } else if (cantidad == 0) {
            return error(flash, "El ajuste requiere una cantidad diferente de cero.");
        } else if (motivo == null || motivo.isBlank()) {
            return error(flash, "El ajuste requiere un motivo.");
        }

        int stock = insumo.getStock() + (tipo == TipoMovimiento.CONSUMO ? -cantidad : cantidad);
        if (stock < 0) {
            return errorStock(flash, "El stock no puede quedar negativo.");
        }
        insumo.setStock(stock);
        insumos.save(insumo);

        String motivoGuardado = tipo == TipoMovimiento.AJUSTE ? motivo.trim() : null;
        movimientos.save(new MovimientoInventario(insumo, tipo, cantidad,
                usuario, tipo == TipoMovimiento.CONSUMO ? cita : null,
                motivoGuardado, Instant.now()));
        auditor.registrar("MOVIMIENTO_INSUMO", "Insumo", insumo.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Movimiento registrado correctamente.");
        return "redirect:/enfermeria/inventario";
    }

    private String error(RedirectAttributes flash, String mensaje) {
        flash.addFlashAttribute("error", mensaje);
        return "redirect:/enfermeria/inventario";
    }

    private String errorStock(RedirectAttributes flash, String mensaje) {
        flash.addFlashAttribute("stock", mensaje);
        return error(flash, mensaje);
    }

    private MovimientoInventarioDto aDto(MovimientoInventario m) {
        return new MovimientoInventarioDto(Fechas.bogota(m.getCreadoEn()), m.getTipo().name(),
                m.getCantidad(), m.getInsumo().getNombre(), m.getMotivo(),
                m.getUsuario().getNombre());
    }
}
