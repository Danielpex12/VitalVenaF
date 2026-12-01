package com.vitalvena.app.model;

public enum CeapP {
    PR("Pr"), PO("Po"), PRO("Pr,o"), PN("Pn");

    private final String etiqueta;

    CeapP(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}
