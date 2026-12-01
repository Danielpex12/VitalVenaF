package com.vitalvena.app.controller;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.comun.Correo;
import com.vitalvena.app.comun.TokenRecuperacion;
import com.vitalvena.app.config.Parametros;
import com.vitalvena.app.model.PasswordResetToken;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.PasswordResetTokenRepository;
import com.vitalvena.app.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

@Controller
public class PasswordRecoveryController {

    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryController.class);

    private final UsuarioRepository usuarios;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final Auditor auditor;
    private final Correo correo;
    private final Parametros params;
    private final String appUrl;
    private final long minutosVigencia;

    public PasswordRecoveryController(UsuarioRepository usuarios,
                                      PasswordResetTokenRepository tokens,
                                      PasswordEncoder encoder,
                                      Auditor auditor,
                                      Correo correo,
                                      Parametros params,
                                      @Value("${vitalvena.app-url:http://localhost:8081}") String appUrl,
                                      @Value("${vitalvena.reset-token-minutos:30}") long minutosVigencia) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.encoder = encoder;
        this.auditor = auditor;
        this.correo = correo;
        this.params = params;
        this.appUrl = appUrl;
        this.minutosVigencia = minutosVigencia;
    }

    @GetMapping("/recuperar")
    public String formulario() {
        return "recuperar-password";
    }

    @PostMapping("/recuperar")
    public String solicitar(@RequestParam(required = false) String email) {
        String correoNormalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!correoNormalizado.isBlank()) {
            usuarios.findByEmail(correoNormalizado)
                    .filter(Usuario::isActivo)
                    .ifPresent(this::enviarEnlace);
        }
        return "redirect:/recuperar?enviado";
    }

    @GetMapping("/recuperar/{token}")
    public String formularioToken(@PathVariable String token, Model model) {
        if (tokenValido(token) == null) {
            return "redirect:/recuperar?invalido";
        }
        model.addAttribute("token", token);
        return "restablecer-password";
    }

    @PostMapping("/recuperar/{token}")
    public String restablecer(@PathVariable String token,
                              @RequestParam(required = false) String password,
                              @RequestParam(required = false) String confirmacion,
                              Model model,
                              RedirectAttributes flash) {
        PasswordResetToken registro = tokenValido(token);
        if (registro == null) {
            return "redirect:/recuperar?invalido";
        }

        String error = null;
        if (password == null || password.isBlank()) {
            error = "La nueva contraseña es obligatoria.";
        } else if (!password.equals(confirmacion)) {
            error = "Las contraseñas no coinciden.";
        } else if (!cumplePoliticaPassword(password)) {
            error = "La contraseña debe tener al menos " + params.getPasswordMinLongitud()
                    + " caracteres e incluir al menos una letra y un número.";
        }

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("token", token);
            return "restablecer-password";
        }

        Usuario usuario = registro.getUsuario();
        usuario.setPassword(encoder.encode(password));
        usuarios.save(usuario);

        Instant ahora = Instant.now();
        tokens.findByUsuarioAndUsadoEnIsNull(usuario).forEach(t -> {
            t.setUsadoEn(ahora);
            tokens.save(t);
        });
        auditor.registrar("CAMBIO_PASSWORD_RECUPERACION", "Usuario", usuario.getId(),
                null, "PERMITIDO");
        flash.addFlashAttribute("mensaje", "Contraseña actualizada. Ya puedes iniciar sesión.");
        return "redirect:/login?recuperado";
    }

    private void enviarEnlace(Usuario usuario) {
        Instant ahora = Instant.now();
        tokens.findByUsuarioAndUsadoEnIsNull(usuario).forEach(t -> {
            t.setUsadoEn(ahora);
            tokens.save(t);
        });

        String tokenPlano = TokenRecuperacion.generar();
        tokens.save(new PasswordResetToken(usuario, TokenRecuperacion.hash(tokenPlano),
                ahora, ahora.plus(Duration.ofMinutes(minutosVigencia))));

        String enlace = baseUrl() + "/recuperar/" + tokenPlano;
        try {
            correo.enviarRecuperacion(usuario.getEmail(), enlace, minutosVigencia);
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo de recuperación para el usuario {}", usuario.getId());
        }
        auditor.registrar("SOLICITUD_RECUPERACION", "Usuario", usuario.getId(),
                null, "PERMITIDO");
    }

    private PasswordResetToken tokenValido(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Instant ahora = Instant.now();
        return tokens.findByTokenHashAndUsadoEnIsNull(TokenRecuperacion.hash(token))
                .filter(t -> t.estaVigente(ahora))
                .orElse(null);
    }

    private boolean cumplePoliticaPassword(String password) {
        return password != null
                && password.length() >= params.getPasswordMinLongitud()
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*[0-9].*");
    }

    private String baseUrl() {
        return appUrl.endsWith("/") ? appUrl.substring(0, appUrl.length() - 1) : appUrl;
    }
}
