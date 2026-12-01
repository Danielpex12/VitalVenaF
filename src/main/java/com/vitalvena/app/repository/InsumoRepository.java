package com.vitalvena.app.repository;

import com.vitalvena.app.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    boolean existsByNombre(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);

    @Query("select i from Insumo i where i.activo = true and i.stock <= i.stockMinimo order by i.nombre")
    List<Insumo> findEnAlerta();

    List<Insumo> findAllByOrderByNombreAsc();
}
