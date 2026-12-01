package com.vitalvena.app.dto;

public record InsumoDto(Long id, String nombre, int stock, int stockMinimo, boolean alerta) {
}
