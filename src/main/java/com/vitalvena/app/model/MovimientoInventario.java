package com.vitalvena.app.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.time.Instant;

@Entity
@Table(name = "movimiento_inventario")
@Check(name = "ck_movimiento_cantidad", constraints = "cantidad <> 0")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Insumo insumo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private int cantidad;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "cita_id")
    private Cita cita;

    private String motivo;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    public MovimientoInventario() {}

    public MovimientoInventario(Insumo insumo, TipoMovimiento tipo, int cantidad,
                                Usuario usuario, Cita cita, String motivo, Instant creadoEn) {
        this.insumo = insumo;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.usuario = usuario;
        this.cita = cita;
        this.motivo = motivo;
        this.creadoEn = creadoEn;
    }

    public Long getId() { return id; }
    public Insumo getInsumo() { return insumo; }
    public TipoMovimiento getTipo() { return tipo; }
    public int getCantidad() { return cantidad; }
    public Usuario getUsuario() { return usuario; }
    public Cita getCita() { return cita; }
    public String getMotivo() { return motivo; }
    public Instant getCreadoEn() { return creadoEn; }
}
