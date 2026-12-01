package com.vitalvena.app.comun;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class Fechas {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Fechas() {
    }

    public static String bogota(Instant instante) {
        return instante == null ? "" : FMT.withZone(BOGOTA).format(instante);
    }
}
