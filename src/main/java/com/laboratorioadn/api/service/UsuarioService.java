package com.laboratorioadn.api.service;

import com.laboratorioadn.api.dto.UsuarioResponse;
import com.laboratorioadn.api.model.Usuario;
import com.laboratorioadn.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // El JwtAuthFilter guarda el email como "principal" del usuario autenticado.
    private String obtenerEmailActual() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil() {
        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(obtenerEmailActual())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));
        return new UsuarioResponse(usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }

    @Transactional
    public void cambiarPassword(String passwordActual, String passwordNueva) {
        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(obtenerEmailActual())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        if (!passwordEncoder.matches(passwordActual, usuario.getPasswordHash())) {
            throw new BadCredentialsException("La contrasena actual es incorrecta");
        }

        usuario.setPasswordHash(passwordEncoder.encode(passwordNueva));
        usuario.setUpdatedAt(OffsetDateTime.now());
        usuarioRepository.save(usuario);
    }
}