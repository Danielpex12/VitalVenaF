package com.vitalvena.app.repository;

import com.vitalvena.app.model.PasswordResetToken;
import com.vitalvena.app.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenHashAndUsadoEnIsNull(String tokenHash);
    List<PasswordResetToken> findByUsuarioAndUsadoEnIsNull(Usuario usuario);
}
