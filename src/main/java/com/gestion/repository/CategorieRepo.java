package com.gestion.repository;

import com.gestion.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepo extends JpaRepository<Categorie, Long> {
    Categorie findByNom(String nom);
}