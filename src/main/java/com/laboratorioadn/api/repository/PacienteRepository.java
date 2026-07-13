package com.laboratorioadn.api.repository;

import com.laboratorioadn.api.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PacienteRepository extends JpaRepository<Paciente, UUID>, JpaSpecificationExecutor<Paciente> {

    Optional<Paciente> findByCodigo(String codigo);

    @Query("SELECT COUNT(p) FROM Paciente p WHERE p.activo = true")
    long contarActivos();

    // Obtiene el ultimo codigo (P-0008) para generar el siguiente correlativo
    @Query(value = "SELECT codigo FROM pacientes ORDER BY codigo DESC LIMIT 1", nativeQuery = true)
    Optional<String> obtenerUltimoCodigo();
}