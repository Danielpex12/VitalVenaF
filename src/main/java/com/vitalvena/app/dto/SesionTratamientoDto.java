package com.vitalvena.app.dto;

import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.model.SesionTratamiento;

import java.math.BigDecimal;

public record SesionTratamientoDto(Long id, String fecha, String servicio, String zona,
                                   String observaciones, int numero, BigDecimal precio,
                                   String autor) {

    public static SesionTratamientoDto de(SesionTratamiento s) {
        return new SesionTratamientoDto(s.getId(), Fechas.bogota(s.getCreadoEn()),
                s.getServicio().getNombre(), s.getZona(), s.getObservaciones(),
                s.getNumeroSesion(), s.getPrecioRegistrado(), s.getAutor().getNombre());
    }
}
