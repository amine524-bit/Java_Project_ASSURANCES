package ui;

import exception.ContratException;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.*;
import service.VehiculeService;  // ← AJOUTER


import service.*;

import java.sql.SQLException;
import java.util.ArrayList;

public class MainUI extends Application {

    // Services
    private ClientService   clientService   = new ClientService();
    private ContratService  contratService  = new ContratService();
    private VehiculeService vehiculeService = new VehiculeService();

    // Données affichées
    private ObservableList<String> clientsData   = FXCollections.observableArrayList();
    private ObservableList<String> contratsData  = FXCollections.observableArrayList();

    // Champs formulaire client
    private TextField nomField       = new TextField();
    private TextField emailField     = new TextField();
    private TextField telField       = new TextField();
    private TextField adresseField   = new TextField();

    // Champs formulaire véhicule
    private TextField immatField     = new TextField();
    private TextField marqueField    = new TextField();
    private TextField modeleField    = new TextField();
    private TextField valNeufField   = new TextField();
    private TextField valVenaleField = new TextField();
    private CheckBox  leasingCheck   = new CheckBox("Leasing");
    private CheckBox  neufCheck      = new CheckBox("Neuf");

    // Champs formulaire contrat
    private ComboBox<String> typeContratBox = new ComboBox<>();
    private ComboBox<String> clientBox      = new ComboBox<>();
    private ComboBox<String> vehiculeBox    = new ComboBox<>();

    // Listes
    private ListView<String> clientsListView  = new ListView<>(clientsData);
    private ListView<String> contratsListView = new ListView<>(contratsData);

    // Label status
    private Label statusLabel = new Label("");

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestion Assurance");

