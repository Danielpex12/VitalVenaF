package com.vitalvena.app.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.LocalTime;

@ConfigurationProperties(prefix = "vitalvena")
public class Parametros {

    private int bloqueMinutos = 30;
    private LocalTime horarioInicio = LocalTime.of(7, 0);
    private LocalTime horarioFin = LocalTime.of(17, 0);
    private int anticipacionMaximaDias = 90;
    private int inactividadMinutos = 15;
    private int antelacionMinimaHoras = 2;
    private BigDecimal pesoMin = new BigDecimal("1");
    private BigDecimal pesoMax = new BigDecimal("300");
    private int sistolicaMin = 50;
    private int sistolicaMax = 260;
    private int diastolicaMin = 30;
    private int diastolicaMax = 150;
    private int passwordMinLongitud = 8;
    private String adjuntosDirectorio = "uploads";

    public int getBloqueMinutos() { return bloqueMinutos; }
    public void setBloqueMinutos(int bloqueMinutos) { this.bloqueMinutos = bloqueMinutos; }
    public LocalTime getHorarioInicio() { return horarioInicio; }
    public void setHorarioInicio(LocalTime horarioInicio) { this.horarioInicio = horarioInicio; }
    public LocalTime getHorarioFin() { return horarioFin; }
    public void setHorarioFin(LocalTime horarioFin) { this.horarioFin = horarioFin; }
    public int getAnticipacionMaximaDias() { return anticipacionMaximaDias; }
    public void setAnticipacionMaximaDias(int anticipacionMaximaDias) { this.anticipacionMaximaDias = anticipacionMaximaDias; }
    public int getInactividadMinutos() { return inactividadMinutos; }
    public void setInactividadMinutos(int inactividadMinutos) { this.inactividadMinutos = inactividadMinutos; }
    public int getAntelacionMinimaHoras() { return antelacionMinimaHoras; }
    public void setAntelacionMinimaHoras(int antelacionMinimaHoras) { this.antelacionMinimaHoras = antelacionMinimaHoras; }
    public BigDecimal getPesoMin() { return pesoMin; }
    public void setPesoMin(BigDecimal pesoMin) { this.pesoMin = pesoMin; }
    public BigDecimal getPesoMax() { return pesoMax; }
    public void setPesoMax(BigDecimal pesoMax) { this.pesoMax = pesoMax; }
    public int getSistolicaMin() { return sistolicaMin; }
    public void setSistolicaMin(int sistolicaMin) { this.sistolicaMin = sistolicaMin; }
    public int getSistolicaMax() { return sistolicaMax; }
    public void setSistolicaMax(int sistolicaMax) { this.sistolicaMax = sistolicaMax; }
    public int getDiastolicaMin() { return diastolicaMin; }
    public void setDiastolicaMin(int diastolicaMin) { this.diastolicaMin = diastolicaMin; }
    public int getDiastolicaMax() { return diastolicaMax; }
    public void setDiastolicaMax(int diastolicaMax) { this.diastolicaMax = diastolicaMax; }
    public int getPasswordMinLongitud() { return passwordMinLongitud; }
    public void setPasswordMinLongitud(int passwordMinLongitud) { this.passwordMinLongitud = passwordMinLongitud; }
    public String getAdjuntosDirectorio() { return adjuntosDirectorio; }
    public void setAdjuntosDirectorio(String adjuntosDirectorio) { this.adjuntosDirectorio = adjuntosDirectorio; }
}
