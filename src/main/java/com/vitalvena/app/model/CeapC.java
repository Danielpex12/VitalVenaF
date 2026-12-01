package com.vitalvena.app.model;

public enum CeapC {
    C0("C0"), C1("C1"), C2("C2"), C3("C3"), C4("C4"), C5("C5"), C6("C6");

    private final String etiqueta;

    CeapC(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}
