package com.gestion.controller;

import com.gestion.model.Categorie;
import com.gestion.model.Procedure;
import com.gestion.repository.CategorieRepo;
import com.gestion.repository.ProcedureRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/procedures")
@CrossOrigin(origins = "*")
public class ProcedureController {

    @Autowired
    private ProcedureRepo procedureRepo;

    @Autowired
    private CategorieRepo categorieRepo;

    @GetMapping
    public List<Procedure> getAll() {
        System.out.println("📤 GET /procedures");
        List<Procedure> procedures = procedureRepo.findAll();

        // FORCER LE CHARGEMENT DES CATÉGORIES
        for (Procedure p : procedures) {
            if (p.getCategorie() != null) {
                p.getCategorie().getNom();
            }
        }

        return procedures;
    }

    @PostMapping
    public Procedure create(@RequestBody Procedure procedure) {
        System.out.println("📥 POST /procedures: " + procedure.getNom());
        validatePieceJointe(procedure);

        // ✅ GÉRER LA CATÉGORIE
        if (procedure.getCategorie() != null && procedure.getCategorie().getId() != null) {
            // Chercher la catégorie par ID
            Categorie cat = categorieRepo.findById(procedure.getCategorie().getId()).orElse(null);
            if (cat != null) {
                procedure.setCategorie(cat);
                System.out.println("✅ Catégorie trouvée: " + cat.getNom());
            }
        }
        // Si la catégorie est envoyée avec un nom mais pas d'ID
        else if (procedure.getCategorie() != null && procedure.getCategorie().getNom() != null) {
            Categorie cat = categorieRepo.findByNom(procedure.getCategorie().getNom());
            if (cat == null) {
                // Créer la catégorie si elle n'existe pas
                cat = new Categorie();
                cat.setNom(procedure.getCategorie().getNom());
                cat = categorieRepo.save(cat);
                System.out.println("✅ Nouvelle catégorie créée: " + cat.getNom());
            }
            procedure.setCategorie(cat);
        }

        Procedure saved = procedureRepo.save(procedure);
        System.out.println("✅ Procédure créée avec ID: " + saved.getId());
        return saved;
    }

    @PutMapping("/{id}")
    public Procedure update(@PathVariable Long id, @RequestBody Procedure procedure) {
        System.out.println("📥 PUT /procedures/" + id);
        validatePieceJointe(procedure);

        Procedure existing = procedureRepo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }

        existing.setNom(procedure.getNom());
        existing.setDescription(procedure.getDescription());
        existing.setPieceJointe(procedure.getPieceJointe());

        // Gérer la catégorie
        if (procedure.getCategorie() != null && procedure.getCategorie().getId() != null) {
            Categorie cat = categorieRepo.findById(procedure.getCategorie().getId()).orElse(null);
            if (cat != null) {
                existing.setCategorie(cat);
            }
        }

        Procedure updated = procedureRepo.save(existing);
        System.out.println("✅ Procédure modifiée: " + updated.getId());
        return updated;
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        System.out.println("📥 DELETE /procedures/" + id);
        procedureRepo.deleteById(id);
        System.out.println("✅ Procédure supprimée");
    }

    private void validatePieceJointe(Procedure procedure) {
        String pj = procedure.getPieceJointe();
        if (pj != null && !pj.trim().isEmpty()) {
            String lower = pj.trim().toLowerCase();
            if (!(lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx"))) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "La pièce jointe doit être au format PDF, DOC ou DOCX."
                );
            }
        }
    }
}