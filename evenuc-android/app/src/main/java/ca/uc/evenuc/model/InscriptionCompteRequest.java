package ca.uc.evenuc.model;

public class InscriptionCompteRequest {
    public String nom;
    public String courriel;
    public String motDePasse;
    public String role;

    public InscriptionCompteRequest(String nom, String courriel, String motDePasse, String role) {
        this.nom = nom;
        this.courriel = courriel;
        this.motDePasse = motDePasse;
        this.role = role;
    }
}
