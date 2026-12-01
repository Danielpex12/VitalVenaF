package com.vitalvena.app.dto;

import com.vitalvena.app.comun.Fechas;
import com.vitalvena.app.model.EventoAuditoria;

public record EventoAuditoriaDto(String fechaHora, String usuario, String rol, String accion,
                                 String entidad, Long entidadId, Long pacienteId,
                                 String resultado) {

    public static EventoAuditoriaDto de(EventoAuditoria evento) {
        return new EventoAuditoriaDto(Fechas.bogota(evento.getFechaHora()), evento.getUsuario(),
                evento.getRol(), evento.getAccion(), evento.getEntidad(), evento.getEntidadId(),
                evento.getPacienteId(), evento.getResultado());
    }
}
