package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.dto.ServicioDto;
import com.vitalvena.app.model.Servicio;
import com.vitalvena.app.model.ServicioPrecio;
import com.vitalvena.app.repository.ServicioPrecioRepository;
import com.vitalvena.app.repository.ServicioRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.Instant;

@Controller
@RequestMapping("/admin/servicios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminServicioController {

    private final ServicioRepository servicioRepo;
    private final ServicioPrecioRepository precioRepo;
    private final Auditor auditor;

    public AdminServicioController(ServicioRepository servicioRepo, ServicioPrecioRepository precioRepo,
                                   Auditor auditor) {
        this.servicioRepo = servicioRepo;
        this.precioRepo = precioRepo;
        this.auditor = auditor;
    }

    @GetMapping({"", "/"})
    public String listar(Model model) {
        model.addAttribute("servicios", servicioRepo.findAllByOrderByNombreAsc().stream()
                .map(ServicioDto::de).toList());
        return "admin/servicios";
    }

    @GetMapping("/nuevo")
    public String nuevo() {
        return "admin/servicio-form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String nombre,
                          @RequestParam(required = false) BigDecimal precio,
                          Model model,
                          RedirectAttributes flash) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String error = validarNuevo(nombreLimpio, precio);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("nombre", nombreLimpio);
            model.addAttribute("precio", precio);
            return "admin/servicio-form";
        }
        Servicio servicio = servicioRepo.save(new Servicio(nombreLimpio, precio));
        precioRepo.save(new ServicioPrecio(servicio, precio, Instant.now()));
        auditor.registrar("CREACION_SERVICIO", "Servicio", servicio.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Servicio creado correctamente.");
        return "redirect:/admin/servicios";
    }

    @PostMapping("/{id}/precio")
    public String cambiarPrecio(@PathVariable Long id,
                                @RequestParam(required = false) BigDecimal precio,
                                RedirectAttributes flash) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            flash.addFlashAttribute("error", "El precio debe ser mayor a cero.");
            return "redirect:/admin/servicios";
        }
        Servicio servicio = servicioRepo.findById(id).orElseThrow();
        servicio.setPrecioActual(precio);
        servicioRepo.save(servicio);
        precioRepo.save(new ServicioPrecio(servicio, precio, Instant.now()));
        auditor.registrar("CAMBIO_PRECIO", "Servicio", servicio.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Precio actualizado correctamente.");
        return "redirect:/admin/servicios";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes flash) {
        Servicio servicio = servicioRepo.findById(id).orElseThrow();
        servicio.setActivo(false);
        servicioRepo.save(servicio);
        auditor.registrar("DESACTIVACION_SERVICIO", "Servicio", servicio.getId(), null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Servicio desactivado correctamente.");
        return "redirect:/admin/servicios";
    }

    private String validarNuevo(String nombre, BigDecimal precio) {
        if (nombre.isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            return "El precio debe ser mayor a cero.";
        }
        if (servicioRepo.existsByNombreIgnoreCase(nombre)) {
            return "Ya existe un servicio con ese nombre.";
        }
        return null;
    }
}
