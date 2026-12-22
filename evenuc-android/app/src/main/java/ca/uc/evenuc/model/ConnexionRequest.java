package ca.uc.evenuc.model;

public class ConnexionRequest {
    public String courriel;
    public String motDePasse;

    public ConnexionRequest(String courriel, String motDePasse) {
        this.courriel = courriel;
        this.motDePasse = motDePasse;
    }
}
