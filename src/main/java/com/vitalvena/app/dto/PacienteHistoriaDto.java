package com.vitalvena.app.dto;

import com.vitalvena.app.model.Paciente;

public record PacienteHistoriaDto(Long id, String nombre, String documento) {

    public static PacienteHistoriaDto de(Paciente paciente) {
        return new PacienteHistoriaDto(paciente.getId(), paciente.getNombre(),
                paciente.getDocumento());
    }
}
