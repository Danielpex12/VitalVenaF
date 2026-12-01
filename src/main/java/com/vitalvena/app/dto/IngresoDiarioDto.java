package com.vitalvena.app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IngresoDiarioDto(LocalDate fecha, BigDecimal total) {
}
