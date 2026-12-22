package ca.uc.evenuc.api;

import android.content.Context;
import android.content.SharedPreferences;

/** Garde le jeton JWT, le nom et le role dans les SharedPreferences. */
public class SessionManager {

    private static final String FICHIER = "evenuc_session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public void enregistrer(String token, String nom, String role) {
        prefs.edit()
                .putString("token", token)
                .putString("nom", nom)
                .putString("role", role)
                .apply();
    }

    public String getToken() { return prefs.getString("token", null); }
    public String getNom()   { return prefs.getString("nom", null); }
    public String getRole()  { return prefs.getString("role", null); }

    public boolean estConnecte()     { return getToken() != null; }
    public boolean estEtudiant()     { return "ETUDIANT".equals(getRole()); }
    public boolean estOrganisateur() { return "ORGANISATEUR".equals(getRole()); }

    /** Deconnexion : on efface le jeton. */
    public void deconnecter() {
        prefs.edit().clear().apply();
    }
}
