package model;

public class Vehicule {

    private String  immatriculation;
    private String  marque;
    private String  modele;
    private boolean leasing;
    private boolean estNeuf;
    private double  valeurANeuf;   // prix neuf du véhicule
    private double  valeurVenale;  // prix actuel du marché

    public Vehicule(String immatriculation, String marque, String modele,
                    boolean leasing, boolean estNeuf,
                    double valeurANeuf, double valeurVenale) {
        this.immatriculation = immatriculation;
        this.marque          = marque;
        this.modele          = modele;
        this.leasing         = leasing;
        this.estNeuf         = estNeuf;
        this.valeurANeuf     = valeurANeuf;
        this.valeurVenale    = valeurVenale;
    }

    // Retourne la valeur à utiliser pour le calcul
    public double getValeurAssurable() {
        return estNeuf ? valeurANeuf : valeurVenale;
    }

    public void afficherInfos() {
        System.out.println("Véhicule : " + marque + " " + modele
                + " (" + immatriculation + ")"
                + (leasing  ? " — LEASING"  : "")
                + (estNeuf  ? " — NEUF"     : " — OCCASION")
                + " | Valeur : " + getValeurAssurable() + " DT");
    }

    // Getters
    public String  getImmatriculation() { return immatriculation; }
    public String  getMarque()          { return marque; }
    public String  getModele()          { return modele; }
    public boolean isLeasing()          { return leasing; }
    public boolean isEstNeuf()          { return estNeuf; }
    public double  getValeurANeuf()     { return valeurANeuf; }
    public double  getValeurVenale()    { return valeurVenale; }

    // Setters
    public void setLeasing(boolean leasing)       { this.leasing = leasing; }
    public void setEstNeuf(boolean estNeuf)       { this.estNeuf = estNeuf; }
    public void setValeurANeuf(double v)          { this.valeurANeuf = v; }
    public void setValeurVenale(double v)         { this.valeurVenale = v; }
    public void setImmatriculation(String immat)  { this.immatriculation = immat; }
    public void setMarque(String marque)          { this.marque = marque; }
    public void setModele(String modele)          { this.modele = modele; }


}