package model;

public class Client extends Utilisateur {

    private String telephone;
    private String adresse;

    public Client(int id,String nom, String email, String telephone, String adresse) {
                super(id,nom,email);
                this.telephone = telephone;
                this.adresse = adresse;
            }

    @Override
    public void afficherInfos() {
        System.out.println("=== CLIENT ===");
        System.out.println("Nom     : " + getNom());
        System.out.println("Email   : " + getEmail());
        System.out.println("Tél     : " + telephone);
        System.out.println("Adresse : " + adresse);
    }

    // Getters / Setters
    public String getTelephone() { return telephone; }
    public String getAdresse()   { return adresse; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse)     { this.adresse = adresse; }
}
