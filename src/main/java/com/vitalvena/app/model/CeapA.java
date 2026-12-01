package com.vitalvena.app.model;

public enum CeapA {
    AS("As"), AD("Ad"), AP("Ap"), AN("An");

    private final String etiqueta;

    CeapA(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}
