package com.gestion.repository;

import com.gestion.model.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcedureRepo extends JpaRepository<Procedure, Long> {
}