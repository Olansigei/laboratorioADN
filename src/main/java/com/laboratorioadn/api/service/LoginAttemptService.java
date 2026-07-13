package com.laboratorioadn.api.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Proteccion basica contra fuerza bruta en el login.
// Se guarda en memoria (no en la BD) porque es informacion temporal;
// se reinicia si la app se reinicia, lo cual es aceptable para una
// app de escritorio de un solo usuario/instancia.
@Component
public class LoginAttemptService {

    private static final int MAX_INTENTOS = 5;
    private static final Duration DURACION_BLOQUEO = Duration.ofMinutes(15);

    private final Map<String, Intento> intentosPorEmail = new ConcurrentHashMap<>();

    public void verificarNoBloqueado(String email) {
        Intento intento = intentosPorEmail.get(email);
        if (intento == null) return;

        boolean dentroDeVentanaDeBloqueo =
                Duration.between(intento.ultimoIntento(), OffsetDateTime.now()).compareTo(DURACION_BLOQUEO) < 0;

        if (intento.conteo() >= MAX_INTENTOS && dentroDeVentanaDeBloqueo) {
            long minutosRestantes = DURACION_BLOQUEO.minus(
                    Duration.between(intento.ultimoIntento(), OffsetDateTime.now())).toMinutes() + 1;
            throw new BadCredentialsException(
                    "Demasiados intentos fallidos. Intenta de nuevo en " + minutosRestantes + " minuto(s).");
        }

        if (intento.conteo() >= MAX_INTENTOS) {
            // Ya paso el tiempo de bloqueo, se reinicia el contador
            intentosPorEmail.remove(email);
        }
    }

    public void registrarFallo(String email) {
        intentosPorEmail.compute(email, (k, actual) -> {
            int nuevoConteo = (actual == null) ? 1 : actual.conteo() + 1;
            return new Intento(nuevoConteo, OffsetDateTime.now());
        });
    }

    public void registrarExito(String email) {
        intentosPorEmail.remove(email);
    }

    private record Intento(int conteo, OffsetDateTime ultimoIntento) {}
}