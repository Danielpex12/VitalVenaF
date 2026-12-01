package com.vitalvena.app.dto;

public record MovimientoInventarioDto(String fecha, String tipo, int cantidad, String insumo,
                                      String motivo, String usuario) {
}
