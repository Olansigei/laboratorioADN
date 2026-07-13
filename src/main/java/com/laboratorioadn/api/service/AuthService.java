package com.laboratorioadn.api.service;

import com.laboratorioadn.api.config.JwtUtil;
import com.laboratorioadn.api.dto.LoginRequest;
import com.laboratorioadn.api.dto.LoginResponse;
import com.laboratorioadn.api.model.Usuario;
import com.laboratorioadn.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService loginAttemptService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        loginAttemptService.verificarNoBloqueado(request.getEmail());

        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(request.getEmail())
                .orElseThrow(() -> {
                    loginAttemptService.registrarFallo(request.getEmail());
                    return new BadCredentialsException("Email o contrasena incorrectos");
                });

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            loginAttemptService.registrarFallo(request.getEmail());
            throw new BadCredentialsException("Email o contrasena incorrectos");
        }

        loginAttemptService.registrarExito(request.getEmail());

        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getId().toString());

        return new LoginResponse(token, usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }
}