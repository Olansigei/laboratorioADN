package com.laboratorioadn.api.repository;

import com.laboratorioadn.api.model.TipoEstudio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TipoEstudioRepository extends JpaRepository<TipoEstudio, UUID> {

    Optional<TipoEstudio> findBySlug(String slug);

    @Query("""
        SELECT t FROM TipoEstudio t
        WHERE t.activo = true
        AND LOWER(t.nombre) LIKE LOWER(CONCAT('%', :search, '%'))
        ORDER BY t.nombre
        """)
    List<TipoEstudio> buscar(@Param("search") String search);
}