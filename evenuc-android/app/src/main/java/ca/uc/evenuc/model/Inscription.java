package ca.uc.evenuc.model;

public class Inscription {
    public Long id;
    public String statut;      // EN_ATTENTE, CONFIRMEE, REFUSEE, ANNULEE, PRESENT, ABSENT
    public String dateDemande;
    public Long etudiantId;
    public String etudiantNom;
    public String etudiantCourriel;
    public Evenement evenement;
}