        // Layout principal
        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                creerOngletClients(),
                creerOngletVehicules(),
                creerOngletContrats()
        );

        // Status bar en bas
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        statusLabel.setPadding(new Insets(5, 10, 5, 10));

        VBox root = new VBox(tabPane, statusLabel);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Scene scene = new Scene(root, 850, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Charger les données au démarrage
        rafraichirClients();
        rafraichirContrats();
    }

    // ─── ONGLET CLIENTS ───────────────────────────────────────
    private Tab creerOngletClients() {
        Tab tab = new Tab("👤 Clients");
        tab.setClosable(false);

        // Formulaire
        nomField.setPromptText("Nom complet");
        emailField.setPromptText("Email");
        telField.setPromptText("Téléphone");
        adresseField.setPromptText("Adresse");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.setPadding(new Insets(15));
        form.addRow(0, new Label("Nom :"),     nomField);
        form.addRow(1, new Label("Email :"),   emailField);
        form.addRow(2, new Label("Tél :"),     telField);
        form.addRow(3, new Label("Adresse :"), adresseField);

        Button ajouterBtn   = new Button("➕ Ajouter Client");
        Button supprimerBtn = new Button("🗑 Supprimer");

        ajouterBtn.setOnAction(e -> ajouterClient());
        supprimerBtn.setOnAction(e -> supprimerClient());

        HBox boutons = new HBox(10, ajouterBtn, supprimerBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        // Liste
        clientsListView.setPrefHeight(300);
        Label listLabel = new Label("Liste des clients :");
        listLabel.setPadding(new Insets(5, 15, 0, 15));
        listLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        VBox content = new VBox(10, form, boutons, listLabel, clientsListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ─── ONGLET VÉHICULES ─────────────────────────────────────
    private Tab creerOngletVehicules() {
        Tab tab = new Tab("🚗 Véhicules");
        tab.setClosable(false);

        immatField.setPromptText("Immatriculation ex: 100TU1234");
        marqueField.setPromptText("Marque");
        modeleField.setPromptText("Modèle");
        valNeufField.setPromptText("Valeur à neuf (DT)");
        valVenaleField.setPromptText("Valeur vénale (DT)");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.setPadding(new Insets(15));
        form.addRow(0, new Label("Immat :"),      immatField);
        form.addRow(1, new Label("Marque :"),     marqueField);
        form.addRow(2, new Label("Modèle :"),     modeleField);
        form.addRow(3, new Label("Val. neuf :"),  valNeufField);
        form.addRow(4, new Label("Val. vénale :"),valVenaleField);
        form.addRow(5, leasingCheck, neufCheck);

        Button ajouterBtn = new Button("➕ Ajouter Véhicule");
        ajouterBtn.setOnAction(e -> ajouterVehicule());

        HBox boutons = new HBox(10, ajouterBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        VBox content = new VBox(10, form, boutons);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ─── ONGLET CONTRATS ──────────────────────────────────────
    private Tab creerOngletContrats() {
        Tab tab = new Tab("📄 Contrats");
        tab.setClosable(false);

        typeContratBox.getItems().addAll(
                "TOUS_RISQUES", "DOMMAGES_COLLISION",
                "AU_TIERS", "AU_TIERS_INCENDIE_VOL"
        );
        typeContratBox.setPromptText("Type de contrat");
        clientBox.setPromptText("Choisir client");
        vehiculeBox.setPromptText("Choisir véhicule");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.setPadding(new Insets(15));
        form.addRow(0, new Label("Type :"),     typeContratBox);
        form.addRow(1, new Label("Client :"),   clientBox);
        form.addRow(2, new Label("Véhicule :"), vehiculeBox);

        Button creerBtn      = new Button("📄 Créer Contrat");
        Button rafraichirBtn = new Button("🔄 Rafraîchir");

        creerBtn.setOnAction(e -> creerContrat());
        rafraichirBtn.setOnAction(e -> {
            rafraichirClients();
            rafraichirContrats();
        });

        HBox boutons = new HBox(10, creerBtn, rafraichirBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        Label listLabel = new Label("Liste des contrats :");
        listLabel.setPadding(new Insets(5, 15, 0, 15));
        listLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        contratsListView.setPrefHeight(300);

        VBox content = new VBox(10, form, boutons, listLabel, contratsListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ─── ACTIONS ──────────────────────────────────────────────

    private void ajouterClient() {
        try {
            String nom     = nomField.getText().trim();
            String email   = emailField.getText().trim();
            String tel     = telField.getText().trim();
            String adresse = adresseField.getText().trim();

            if (nom.isEmpty() || email.isEmpty()) {
                afficherErreur("Nom et Email sont obligatoires !");
                return;
            }

            clientService.ajouterClient(nom, email, tel, adresse);
            afficherSucces("Client '" + nom + "' ajouté !");

            // Vider les champs
            nomField.clear(); emailField.clear();
            telField.clear(); adresseField.clear();

            rafraichirClients();

        } catch (SQLException ex) {
            afficherErreur("Erreur base de données : " + ex.getMessage());
        }
    }

    private void supprimerClient() {
        String selection = clientsListView.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Sélectionne un client d'abord !");
            return;
        }
        // Extraire l'id depuis le texte affiché "ID:1 | Nom..."
        try {
            int id = Integer.parseInt(selection.split("\\|")[0]
                    .replace("ID:", "").trim());
            clientService.supprimerClient(id);
            afficherSucces("Client supprimé !");
            rafraichirClients();
        } catch (SQLException ex) {
            afficherErreur("Erreur : " + ex.getMessage());
        }
    }

    private void ajouterVehicule() {
        try {
            String immat    = immatField.getText().trim();
            String marque   = marqueField.getText().trim();
            String modele   = modeleField.getText().trim();
            double valNeuf  = Double.parseDouble(valNeufField.getText().trim());
            double valVen   = Double.parseDouble(valVenaleField.getText().trim());
            boolean leasing = leasingCheck.isSelected();
            boolean neuf    = neufCheck.isSelected();

            if (immat.isEmpty() || marque.isEmpty()) {
                afficherErreur("Immatriculation et Marque sont obligatoires !");
                return;
            }

            vehiculeService.ajouterVehicule(
                    immat, marque, modele, leasing, neuf, valNeuf, valVen);
            afficherSucces("Véhicule '" + immat + "' ajouté !");

            immatField.clear(); marqueField.clear(); modeleField.clear();
            valNeufField.clear(); valVenaleField.clear();
            leasingCheck.setSelected(false); neufCheck.setSelected(false);

            rafraichirVehicules();

        } catch (NumberFormatException ex) {
            afficherErreur("Les valeurs doivent être des nombres !");
        } catch (SQLException ex) {
            afficherErreur("Erreur base de données : " + ex.getMessage());
        }
    }

    private void creerContrat() {
        try {
            String typeStr   = typeContratBox.getValue();
            String clientStr = clientBox.getValue();
            String immat     = vehiculeBox.getValue();

            if (typeStr == null || clientStr == null || immat == null) {
                afficherErreur("Tous les champs sont obligatoires !");
                return;
            }

            TypeContrat type     = TypeContrat.valueOf(typeStr);
            int clientId         = Integer.parseInt(clientStr.split("\\|")[0]
                    .replace("ID:", "").trim());
            Client client        = clientService.chercherParId(clientId);
            Vehicule vehicule    = vehiculeService.chercherParImmat(immat);
            String numero        = "C" + System.currentTimeMillis();

            contratService.creerContrat(numero, type, client,
                    vehicule, new ArrayList<>());
            afficherSucces("Contrat " + numero + " créé ! Prime : "
                    + vehicule.getValeurAssurable() + " DT");
            rafraichirContrats();

        } catch (ContratException ex) {
            afficherErreur("Règle métier : " + ex.getMessage());
        } catch (SQLException ex) {
            afficherErreur("Erreur base de données : " + ex.getMessage());
        }
    }

    // ─── RAFRAÎCHISSEMENT DES LISTES ──────────────────────────

    private void rafraichirClients() {
        try {
            clientsData.clear();
            clientBox.getItems().clear();
            for (Client c : clientService.getTousLesClients()) {
                String ligne = "ID:" + c.getId() + " | "
                        + c.getNom() + " | " + c.getEmail();
                clientsData.add(ligne);
                clientBox.getItems().add(ligne);
            }
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement clients : " + ex.getMessage());
        }
    }

    private void rafraichirVehicules() {
        try {
            vehiculeBox.getItems().clear();
            for (Vehicule v : vehiculeService.getTousLesVehicules()) {
                vehiculeBox.getItems().add(v.getImmatriculation()
                        + " | " + v.getMarque() + " " + v.getModele());
            }
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement véhicules : " + ex.getMessage());
        }
    }

    private void rafraichirContrats() {
        try {
            contratsData.clear();
            for (Contrat c : contratService.getTousLesContrats()) {
                contratsData.add("N°" + c.getNumero()
                        + " | " + c.getTypeContrat()
                        + " | " + c.getStatut()
                        + " | Prime: " + c.getPrime() + " DT"
                        + " | Client: " + c.getClient().getNom());
            }
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement contrats : " + ex.getMessage());
        }
    }

    // ─── UTILITAIRES ──────────────────────────────────────────

    private void afficherSucces(String msg) {
        statusLabel.setTextFill(Color.GREEN);
        statusLabel.setText("✅ " + msg);
    }

    private void afficherErreur(String msg) {
        statusLabel.setTextFill(Color.RED);
        statusLabel.setText("❌ " + msg);
    }
}