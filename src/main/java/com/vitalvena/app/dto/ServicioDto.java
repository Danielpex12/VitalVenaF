package com.vitalvena.app.dto;

import com.vitalvena.app.model.Servicio;

import java.math.BigDecimal;

public record ServicioDto(Long id, String nombre, BigDecimal precio, boolean activo) {

    public static ServicioDto de(Servicio s) {
        return new ServicioDto(s.getId(), s.getNombre(), s.getPrecioActual(), s.isActivo());
    }
}
