package com.laboratorioadn.api.repository;

import com.laboratorioadn.api.model.Documento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentoRepository extends JpaRepository<Documento, UUID> {

    long countByEstudioId(UUID estudioId);

    List<Documento> findByEstudioIdOrderByCreatedAtDesc(UUID estudioId);
}