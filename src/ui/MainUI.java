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
import service.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainUI extends Application {

    // ─── SERVICES ─────────────────────────────────────────────────────────────
    private final ClientService   clientService   = new ClientService();
    private final ContratService  contratService  = new ContratService();
    private final VehiculeService vehiculeService = new VehiculeService();
    private final PaiementService paiementService = new PaiementService();
    private final SinistreService sinistreService = new SinistreService();

    // ─── DONNÉES OBSERVABLES ─────────────────────────────────────────────────
    private final ObservableList<String> clientsData   = FXCollections.observableArrayList();
    private final ObservableList<String> vehiculesData = FXCollections.observableArrayList();
    private final ObservableList<String> contratsData  = FXCollections.observableArrayList();
    private final ObservableList<String> paiementsData = FXCollections.observableArrayList();
    private final ObservableList<String> sinistresData = FXCollections.observableArrayList();

    // ─── CHAMPS CLIENT ────────────────────────────────────────────────────────
    private final TextField nomField     = new TextField();
    private final TextField emailField   = new TextField();
    private final TextField telField     = new TextField();
    private final TextField adresseField = new TextField();
    private int clientIdEnEdition = -1;

    // ─── CHAMPS VÉHICULE ──────────────────────────────────────────────────────
    private final TextField immatField     = new TextField();
    private final TextField marqueField    = new TextField();
    private final TextField modeleField    = new TextField();
    private final TextField valNeufField   = new TextField();
    private final TextField valVenaleField = new TextField();
    private final CheckBox  leasingCheck   = new CheckBox("Leasing");
    private final CheckBox  neufCheck      = new CheckBox("Neuf");
    private boolean vehiculeEnEdition = false;

    // ─── CHAMPS CONTRAT ───────────────────────────────────────────────────────
    private final ComboBox<String> typeContratBox = new ComboBox<>();
    private final ComboBox<String> clientBox      = new ComboBox<>();
    private final ComboBox<String> vehiculeBox    = new ComboBox<>();
    private final ListView<String> garantiesListView = new ListView<>();

    // ─── CHAMPS PAIEMENT ──────────────────────────────────────────────────────
    private final ComboBox<String> contratPaiBox  = new ComboBox<>();
    private final TextField        montantField   = new TextField();

    // ─── CHAMPS SINISTRE ──────────────────────────────────────────────────────
    private final ComboBox<String> contratSinBox  = new ComboBox<>();
    private final TextArea         descSinField   = new TextArea();

    // ─── LISTES ───────────────────────────────────────────────────────────────
    private final ListView<String> clientsListView  = new ListView<>(clientsData);
    private final ListView<String> vehiculesListView= new ListView<>(vehiculesData);
    private final ListView<String> contratsListView = new ListView<>(contratsData);
    private final ListView<String> paiementsListView= new ListView<>(paiementsData);
    private final ListView<String> sinistresListView= new ListView<>(sinistresData);

    // ─── BOUTONS dynamiques ───────────────────────────────────────────────────
    private Button ajouterClientBtn;
    private Button ajouterVehiculeBtn;

    // ─── STATUS ───────────────────────────────────────────────────────────────
    private final Label statusLabel = new Label("");

    // ══════════════════════════════════════════════════════════════════════════
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("🏦 Gestion Assurance");

        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                creerOngletClients(),
                creerOngletVehicules(),
                creerOngletContrats(),
                creerOngletPaiements(),
                creerOngletSinistres()
        );

        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        statusLabel.setPadding(new Insets(6, 12, 6, 12));

        VBox root = new VBox(tabPane, statusLabel);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Scene scene = new Scene(root, 950, 680);
        primaryStage.setScene(scene);
        primaryStage.show();

        rafraichirTout();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ONGLET CLIENTS ───────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════
    private Tab creerOngletClients() {
        Tab tab = new Tab("👤 Clients");
        tab.setClosable(false);

        nomField.setPromptText("Nom complet");
        emailField.setPromptText("Email");
        telField.setPromptText("Téléphone");
        adresseField.setPromptText("Adresse");

        GridPane form = buildGrid();
        form.addRow(0, new Label("Nom :"),     nomField);
        form.addRow(1, new Label("Email :"),   emailField);
        form.addRow(2, new Label("Tél :"),     telField);
        form.addRow(3, new Label("Adresse :"), adresseField);

        ajouterClientBtn = new Button("➕ Ajouter Client");
        Button modifierBtn  = new Button("✏️ Modifier");
        Button supprimerBtn = new Button("🗑 Supprimer");
        Button annulerBtn   = new Button("✖ Annuler");
        annulerBtn.setVisible(false);

        ajouterClientBtn.setOnAction(e -> ajouterClient());

        modifierBtn.setOnAction(e -> {
            String sel = clientsListView.getSelectionModel().getSelectedItem();
            if (sel == null) { afficherErreur("Sélectionne un client !"); return; }
            int id = extraireId(sel);
            try {
                Client c = clientService.chercherParId(id);
                if (c == null) return;
                nomField.setText(c.getNom());
                emailField.setText(c.getEmail());
                telField.setText(c.getTelephone());
                adresseField.setText(c.getAdresse());
                clientIdEnEdition = id;
                ajouterClientBtn.setText("💾 Enregistrer modification");
                annulerBtn.setVisible(true);
            } catch (SQLException ex) { afficherErreur(ex.getMessage()); }
        });

        supprimerBtn.setOnAction(e -> supprimerClient());

        annulerBtn.setOnAction(e -> {
            viderChampClient();
            clientIdEnEdition = -1;
            ajouterClientBtn.setText("➕ Ajouter Client");
            annulerBtn.setVisible(false);
        });

        // Override ajouter pour gérer aussi la modification
        ajouterClientBtn.setOnAction(e -> {
            if (clientIdEnEdition >= 0) modifierClientAction(annulerBtn);
            else ajouterClient();
        });

        HBox boutons = new HBox(8, ajouterClientBtn, modifierBtn, supprimerBtn, annulerBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        Label listLabel = sectionLabel("Liste des clients :");
        clientsListView.setPrefHeight(280);

        VBox content = new VBox(10, form, boutons, listLabel, clientsListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ONGLET VÉHICULES ─────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════
    private Tab creerOngletVehicules() {
        Tab tab = new Tab("🚗 Véhicules");
        tab.setClosable(false);

        immatField.setPromptText("ex: 100TU1234");
        marqueField.setPromptText("Marque");
        modeleField.setPromptText("Modèle");
        valNeufField.setPromptText("Valeur à neuf (DT)");
        valVenaleField.setPromptText("Valeur vénale (DT)");

        GridPane form = buildGrid();
        form.addRow(0, new Label("Immat :"),       immatField);
        form.addRow(1, new Label("Marque :"),      marqueField);
        form.addRow(2, new Label("Modèle :"),      modeleField);
        form.addRow(3, new Label("Val. neuf :"),   valNeufField);
        form.addRow(4, new Label("Val. vénale :"), valVenaleField);
        form.addRow(5, leasingCheck, neufCheck);

        ajouterVehiculeBtn = new Button("➕ Ajouter Véhicule");
        Button modifierBtn  = new Button("✏️ Modifier");
        Button supprimerBtn = new Button("🗑 Supprimer");
        Button annulerBtn   = new Button("✖ Annuler");
        annulerBtn.setVisible(false);

        ajouterVehiculeBtn.setOnAction(e -> {
            if (vehiculeEnEdition) modifierVehiculeAction(annulerBtn);
            else ajouterVehicule();
        });

        modifierBtn.setOnAction(e -> {
            String sel = vehiculesListView.getSelectionModel().getSelectedItem();
            if (sel == null) { afficherErreur("Sélectionne un véhicule !"); return; }
            String immat = sel.split("\\|")[0].trim();
            try {
                Vehicule v = vehiculeService.chercherParImmat(immat);
                if (v == null) return;
                immatField.setText(v.getImmatriculation());
                immatField.setEditable(false); // immat non modifiable
                marqueField.setText(v.getMarque());
                modeleField.setText(v.getModele());
                valNeufField.setText(String.valueOf(v.getValeurANeuf()));
                valVenaleField.setText(String.valueOf(v.getValeurVenale()));
                leasingCheck.setSelected(v.isLeasing());
                neufCheck.setSelected(v.isEstNeuf());
                vehiculeEnEdition = true;
                ajouterVehiculeBtn.setText("💾 Enregistrer modification");
                annulerBtn.setVisible(true);
            } catch (SQLException ex) { afficherErreur(ex.getMessage()); }
        });

        supprimerBtn.setOnAction(e -> supprimerVehicule());

        annulerBtn.setOnAction(e -> {
            viderChampVehicule();
            vehiculeEnEdition = false;
            immatField.setEditable(true);
            ajouterVehiculeBtn.setText("➕ Ajouter Véhicule");
            annulerBtn.setVisible(false);
        });

        HBox boutons = new HBox(8, ajouterVehiculeBtn, modifierBtn, supprimerBtn, annulerBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        Label listLabel = sectionLabel("Liste des véhicules :");
        vehiculesListView.setPrefHeight(230);

        VBox content = new VBox(10, form, boutons, listLabel, vehiculesListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ONGLET CONTRATS ──────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════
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

        // ── Garanties (multi-sélection) ──
        garantiesListView.getItems().addAll(
                "BRIS_DE_GLACE — 80 DT",
                "INCENDIE_VOL — 150 DT",
                "ASSISTANCE_24H — 60 DT",
                "PACK_PRO — 200 DT",
                "TIERCE_CONDUCTEUR — 90 DT",
                "CATASTROPHES_NAT — 70 DT"
        );
        garantiesListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        garantiesListView.setPrefHeight(130);

        Label garantiesLabel = sectionLabel("Garanties optionnelles (Ctrl+clic pour multi-sélection) :");

        GridPane form = buildGrid();
        form.addRow(0, new Label("Type :"),     typeContratBox);
        form.addRow(1, new Label("Client :"),   clientBox);
        form.addRow(2, new Label("Véhicule :"), vehiculeBox);

        Button creerBtn      = new Button("📄 Créer Contrat");
        Button rafraichirBtn = new Button("🔄 Rafraîchir");

        creerBtn.setOnAction(e -> creerContrat());
        rafraichirBtn.setOnAction(e -> rafraichirTout());

        HBox boutons = new HBox(8, creerBtn, rafraichirBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        Label listLabel = sectionLabel("Liste des contrats :");
        contratsListView.setPrefHeight(200);

        VBox content = new VBox(10, form, garantiesLabel, garantiesListView, boutons, listLabel, contratsListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ONGLET PAIEMENTS ─────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════
    private Tab creerOngletPaiements() {
        Tab tab = new Tab("💰 Paiements");
        tab.setClosable(false);

        contratPaiBox.setPromptText("Choisir un contrat");
        montantField.setPromptText("Montant à payer (DT)");

        GridPane form = buildGrid();
        form.addRow(0, new Label("Contrat :"), contratPaiBox);
        form.addRow(1, new Label("Montant :"), montantField);

        // Afficher les infos du contrat sélectionné
        Label infoContrat = new Label("");
        infoContrat.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        infoContrat.setTextFill(Color.DARKBLUE);

        contratPaiBox.setOnAction(e -> {
            String sel = contratPaiBox.getValue();
            if (sel == null) return;
            // Extraire le numéro et afficher la prime
            try {
                for (Contrat c : contratService.getTousLesContrats()) {
                    if (sel.startsWith("N°" + c.getNumero())) {
                        infoContrat.setText("Prime totale : " + c.getPrime() + " DT  |  Client : " + c.getClient().getNom());
                        montantField.setText(String.valueOf(c.getPrime()));
                        break;
                    }
                }
            } catch (SQLException ex) { /* ignore */ }
        });

        Button payerBtn      = new Button("💳 Effectuer Paiement");
        Button consulterBtn  = new Button("🔍 Voir paiements du contrat");

        payerBtn.setOnAction(e -> effectuerPaiement());
        consulterBtn.setOnAction(e -> chargerPaiementsContrat());

        HBox boutons = new HBox(8, payerBtn, consulterBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        Label listLabel = sectionLabel("Historique des paiements :");
        paiementsListView.setPrefHeight(300);

        VBox content = new VBox(10, form, infoContrat, boutons, listLabel, paiementsListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ONGLET SINISTRES ─────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════
    private Tab creerOngletSinistres() {
        Tab tab = new Tab("⚠️ Sinistres");
        tab.setClosable(false);

        contratSinBox.setPromptText("Choisir un contrat");
        descSinField.setPromptText("Description du sinistre...");
        descSinField.setPrefRowCount(4);
        descSinField.setWrapText(true);

        GridPane form = buildGrid();
        form.addRow(0, new Label("Contrat :"),     contratSinBox);
        form.addRow(1, new Label("Description :"), descSinField);

        Button declarerBtn  = new Button("🚨 Déclarer Sinistre");
        Button consulterBtn = new Button("🔍 Voir sinistres du contrat");

        declarerBtn.setOnAction(e -> declarerSinistre());
        consulterBtn.setOnAction(e -> chargerSinistresContrat());

        HBox boutons = new HBox(8, declarerBtn, consulterBtn);
        boutons.setPadding(new Insets(0, 15, 10, 15));

        Label listLabel = sectionLabel("Historique des sinistres :");
        sinistresListView.setPrefHeight(300);

        VBox content = new VBox(10, form, boutons, listLabel, sinistresListView);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ACTIONS CLIENTS ──────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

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
            viderChampClient();
            rafraichirClients();
        } catch (SQLException ex) {
            afficherErreur("Erreur BDD : " + ex.getMessage());
        }
    }

    private void modifierClientAction(Button annulerBtn) {
        try {
            String nom     = nomField.getText().trim();
            String email   = emailField.getText().trim();
            String tel     = telField.getText().trim();
            String adresse = adresseField.getText().trim();

            if (nom.isEmpty() || email.isEmpty()) {
                afficherErreur("Nom et Email sont obligatoires !");
                return;
            }
            clientService.modifierClient(clientIdEnEdition, nom, email, tel, adresse);
            afficherSucces("Client modifié !");
            viderChampClient();
            clientIdEnEdition = -1;
            ajouterClientBtn.setText("➕ Ajouter Client");
            annulerBtn.setVisible(false);
            rafraichirClients();
        } catch (SQLException ex) {
            afficherErreur("Erreur BDD : " + ex.getMessage());
        }
    }

    private void supprimerClient() {
        String sel = clientsListView.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionne un client !"); return; }
        try {
            int id = extraireId(sel);
            clientService.supprimerClient(id);
            afficherSucces("Client supprimé !");
            rafraichirClients();
        } catch (SQLException ex) {
            afficherErreur("Erreur : " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ACTIONS VÉHICULES ────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

    private void ajouterVehicule() {
        try {
            String immat  = immatField.getText().trim();
            String marque = marqueField.getText().trim();
            String modele = modeleField.getText().trim();

            if (immat.isEmpty() || marque.isEmpty()) {
                afficherErreur("Immatriculation et Marque sont obligatoires !");
                return;
            }
            double valNeuf = parseDouble(valNeufField.getText());
            double valVen  = parseDouble(valVenaleField.getText());

            vehiculeService.ajouterVehicule(immat, marque, modele,
                    leasingCheck.isSelected(), neufCheck.isSelected(), valNeuf, valVen);
            afficherSucces("Véhicule '" + immat + "' ajouté !");
            viderChampVehicule();
            rafraichirVehicules();
        } catch (NumberFormatException ex) {
            afficherErreur("Les valeurs doivent être des nombres !");
        } catch (SQLException ex) {
            afficherErreur("Erreur BDD : " + ex.getMessage());
        }
    }

    private void modifierVehiculeAction(Button annulerBtn) {
        try {
            String immat  = immatField.getText().trim();
            String marque = marqueField.getText().trim();
            String modele = modeleField.getText().trim();
            double valNeuf = parseDouble(valNeufField.getText());
            double valVen  = parseDouble(valVenaleField.getText());

            vehiculeService.modifierVehicule(immat, marque, modele,
                    leasingCheck.isSelected(), neufCheck.isSelected(), valNeuf, valVen);
            afficherSucces("Véhicule modifié !");
            viderChampVehicule();
            vehiculeEnEdition = false;
            immatField.setEditable(true);
            ajouterVehiculeBtn.setText("➕ Ajouter Véhicule");
            annulerBtn.setVisible(false);
            rafraichirVehicules();
        } catch (NumberFormatException ex) {
            afficherErreur("Les valeurs doivent être des nombres !");
        } catch (SQLException ex) {
            afficherErreur("Erreur BDD : " + ex.getMessage());
        }
    }

    private void supprimerVehicule() {
        String sel = vehiculesListView.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionne un véhicule !"); return; }
        try {
            String immat = sel.split("\\|")[0].trim();
            vehiculeService.supprimerVehicule(immat);
            afficherSucces("Véhicule supprimé !");
            rafraichirVehicules();
        } catch (SQLException ex) {
            afficherErreur("Erreur : " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ACTIONS CONTRATS ─────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

    private void creerContrat() {
        try {
            String typeStr   = typeContratBox.getValue();
            String clientStr = clientBox.getValue();
            String immat     = vehiculeBox.getValue();

            if (typeStr == null || clientStr == null || immat == null) {
                afficherErreur("Tous les champs sont obligatoires !");
                return;
            }

            // Récupérer les garanties sélectionnées
            List<GarantieOption> options = new ArrayList<>();
            for (String g : garantiesListView.getSelectionModel().getSelectedItems()) {
                String nom = g.split("—")[0].trim();
                options.add(GarantieOption.valueOf(nom));
            }

            TypeContrat type    = TypeContrat.valueOf(typeStr);
            int clientId        = extraireId(clientStr);
            Client client       = clientService.chercherParId(clientId);
            String immatPure    = immat.split("\\|")[0].trim();
            Vehicule vehicule   = vehiculeService.chercherParImmat(immatPure);
            String numero       = "C" + System.currentTimeMillis();

            Contrat c = contratService.creerContrat(numero, type, client, vehicule, options);
            afficherSucces("Contrat " + numero + " créé ! Prime : " + c.getPrime() + " DT");

            // Réinitialiser la sélection de garanties
            garantiesListView.getSelectionModel().clearSelection();
            typeContratBox.setValue(null);
            vehiculeBox.setValue(null);

            rafraichirContrats();
        } catch (ContratException ex) {
            afficherErreur("Règle métier : " + ex.getMessage());
        } catch (SQLException ex) {
            afficherErreur("Erreur BDD : " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ACTIONS PAIEMENTS ────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

    private void effectuerPaiement() {
        try {
            String sel = contratPaiBox.getValue();
            if (sel == null) { afficherErreur("Choisis un contrat !"); return; }
            String montantStr = montantField.getText().trim();
            if (montantStr.isEmpty()) { afficherErreur("Saisis un montant !"); return; }

            double montant = Double.parseDouble(montantStr);
            // Retrouver le contrat par son numéro
            Contrat contrat = trouverContratParComboValeur(sel);
            if (contrat == null) { afficherErreur("Contrat introuvable !"); return; }

            Paiement p = paiementService.effectuerPaiement(contrat, montant);
            afficherSucces("Paiement de " + montant + " DT effectué ! Soldé : " + (p.estSolde() ? "OUI ✅" : "NON"));
            montantField.clear();
            chargerPaiementsContrat();
        } catch (NumberFormatException ex) {
            afficherErreur("Montant invalide !");
        } catch (Exception ex) {
            afficherErreur("Erreur : " + ex.getMessage());
        }
    }

    private void chargerPaiementsContrat() {
        String sel = contratPaiBox.getValue();
        if (sel == null) { afficherErreur("Choisis un contrat !"); return; }
        try {
            Contrat contrat = trouverContratParComboValeur(sel);
            if (contrat == null) return;
            paiementsData.clear();
            for (Paiement p : paiementService.getPaiementsParContrat(contrat)) {
                paiementsData.add("💳 " + p.getDatePaiement()
                        + " | Montant : " + p.getMontantPaye() + " DT"
                        + " | Soldé : " + (p.estSolde() ? "✅ OUI" : "❌ NON"));
            }
            if (paiementsData.isEmpty()) afficherSucces("Aucun paiement pour ce contrat.");
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement paiements : " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── ACTIONS SINISTRES ────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

    private void declarerSinistre() {
        try {
            String sel  = contratSinBox.getValue();
            String desc = descSinField.getText().trim();

            if (sel == null)    { afficherErreur("Choisis un contrat !"); return; }
            if (desc.isEmpty()) { afficherErreur("Saisis une description !"); return; }

            Contrat contrat = trouverContratParComboValeur(sel);
            if (contrat == null) { afficherErreur("Contrat introuvable !"); return; }

            sinistreService.ajouterSinistre(contrat, desc);
            afficherSucces("Sinistre déclaré pour le contrat " + contrat.getNumero());
            descSinField.clear();
            chargerSinistresContrat();
        } catch (SQLException ex) {
            afficherErreur("Erreur BDD : " + ex.getMessage());
        }
    }

    private void chargerSinistresContrat() {
        String sel = contratSinBox.getValue();
        if (sel == null) { afficherErreur("Choisis un contrat !"); return; }
        try {
            Contrat contrat = trouverContratParComboValeur(sel);
            if (contrat == null) return;
            sinistresData.clear();
            for (Sinistre s : sinistreService.getSinistresParContrat(contrat)) {
                sinistresData.add("⚠️ " + s.getDate()
                        + " | " + s.getDescription());
            }
            if (sinistresData.isEmpty()) afficherSucces("Aucun sinistre pour ce contrat.");
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement sinistres : " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── RAFRAÎCHISSEMENT ─────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

    private void rafraichirTout() {
        rafraichirClients();
        rafraichirVehicules();
        rafraichirContrats();
    }

    private void rafraichirClients() {
        try {
            clientsData.clear();
            clientBox.getItems().clear();
            for (Client c : clientService.getTousLesClients()) {
                String ligne = "ID:" + c.getId() + " | " + c.getNom() + " | " + c.getEmail();
                clientsData.add(ligne);
                clientBox.getItems().add(ligne);
            }
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement clients : " + ex.getMessage());
        }
    }

    private void rafraichirVehicules() {
        try {
            vehiculesData.clear();
            vehiculeBox.getItems().clear();
            for (Vehicule v : vehiculeService.getTousLesVehicules()) {
                String ligne = v.getImmatriculation() + " | " + v.getMarque()
                        + " " + v.getModele()
                        + (v.isLeasing() ? " [LEASING]" : "")
                        + (v.isEstNeuf() ? " [NEUF]" : " [OCCASION]")
                        + " | Val: " + v.getValeurAssurable() + " DT";
                vehiculesData.add(ligne);
                vehiculeBox.getItems().add(ligne);
            }
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement véhicules : " + ex.getMessage());
        }
    }

    private void rafraichirContrats() {
        try {
            contratsData.clear();
            contratPaiBox.getItems().clear();
            contratSinBox.getItems().clear();

            for (Contrat c : contratService.getTousLesContrats()) {
                String ligne = "N°" + c.getNumero()
                        + " | " + c.getTypeContrat()
                        + " | " + c.getStatut()
                        + " | Prime: " + c.getPrime() + " DT"
                        + " | Client: " + c.getClient().getNom()
                        + " | Véhicule: " + c.getVehicule().getImmatriculation();
                contratsData.add(ligne);
                contratPaiBox.getItems().add(ligne);
                contratSinBox.getItems().add(ligne);
            }
        } catch (SQLException ex) {
            afficherErreur("Erreur chargement contrats : " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ─── UTILITAIRES ──────────────────────────────────────────────────────────
    // ══════════════════════════════════════════════════════════════════════════

    private GridPane buildGrid() {
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10);
        g.setPadding(new Insets(15));
        return g;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setPadding(new Insets(5, 15, 0, 15));
        l.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        return l;
    }

    private int extraireId(String ligne) {
        return Integer.parseInt(ligne.split("\\|")[0].replace("ID:", "").trim());
    }

    private double parseDouble(String s) {
        String val = s.trim();
        return val.isEmpty() ? 0.0 : Double.parseDouble(val);
    }

    private void viderChampClient() {
        nomField.clear(); emailField.clear();
        telField.clear(); adresseField.clear();
    }

    private void viderChampVehicule() {
        immatField.clear(); marqueField.clear(); modeleField.clear();
        valNeufField.clear(); valVenaleField.clear();
        leasingCheck.setSelected(false); neufCheck.setSelected(false);
    }

    /** Retrouve un Contrat depuis la valeur affichée dans une ComboBox */
    private Contrat trouverContratParComboValeur(String val) throws SQLException {
        // Le numéro est après "N°" et avant le premier " | "
        String numero = val.replace("N°", "").split("\\|")[0].trim();
        for (Contrat c : contratService.getTousLesContrats()) {
            if (c.getNumero().equals(numero)) return c;
        }
        return null;
    }

    private void afficherSucces(String msg) {
        statusLabel.setTextFill(Color.GREEN);
        statusLabel.setText("✅ " + msg);
    }

    private void afficherErreur(String msg) {
        statusLabel.setTextFill(Color.RED);
        statusLabel.setText("❌ " + msg);
    }
}