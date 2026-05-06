package model;

import java.time.LocalDate;

public class Sinistre {

    private int       id;
    private String    description;
    private LocalDate date;
    private Contrat   contrat;

    public Sinistre(Contrat contrat, String description) {
        this.contrat     = contrat;
        this.description = description;
        this.date        = LocalDate.now();
    }

    public Sinistre(int id, Contrat contrat,
                    String description, LocalDate date) {
        this.id          = id;
        this.contrat     = contrat;
        this.description = description;
        this.date        = date;
    }

    public void afficherInfos() {
        System.out.println("=== SINISTRE ===");
        System.out.println("Contrat     : " + contrat.getNumero());
        System.out.println("Description : " + description);
        System.out.println("Date        : " + date);
    }

    // Getters
    public int       getId()          { return id; }
    public String    getDescription() { return description; }
    public LocalDate getDate()        { return date; }
    public Contrat   getContrat()     { return contrat; }
    public void      setId(int id)    { this.id = id; }
}