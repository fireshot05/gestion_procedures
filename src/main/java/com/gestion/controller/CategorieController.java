package com.gestion.controller;

import com.gestion.model.Categorie;
import com.gestion.repository.CategorieRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategorieController {

    @Autowired
    private CategorieRepo repo;

    @GetMapping
    public List<Categorie> getAll() {
        System.out.println("📤 GET /categories");
        return repo.findAll();
    }

    @PostMapping
    public Categorie create(@RequestBody Categorie categorie) {
        System.out.println("📥 POST /categories: " + categorie.getNom());

        // ✅ Vérifier si la catégorie existe déjà
        Categorie existing = repo.findByNom(categorie.getNom());
        if (existing != null) {
            System.out.println("⚠️ Catégorie existe déjà: " + existing.getId());
            return existing;
        }

        return repo.save(categorie);
    }

    @PutMapping("/{id}")
    public Categorie update(@PathVariable Long id, @RequestBody Categorie categorie) {
        System.out.println("📥 PUT /categories/" + id);
        categorie.setId(id);
        return repo.save(categorie);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        System.out.println("📥 DELETE /categories/" + id);
        repo.deleteById(id);
    }
}