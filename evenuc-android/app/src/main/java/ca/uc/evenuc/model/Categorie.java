package ca.uc.evenuc.model;

public class Categorie {
    public Long id;
    public String nom;

    public Categorie(Long id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    /** Le Spinner affiche ce texte. */
    @Override
    public String toString() {
        return nom;
    }
}
