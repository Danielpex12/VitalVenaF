package com.vitalvena.app.dto;

public record AdendaDto(Long id, String entidadTipo, Long entidadId, String motivo,
                        String texto, String autor, String fecha) {
}
