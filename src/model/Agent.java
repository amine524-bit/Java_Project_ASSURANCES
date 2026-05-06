package model;

public class Agent extends Utilisateur {

    private String matricule;
    private String agence;

    public Agent(int id, String nom, String email,
                 String matricule, String agence) {
        super(id, nom, email);
        this.matricule = matricule;
        this.agence    = agence;
    }

    @Override
    public void afficherInfos() {
        System.out.println("=== AGENT ===");
        System.out.println("Nom       : " + getNom());
        System.out.println("Email     : " + getEmail());
        System.out.println("Matricule : " + matricule);
        System.out.println("Agence    : " + agence);
    }

    public String getMatricule() { return matricule; }
    public String getAgence()    { return agence; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public void setAgence(String agence)       { this.agence = agence; }
}