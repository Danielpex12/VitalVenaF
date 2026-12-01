package com.vitalvena.app.repository;

import com.vitalvena.app.model.Rol;
import com.vitalvena.app.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPacienteId(Long pacienteId);
    Optional<Usuario> findByPacienteId(Long pacienteId);
    List<Usuario> findByRolAndActivoTrue(Rol rol);
}