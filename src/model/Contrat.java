package model;

import java.util.ArrayList;
import java.util.List;

public class Contrat {

    private int               id;       // ← AJOUTER
    private String            numero;
    private TypeContrat       typeContrat;
    private StatutContrat     statut;
    private double            prime;
    private Client            client;
    private Vehicule          vehicule;
    private List<GarantieOption> options;

    // Constructeur sans id (nouveau contrat)
    public Contrat(String numero, TypeContrat typeContrat,
                   Client client, Vehicule vehicule,
                   List<GarantieOption> options) {
        this.numero      = numero;
        this.typeContrat = typeContrat;
        this.statut      = StatutContrat.ACTIF;
        this.client      = client;
        this.vehicule    = vehicule;
        this.options     = (options != null) ? options : new ArrayList<>();
        this.prime       = calculerPrime();
    }

    // Constructeur avec id (contrat venant de la base)
    public Contrat(int id, String numero, TypeContrat typeContrat,
                   StatutContrat statut, double prime,
                   Client client, Vehicule vehicule,
                   List<GarantieOption> options) {
        this.id          = id;
        this.numero      = numero;
        this.typeContrat = typeContrat;
        this.statut      = statut;
        this.prime       = prime;
        this.client      = client;
        this.vehicule    = vehicule;
        this.options     = (options != null) ? options : new ArrayList<>();
    }

    public double calculerPrime() {
        double valeur = vehicule.getValeurAssurable();
        double base;

        if (typeContrat.isMontantFixe()) {
            base = typeContrat.getMontantFixe();
        } else {
            base = valeur * typeContrat.getTaux();
        }

        double totalOptions = 0;
        for (GarantieOption opt : options) {
            totalOptions += opt.getPrix();
        }

        double total = base + totalOptions;
        if (vehicule.isLeasing()) {
            total = total * 1.20;
        }

        return Math.round(total * 100.0) / 100.0;
    }

    public void afficherInfos() {
        System.out.println("=== CONTRAT " + numero + " ===");
        System.out.println("Type    : " + typeContrat);
        System.out.println("Statut  : " + statut);
        System.out.println("Client  : " + client.getNom());
        System.out.println("Véhicule: " + vehicule.getMarque()
                + " " + vehicule.getModele());
        System.out.println("Prime   : " + prime + " DT");
    }

    // Getters
    public int               getId()          { return id; }
    public String            getNumero()      { return numero; }
    public TypeContrat       getTypeContrat() { return typeContrat; }
    public StatutContrat     getStatut()      { return statut; }
    public double            getPrime()       { return prime; }
    public Client            getClient()      { return client; }
    public Vehicule          getVehicule()    { return vehicule; }
    public List<GarantieOption> getOptions() { return options; }

    // Setters
    public void setId(int id)                  { this.id = id; }
    public void setStatut(StatutContrat statut){ this.statut = statut; }
}