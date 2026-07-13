package com.laboratorioadn.api.repository;

import com.laboratorioadn.api.model.ActividadLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ActividadLogRepository extends JpaRepository<ActividadLog, UUID> {

    List<ActividadLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}