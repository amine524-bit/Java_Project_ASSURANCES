package model;

import java.time.LocalDate;

public class Paiement implements Payable {

    private int        id;
    private Contrat    contrat;
    private double     montantPaye;
    private LocalDate  datePaiement;

    public Paiement(Contrat contrat) {
        this.contrat      = contrat;
        this.montantPaye  = 0;
        this.datePaiement = LocalDate.now();
    }

    public Paiement(int id, Contrat contrat,
                    double montantPaye, LocalDate datePaiement) {
        this.id           = id;
        this.contrat      = contrat;
        this.montantPaye  = montantPaye;
        this.datePaiement = datePaiement;
    }

    @Override
    public void payer(double montant) throws Exception {
        if (montant <= 0) {
            throw new Exception("Le montant doit être positif !");
        }
        if (estSolde()) {
            throw new Exception("Ce contrat est déjà soldé !");
        }
        this.montantPaye += montant;

        // Si payé intégralement → activer le contrat
        if (estSolde()) {
            contrat.setStatut(StatutContrat.ACTIF);
        }
    }

    @Override
    public double getMontantPaye() {
        return montantPaye;
    }

    @Override
    public boolean estSolde() {
        return montantPaye >= contrat.getPrime();
    }

    public double getMontantRestant() {
        return contrat.getPrime() - montantPaye;
    }

    public void afficherInfos() {
        System.out.println("=== PAIEMENT ===");
        System.out.println("Contrat  : " + contrat.getNumero());
        System.out.println("Prime    : " + contrat.getPrime() + " DT");
        System.out.println("Payé     : " + montantPaye + " DT");
        System.out.println("Restant  : " + getMontantRestant() + " DT");
        System.out.println("Soldé    : " + (estSolde() ? "OUI" : "NON"));
        System.out.println("Date     : " + datePaiement);
    }

    // Getters
    public int       getId()          { return id; }
    public Contrat   getContrat()     { return contrat; }
    public LocalDate getDatePaiement(){ return datePaiement; }
    public void      setId(int id)    { this.id = id; }
}