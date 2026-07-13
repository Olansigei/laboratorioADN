package com.laboratorioadn.api.repository;

import com.laboratorioadn.api.model.Estudio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EstudioRepository extends JpaRepository<Estudio, UUID> {

    long countByPacienteId(UUID pacienteId);

    List<Estudio> findByPacienteIdOrderByFechaEstudioDesc(UUID pacienteId);
}