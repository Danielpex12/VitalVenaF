package com.vitalvena.app.controller;

import com.vitalvena.app.config.Parametros;
import com.vitalvena.app.dto.IngresoServicioDto;
import com.vitalvena.app.dto.ReporteDto;
import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.SesionTratamiento;
import com.vitalvena.app.repository.CitaRepository;
import com.vitalvena.app.repository.SesionTratamientoRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/reportes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminReporteController {

    private final CitaRepository citaRepo;
    private final SesionTratamientoRepository sesionRepo;
    private final Parametros parametros;

    public AdminReporteController(CitaRepository citaRepo, SesionTratamientoRepository sesionRepo,
                                  Parametros parametros) {
        this.citaRepo = citaRepo;
        this.sesionRepo = sesionRepo;
        this.parametros = parametros;
    }

    @GetMapping
    public String reporte(@RequestParam(required = false) LocalDate desde,
                          @RequestParam(required = false) LocalDate hasta,
                          Model model) { return cargarReporte(desde,hasta,model); }

    @GetMapping("/ocupacion")
    public String ocupacion(@RequestParam(required = false) LocalDate desde,
                            @RequestParam(required = false) LocalDate hasta,
                            Model model) { return cargarReporte(desde,hasta,model); }

    @GetMapping("/ingresos")
    public String ingresos(@RequestParam(required = false) LocalDate desde,
                           @RequestParam(required = false) LocalDate hasta,
                           Model model) { return cargarReporte(desde,hasta,model); }

    private String cargarReporte(LocalDate desde, LocalDate hasta, Model model) {
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = desde == null ? hoy.minusDays(7) : desde;
        LocalDate fin = hasta == null ? hoy : hasta;
        model.addAttribute("desde", inicio);
        model.addAttribute("hasta", fin);
        if (inicio.isAfter(fin)) {
            model.addAttribute("error", "El rango de fechas es inválido: la fecha inicial debe ser anterior o igual a la final.");
            return "admin/reportes";
        }

        int bloques = bloquesDisponibles(inicio, fin);
        long ocupados = citaRepo.countByFechaBetweenAndEstadoNot(inicio, fin, EstadoCita.CANCELADA);
        long agendadas = citaRepo.countByFechaBetweenAndEstado(inicio, fin, EstadoCita.AGENDADA);
        long enTriaje = citaRepo.countByFechaBetweenAndEstado(inicio, fin, EstadoCita.EN_TRIAJE);
        long enConsulta = citaRepo.countByFechaBetweenAndEstado(inicio, fin, EstadoCita.EN_CONSULTA);
        long atendidas = citaRepo.countByFechaBetweenAndEstado(inicio, fin, EstadoCita.ATENDIDA);
        long canceladas = citaRepo.countByFechaBetweenAndEstado(inicio, fin, EstadoCita.CANCELADA);

        List<SesionTratamiento> sesiones = sesionRepo
                .findByCitaFechaBetweenAndCitaEstadoOrderByCitaFechaAsc(inicio, fin, EstadoCita.ATENDIDA);
        BigDecimal ingresos = BigDecimal.ZERO;
        Map<String, BigDecimal> porServicio = new LinkedHashMap<>();
        for (SesionTratamiento s : sesiones) {
            BigDecimal precio = s.getPrecioRegistrado() == null ? BigDecimal.ZERO : s.getPrecioRegistrado();
            ingresos = ingresos.add(precio);
            porServicio.merge(s.getServicio().getNombre(), precio, BigDecimal::add);
        }
        List<IngresoServicioDto> desglose = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> e : porServicio.entrySet()) {
            desglose.add(new IngresoServicioDto(e.getKey(), e.getValue()));
        }
        int ocupacion = bloques == 0 ? 0 : (int) Math.round(ocupados * 100.0 / bloques);

        model.addAttribute("reporte", new ReporteDto(ingresos, ocupacion, bloques, ocupados,
                agendadas, enTriaje, enConsulta, atendidas, canceladas, desglose));
        return "admin/reportes";
    }

    private int bloquesDisponibles(LocalDate desde, LocalDate hasta) {
        int bloquesPorDia = (int) (Duration.between(parametros.getHorarioInicio(),
                parametros.getHorarioFin()).toMinutes() / parametros.getBloqueMinutos());
        int diasHabiles = 0;
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            DayOfWeek dia = d.getDayOfWeek();
            if (dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY) {
                diasHabiles++;
            }
        }
        return diasHabiles * Math.max(bloquesPorDia, 0);
    }
}
