package com.vitalvena.app.model;

public enum EstadoCita {
    AGENDADA("Agendada"),
    EN_TRIAJE("En triaje"),
    EN_CONSULTA("En consulta"),
    ATENDIDA("Atendida"),
    CANCELADA("Cancelada");

    private final String etiqueta;

    EstadoCita(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
