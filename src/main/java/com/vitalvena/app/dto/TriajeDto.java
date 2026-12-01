package com.vitalvena.app.dto;

import java.math.BigDecimal;

public record TriajeDto(Long id, BigDecimal peso, int sistolica, int diastolica,
                        String motivo, String autor, String fecha) {
}
