package com.vitalvena.app.config;

import com.vitalvena.app.auditoria.Auditor;
import com.vitalvena.app.model.Usuario;
import com.vitalvena.app.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, Auditor auditor) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/recuperar", "/recuperar/**",
                        "/css/**", "/img/**", "/js/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/medico/**").hasRole("MEDICO")
                .requestMatchers("/recepcion/**").hasRole("RECEPCIONISTA")
                .requestMatchers("/enfermeria/**").hasRole("AUXILIAR_ENFERMERIA")
                .requestMatchers("/paciente/**").hasRole("PACIENTE")
                .anyRequest().authenticated())
            .exceptionHandling(ex -> ex
                .accessDeniedHandler((request, response, excepcion) -> {
                    // RN-18: todo acceso denegado queda auditado.
                    auditor.registrar("ACCESO_DENEGADO", request.getRequestURI(),
                            null, null, "DENEGADO");
                    response.sendError(403);
                }))
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository repo) {
        return email -> {
            Usuario u = repo.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("No existe: " + email));

            return User.withUsername(u.getEmail())
                    .password(u.getPassword())
                    .roles(u.getRol().name())
                    .disabled(!u.isActivo())
                    .build();
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}