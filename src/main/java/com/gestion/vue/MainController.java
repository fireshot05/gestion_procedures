package com.gestion.vue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;

import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private final String API_URL = "http://localhost:8080/api";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @FXML private TextField champNom;
    @FXML private TextArea champDescription;
    @FXML private TextField champLien;
    @FXML private TextField champRecherche;
    @FXML private ComboBox<String> comboCategorie;
    @FXML private TableView<ProcedureDTO> tableProcedures;
    @FXML private TableColumn<ProcedureDTO, String> colNom;
    @FXML private TableColumn<ProcedureDTO, String> colDescription;
    @FXML private TableColumn<ProcedureDTO, String> colCategorie;
    @FXML private TableColumn<ProcedureDTO, String> colDate;
    @FXML private TableColumn<ProcedureDTO, String> colDateModif;
    @FXML private TableColumn<ProcedureDTO, String> colPieceJointe;
    @FXML private Label labelStatut;
    @FXML private Label labelTotal;

    @FXML private TextField champCatNom;
    @FXML private TextField champCatDescription;
    @FXML private TableView<CategorieDTO> tableCategories;
    @FXML private TableColumn<CategorieDTO, String> colCatNom;
    @FXML private TableColumn<CategorieDTO, String> colCatDescription;
    @FXML private TableColumn<CategorieDTO, String> colCatDateModif;

    @FXML private Pagination paginationProcedures;
    @FXML private Pagination paginationCategories;

    private static final int ITEMS_PER_PAGE = 10;
    @FXML private Label labelStatutCategorie;
    @FXML private Label labelTotalCategories;
    @FXML private TextField champCatRecherche;

    private ObservableList<ProcedureDTO> listeProcedures = FXCollections.observableArrayList();
    private ObservableList<CategorieDTO> listeCategories = FXCollections.observableArrayList();
    private ObservableList<String> listeNomsCategories = FXCollections.observableArrayList();
    private FilteredList<ProcedureDTO> filteredProcedures;
    private FilteredList<CategorieDTO> filteredCategories;
    private Long selectedProcId = null;
    private Long selectedCatId = null;

    // ============================================
    // DTO AVEC GETTERS/SETTERS
    // ============================================
    public static class CategorieDTO {
        private Long id;
        private String nom;
        private String description;
        private String dateModification;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getDateModification() {
            if (dateModification != null) {
                try {
                    String cleanIso = dateModification;
                    if (cleanIso.contains(".")) {
                        cleanIso = cleanIso.split("\\.")[0];
                    }
                    LocalDateTime ldt = LocalDateTime.parse(cleanIso);
                    return ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                } catch (Exception e) {
                    return dateModification;
                }
            }
            return "";
        }
        public void setDateModification(String dateModification) { this.dateModification = dateModification; }
    }

    public static class ProcedureDTO {
        private Long id;
        private String nom;
        private String description;
        private String dateCreation;
        private String pieceJointe;
        private String categorieNom;
        private Long categorieId;
        private String dateModification;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getDateCreation() {
            if (dateCreation != null && dateCreation.contains("-")) {
                try {
                    java.time.LocalDate ld = java.time.LocalDate.parse(dateCreation);
                    return ld.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                } catch (Exception e) {
                    return dateCreation;
                }
            }
            return dateCreation;
        }

        public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }
        public String getPieceJointe() { return pieceJointe; }
        public void setPieceJointe(String pieceJointe) { this.pieceJointe = pieceJointe; }
        public String getCategorieNom() { return categorieNom; }
        public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }
        public Long getCategorieId() { return categorieId; }
        public void setCategorieId(Long categorieId) { this.categorieId = categorieId; }

        public String getDateModification() {
            if (dateModification != null) {
                try {
                    String cleanIso = dateModification;
                    if (cleanIso.contains(".")) {
                        cleanIso = cleanIso.split("\\.")[0];
                    }
                    LocalDateTime ldt = LocalDateTime.parse(cleanIso);
                    return ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                } catch (Exception e) {
                    return dateModification;
                }
            }
            return "";
        }
        public void setDateModification(String dateModification) { this.dateModification = dateModification; }

        public void setCategorie(CategorieDTO categorie) {
            if (categorie != null) {
                this.categorieNom = categorie.getNom();
                this.categorieId = categorie.getId();
            } else {
                this.categorieNom = null;
                this.categorieId = null;
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerTableaux();
        chargerCategories();
        chargerProcedures();

        // Forcer le texte en noir
        tableProcedures.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        tableCategories.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");

        champNom.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        champDescription.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        champLien.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        champRecherche.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        champCatNom.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        champCatDescription.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        comboCategorie.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");
        labelStatut.setStyle("-fx-text-fill: #000000;");
        labelStatutCategorie.setStyle("-fx-text-fill: #000000;");
        labelTotal.setStyle("-fx-text-fill: #000000;");
        labelTotalCategories.setStyle("-fx-text-fill: #000000;");
        champCatRecherche.setStyle("-fx-text-fill: #000000; -fx-background-color: white;");

        // Listener de recherche pour les procédures (filtrage par nom)
        champRecherche.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredProcedures.setPredicate(procedure -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return procedure.getNom() != null && procedure.getNom().toLowerCase().contains(lowerCaseFilter);
            });
            labelTotal.setText("Total: " + filteredProcedures.size());
        });

        // Listener de recherche pour les catégories (filtrage par nom)
        champCatRecherche.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredCategories.setPredicate(cat -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return cat.getNom() != null && cat.getNom().toLowerCase().contains(lowerCaseFilter);
            });
            labelTotalCategories.setText("Total: " + filteredCategories.size());
        });

        // Sélection dans le tableau Procédures
        tableProcedures.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> {
                    if (nouveau != null) {
                        selectedProcId = nouveau.getId();
                        champNom.setText(nouveau.getNom());
                        champDescription.setText(nouveau.getDescription());
                        champLien.setText(nouveau.getPieceJointe());
                        if (nouveau.getCategorieNom() != null) {
                            comboCategorie.setValue(nouveau.getCategorieNom());
                        }
                    }
                }
        );

        // Sélection dans le tableau Catégories
        tableCategories.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> {
                    if (nouveau != null) {
                        selectedCatId = nouveau.getId();
                        champCatNom.setText(nouveau.getNom());
                        champCatDescription.setText(nouveau.getDescription());
                    }
                }
        );
    }

    private void configurerTableaux() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorieNom"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));
        colDateModif.setCellValueFactory(new PropertyValueFactory<>("dateModification"));

        colPieceJointe.setCellValueFactory(new PropertyValueFactory<>("pieceJointe"));
        colPieceJointe.setCellFactory(column -> new TableCell<ProcedureDTO, String>() {
            private final Button btnOuvrir = new Button("👁️ Ouvrir");
            {
                btnOuvrir.setStyle("-fx-background-color: linear-gradient(to bottom, #2980b9, #1f618d); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 4;");
                btnOuvrir.setOnAction(event -> {
                    ProcedureDTO data = getTableView().getItems().get(getIndex());
                    ouvrirFichier(data.getPieceJointe());
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.trim().isEmpty()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(btnOuvrir);
                    setTooltip(new Tooltip(item));
                    setText(null);
                }
            }
        });

        filteredProcedures = new FilteredList<>(listeProcedures, p -> true);
        filteredProcedures.addListener((javafx.collections.ListChangeListener<ProcedureDTO>) change -> {
            updateProceduresPagination();
        });

        colCatNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCatDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCatDateModif.setCellValueFactory(new PropertyValueFactory<>("dateModification"));

        filteredCategories = new FilteredList<>(listeCategories, c -> true);
        filteredCategories.addListener((javafx.collections.ListChangeListener<CategorieDTO>) change -> {
            updateCategoriesPagination();
        });

        comboCategorie.setItems(listeNomsCategories);

        // Configuration de la pagination
        paginationProcedures.setPageFactory(pageIndex -> {
            updateTableProceduresPage(pageIndex);
            return tableProcedures;
        });

        paginationCategories.setPageFactory(pageIndex -> {
            updateTableCategoriesPage(pageIndex);
            return tableCategories;
        });

        updateProceduresPagination();
        updateCategoriesPagination();
    }

    private void chargerCategories() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/categories"))
                    .GET()
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        try {
                            String body = response.body();
                            System.out.println("📥 CATÉGORIES: " + body);

                            List<CategorieDTO> cats = mapper.readValue(
                                    body,
                                    mapper.getTypeFactory().constructCollectionType(List.class, CategorieDTO.class)
                            );

                            Platform.runLater(() -> {
                                listeCategories.clear();
                                listeCategories.addAll(cats);
                                listeNomsCategories.clear();
                                for (CategorieDTO c : cats) {
                                    listeNomsCategories.add(c.getNom());
                                }
                                tableCategories.refresh();
                                labelTotalCategories.setText("Total: " + filteredCategories.size());
                                labelStatutCategorie.setText("✅ " + cats.size() + " catégorie(s)");
                            });
                        } catch (Exception e) {
                            e.printStackTrace();
                            Platform.runLater(() -> labelStatutCategorie.setText("❌ Erreur: " + e.getMessage()));
                        }
                    });
        } catch (Exception e) {
            labelStatutCategorie.setText("❌ Erreur: " + e.getMessage());
        }
    }

    private void chargerProcedures() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/procedures"))
                    .GET()
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        try {
                            String body = response.body();
                            System.out.println("📥 PROCÉDURES BRUT: " + body);

                            List<ProcedureDTO> procs = mapper.readValue(
                                    body,
                                    mapper.getTypeFactory().constructCollectionType(List.class, ProcedureDTO.class)
                            );

                            Platform.runLater(() -> {
                                listeProcedures.clear();
                                listeProcedures.addAll(procs);
                                tableProcedures.refresh();

                                labelTotal.setText("Total: " + filteredProcedures.size());
                                labelStatut.setText("✅ " + procs.size() + " procédure(s)");
                            });
                        } catch (Exception e) {
                            e.printStackTrace();
                            Platform.runLater(() -> labelStatut.setText("❌ Erreur: " + e.getMessage()));
                        }
                    });
        } catch (Exception e) {
            labelStatut.setText("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML private void actionAjouter() {
        String nom = champNom.getText().trim();
        if (nom.isEmpty()) {
            labelStatut.setText("❌ Le nom est obligatoire");
            return;
        }

        String pj = champLien.getText().trim();
        if (!validerPieceJointe(pj)) {
            labelStatut.setText("❌ La pièce jointe doit être un fichier Word (.doc, .docx) ou PDF (.pdf)");
            return;
        }

        try {
            String selectedCat = comboCategorie.getValue();
            Long catId = null;
            if (selectedCat != null && !selectedCat.isEmpty()) {
                for (CategorieDTO c : listeCategories) {
                    if (c.getNom().equals(selectedCat)) {
                        catId = c.getId();
                        break;
                    }
                }
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("nom", nom);
            payload.put("description", champDescription.getText().trim());
            payload.put("pieceJointe", champLien.getText().trim());
            if (catId != null) {
                Map<String, Object> catMap = new HashMap<>();
                catMap.put("id", catId);
                payload.put("categorie", catMap);
            }

            String json = mapper.writeValueAsString(payload);

            System.out.println("📤 ENVOI: " + json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/procedures"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() == 200 || response.statusCode() == 201) {
                            Platform.runLater(() -> {
                                labelStatut.setText("✅ Procédure ajoutée !");
                                viderFormulaire();
                                chargerProcedures();
                                chargerCategories();
                            });
                        }
                    });
        } catch (Exception e) {
            labelStatut.setText("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML private void actionModifier() {
        if (selectedProcId == null) {
            labelStatut.setText("❌ Sélectionnez une procédure");
            return;
        }

        String pj = champLien.getText().trim();
        if (!validerPieceJointe(pj)) {
            labelStatut.setText("❌ La pièce jointe doit être un fichier Word (.doc, .docx) ou PDF (.pdf)");
            return;
        }

        try {
            String selectedCat = comboCategorie.getValue();
            Long catId = null;
            if (selectedCat != null && !selectedCat.isEmpty()) {
                for (CategorieDTO c : listeCategories) {
                    if (c.getNom().equals(selectedCat)) {
                        catId = c.getId();
                        break;
                    }
                }
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("nom", champNom.getText().trim());
            payload.put("description", champDescription.getText().trim());
            payload.put("pieceJointe", champLien.getText().trim());
            if (catId != null) {
                Map<String, Object> catMap = new HashMap<>();
                catMap.put("id", catId);
                payload.put("categorie", catMap);
            }

            String json = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/procedures/" + selectedProcId))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() == 200) {
                            Platform.runLater(() -> {
                                labelStatut.setText("✅ Procédure modifiée !");
                                viderFormulaire();
                                chargerProcedures();
                            });
                        }
                    });
        } catch (Exception e) {
            labelStatut.setText("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML private void actionSupprimer() {
        if (selectedProcId == null) {
            labelStatut.setText("❌ Sélectionnez une procédure");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cette procédure ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(API_URL + "/procedures/" + selectedProcId))
                            .DELETE()
                            .build();
                    client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                            .thenAccept(r -> Platform.runLater(() -> {
                                labelStatut.setText("✅ Procédure supprimée !");
                                viderFormulaire();
                                chargerProcedures();
                            }));
                } catch (Exception e) {
                    labelStatut.setText("❌ Erreur: " + e.getMessage());
                }
            }
        });
    }

    @FXML private void actionVider() {
        viderFormulaire();
        chargerProcedures();
    }

    private void viderFormulaire() {
        champNom.setText("");
        champDescription.setText("");
        champLien.setText("");
        comboCategorie.setValue(null);
        selectedProcId = null;
        tableProcedures.getSelectionModel().clearSelection();
        labelStatut.setText("");
    }

    @FXML private void actionAjouterCategorie() {
        String nom = champCatNom.getText().trim();
        if (nom.isEmpty()) {
            labelStatutCategorie.setText("❌ Le nom est obligatoire");
            return;
        }

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("nom", nom);
            payload.put("description", champCatDescription.getText().trim());
            String json = mapper.writeValueAsString(payload);

            System.out.println("📤 ENVOI CATÉGORIE: " + json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/categories"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() == 200 || response.statusCode() == 201) {
                            Platform.runLater(() -> {
                                labelStatutCategorie.setText("✅ Catégorie ajoutée !");
                                champCatNom.setText("");
                                champCatDescription.setText("");
                                selectedCatId = null;
                                tableCategories.getSelectionModel().clearSelection();
                                chargerCategories();
                                chargerProcedures();
                            });
                        }
                    });
        } catch (Exception e) {
            labelStatutCategorie.setText("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML private void actionModifierCategorie() {
        if (selectedCatId == null) {
            labelStatutCategorie.setText("❌ Sélectionnez une catégorie");
            return;
        }

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("nom", champCatNom.getText().trim());
            payload.put("description", champCatDescription.getText().trim());
            String json = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/categories/" + selectedCatId))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() == 200) {
                            Platform.runLater(() -> {
                                labelStatutCategorie.setText("✅ Catégorie modifiée !");
                                champCatNom.setText("");
                                champCatDescription.setText("");
                                selectedCatId = null;
                                tableCategories.getSelectionModel().clearSelection();
                                chargerCategories();
                            });
                        }
                    });
        } catch (Exception e) {
            labelStatutCategorie.setText("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML private void actionSupprimerCategorie() {
        if (selectedCatId == null) {
            labelStatutCategorie.setText("❌ Sélectionnez une catégorie");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cette catégorie ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(API_URL + "/categories/" + selectedCatId))
                            .DELETE()
                            .build();
                    client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                            .thenAccept(r -> Platform.runLater(() -> {
                                labelStatutCategorie.setText("✅ Catégorie supprimée !");
                                champCatNom.setText("");
                                champCatDescription.setText("");
                                selectedCatId = null;
                                tableCategories.getSelectionModel().clearSelection();
                                chargerCategories();
                                chargerProcedures();
                            }));
                } catch (Exception e) {
                    labelStatutCategorie.setText("❌ Erreur: " + e.getMessage());
                }
            }
        });
    }

    @FXML private void actionViderCategorie() {
        champCatNom.setText("");
        champCatDescription.setText("");
        selectedCatId = null;
        tableCategories.getSelectionModel().clearSelection();
        labelStatutCategorie.setText("");
    }

    private boolean validerPieceJointe(String path) {
        if (path == null || path.trim().isEmpty()) {
            return true;
        }
        String lower = path.trim().toLowerCase();
        return lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx");
    }

    @FXML private void actionChoisirFichier() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une pièce jointe");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Documents Word et PDF (*.pdf, *.doc, *.docx)", "*.pdf", "*.doc", "*.docx"),
            new FileChooser.ExtensionFilter("Documents Word (*.doc, *.docx)", "*.doc", "*.docx"),
            new FileChooser.ExtensionFilter("Documents PDF (*.pdf)", "*.pdf")
        );
        
        javafx.stage.Stage stage = (javafx.stage.Stage) champLien.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            champLien.setText(file.getAbsolutePath());
        }
    }

    private void ouvrirFichier(String path) {
        if (path == null || path.trim().isEmpty()) {
            labelStatut.setText("⚠️ Pas de fichier associé");
            return;
        }
        File file = new File(path);
        if (!file.exists()) {
            labelStatut.setText("❌ Le fichier n'existe pas : " + path);
            return;
        }
        try {
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                java.awt.Desktop.getDesktop().open(file);
                labelStatut.setText("✅ Fichier ouvert : " + file.getName());
            } else {
                new ProcessBuilder("cmd", "/c", "start", "", path).start();
                labelStatut.setText("✅ Fichier ouvert (fallback) : " + file.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
            labelStatut.setText("❌ Erreur d'ouverture : " + e.getMessage());
        }
    }

    @FXML private void actionOuvrirFichierForm() {
        String path = champLien.getText().trim();
        ouvrirFichier(path);
    }

    private void updateProceduresPagination() {
        int count = (int) Math.ceil((double) filteredProcedures.size() / ITEMS_PER_PAGE);
        paginationProcedures.setPageCount(Math.max(1, count));
        int currentPage = paginationProcedures.getCurrentPageIndex();
        if (currentPage >= count) {
            paginationProcedures.setCurrentPageIndex(0);
        } else {
            updateTableProceduresPage(currentPage);
        }
    }

    private void updateTableProceduresPage(int pageIndex) {
        int fromIndex = pageIndex * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredProcedures.size());
        if (fromIndex > filteredProcedures.size()) {
            fromIndex = 0;
            toIndex = 0;
        }
        List<ProcedureDTO> sublist = filteredProcedures.subList(fromIndex, toIndex);
        tableProcedures.setItems(FXCollections.observableArrayList(sublist));
    }

    private void updateCategoriesPagination() {
        int count = (int) Math.ceil((double) filteredCategories.size() / ITEMS_PER_PAGE);
        paginationCategories.setPageCount(Math.max(1, count));
        int currentPage = paginationCategories.getCurrentPageIndex();
        if (currentPage >= count) {
            paginationCategories.setCurrentPageIndex(0);
        } else {
            updateTableCategoriesPage(currentPage);
        }
    }

    private void updateTableCategoriesPage(int pageIndex) {
        int fromIndex = pageIndex * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredCategories.size());
        if (fromIndex > filteredCategories.size()) {
            fromIndex = 0;
            toIndex = 0;
        }
        List<CategorieDTO> sublist = filteredCategories.subList(fromIndex, toIndex);
        tableCategories.setItems(FXCollections.observableArrayList(sublist));
    }
}