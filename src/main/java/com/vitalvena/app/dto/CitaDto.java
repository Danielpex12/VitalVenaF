package com.vitalvena.app.dto;

import com.vitalvena.app.model.Cita;
import com.vitalvena.app.model.EstadoCita;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record CitaDto(Long id, Long pacienteId, String pacienteNombre, String pacienteDocumento,
                      Long medicoId, String medicoNombre, LocalDate fecha, LocalTime hora,
                      String motivo, EstadoCita estado, String estadoEtiqueta,
                      Instant horaInicio, Instant horaFin) {

    public static CitaDto de(Cita c) {
        return new CitaDto(c.getId(), c.getPaciente().getId(), c.getPaciente().getNombre(),
                c.getPaciente().getDocumento(), c.getMedico().getId(), c.getMedico().getNombre(),
                c.getFecha(), c.getHora(), c.getMotivo(), c.getEstado(),
                c.getEstado().getEtiqueta(), c.getHoraInicio(), c.getHoraFin());
    }
}
