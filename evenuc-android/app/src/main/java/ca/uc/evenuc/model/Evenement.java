package ca.uc.evenuc.model;

/** Un evenement tel que renvoye par l'API (les noms = les champs du JSON). */
public class Evenement {
    public Long id;
    public String titre;
    public String description;
    public String lieu;
    public String dateDebut;   // ex. "2026-12-18T13:00:00"
    public String dateFin;
    public int capacite;
    public int nbConfirmes;
    public int placesRestantes; // calcule par le serveur (R7)
    public String statut;       // PUBLIE, ANNULE, TERMINE
    public Long categorieId;
    public String categorie;
    public Long organisateurId;
    public String organisateur;
}
