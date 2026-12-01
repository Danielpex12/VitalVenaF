package com.vitalvena.app.repository;

import com.vitalvena.app.model.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findByInsumoIdOrderByCreadoEnDesc(Long insumoId);
}
