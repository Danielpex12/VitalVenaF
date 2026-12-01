package com.vitalvena.app.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "insumos", uniqueConstraints = @UniqueConstraint(
        name = "uk_insumo_nombre", columnNames = "nombre"))
@Check(name = "ck_insumo_stock", constraints = "stock >= 0 and stock_minimo >= 0")
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private int stock;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    private boolean activo = true;

    public Insumo() {}

    public Insumo(String nombre, int stock, int stockMinimo) {
        this.nombre = nombre;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getStock() { return stock; }
    public int getStockActual() { return stock; }
    public int getStockMinimo() { return stockMinimo; }
    public boolean isActivo() { return activo; }

    public void setStock(int stock) { this.stock = stock; }
    public void setStockActual(int stockActual) { this.stock = stockActual; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
