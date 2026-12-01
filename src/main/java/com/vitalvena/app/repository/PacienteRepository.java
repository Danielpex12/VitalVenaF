package com.vitalvena.app.repository;

import com.vitalvena.app.model.EstadoCita;
import com.vitalvena.app.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    boolean existsByDocumento(String documento);
    boolean existsByTipoDocumentoAndDocumento(String tipoDocumento, String documento);
    Optional<Paciente> findByTipoDocumentoAndDocumento(String tipoDocumento, String documento);

    @Query("select p from Paciente p "
            + "where exists (select 1 from Cita c where c.paciente = p and c.estado = :estado) "
            + "and not exists (select 1 from Usuario u where u.paciente = p) "
            + "order by p.nombre")
    List<Paciente> findAtendidosSinUsuario(@Param("estado") EstadoCita estado);
}