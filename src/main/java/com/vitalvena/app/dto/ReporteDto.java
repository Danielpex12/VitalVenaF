package com.vitalvena.app.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReporteDto(BigDecimal ingresos, int ocupacion, int bloques, long ocupados,
                         long agendadas, long enTriaje, long enConsulta, long atendidas,
                         long canceladas, List<IngresoServicioDto> porServicio) {
}
