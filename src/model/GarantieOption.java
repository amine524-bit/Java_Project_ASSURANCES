package model;

public enum GarantieOption {
    BRIS_DE_GLACE        (80.0),
    INCENDIE_VOL         (150.0),
    ASSISTANCE_24H       (60.0),
    PACK_PRO             (200.0),
    TIERCE_CONDUCTEUR    (90.0),
    CATASTROPHES_NAT     (70.0);

    private final double prix;

    GarantieOption(double prix) {
        this.prix = prix;
    }

    public double getPrix() { return prix; }
}