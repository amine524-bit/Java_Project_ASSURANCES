package model;

public enum TypeContrat {
    TOUS_RISQUES          (0.035, false),
    DOMMAGES_COLLISION    (0.028, false),
    AU_TIERS              (0.0,   true),   // montant fixe
    AU_TIERS_INCENDIE_VOL (0.0,   true);   // montant fixe

    private final double taux;
    private final boolean montantFixe;

    TypeContrat(double taux, boolean montantFixe) {
        this.taux        = taux;
        this.montantFixe = montantFixe;
    }

    public double getTaux()          { return taux; }
    public boolean isMontantFixe()   { return montantFixe; }

    // Retourne le montant fixe si applicable
    public double getMontantFixe() {
        if (this == AU_TIERS)               return 400.0;
        if (this == AU_TIERS_INCENDIE_VOL)  return 650.0;
        return 0.0;
    }
}