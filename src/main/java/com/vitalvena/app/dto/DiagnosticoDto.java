package com.vitalvena.app.dto;

import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.model.Diagnostico;

public record DiagnosticoDto(Long id, String fecha, String resumen, String observaciones, String autor) {

    public static DiagnosticoDto de(Diagnostico d) {
        return new DiagnosticoDto(d.getId(), Fechas.bogota(d.getCreadoEn()), d.getResumen(),
                d.getObservaciones(), d.getAutor().getNombre());
    }
}
