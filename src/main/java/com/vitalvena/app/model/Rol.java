package com.vitalvena.app.model;

public enum Rol {
    ADMINISTRADOR("Administrador / Gerente"),
    MEDICO("Médico especialista"),
    RECEPCIONISTA("Recepcionista"),
    AUXILIAR_ENFERMERIA("Auxiliar de enfermería"),
    PACIENTE("Paciente");

    private final String etiqueta;

    Rol(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}