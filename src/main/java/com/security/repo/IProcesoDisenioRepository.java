package com.security.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.security.db.ProcesoDisenio;


import jakarta.transaction.Transactional;

public interface IProcesoDisenioRepository extends JpaRepository<ProcesoDisenio, Integer> {

    @Transactional
    @Query("SELECT COUNT(pt) > 0 FROM ProcesoDisenio pt JOIN Persona p ON p.id = :personaId WHERE pt.id = :procesoId")
    Boolean existsByIdAndPersonaId(@Param("procesoId") Integer procesoId, @Param("personaId") Integer personaId);

}