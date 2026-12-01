package com.vitalvena.app.model;

public enum CeapE {
    EC("Ec"), EP("Ep"), ES("Es"), EN("En");

    private final String etiqueta;

    CeapE(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}
