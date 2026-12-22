package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.api.SessionManager;
import ca.uc.evenuc.model.ConnexionRequest;
import ca.uc.evenuc.model.ConnexionResponse;

/** Ecran de connexion. */
public class LoginActivity extends AppCompatActivity {

    private EditText champCourriel, champMotDePasse;
    private Button btnConnexion;
    private ProgressBar chargement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        setTitle(R.string.titre_connexion);

        champCourriel = findViewById(R.id.champCourriel);
        champMotDePasse = findViewById(R.id.champMotDePasse);
        btnConnexion = findViewById(R.id.btnConnexion);
        chargement = findViewById(R.id.chargement);

        btnConnexion.setOnClickListener(v -> connecter());
        findViewById(R.id.btnAllerInscription).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    /** Validation cote client (confort seulement : le serveur verifie aussi). */
    private boolean valider(String courriel, String motDePasse) {
        boolean ok = true;
        if (courriel.isEmpty()) {
            champCourriel.setError(getString(R.string.erreur_champ_vide));
            ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(courriel).matches()) {
            champCourriel.setError(getString(R.string.erreur_courriel));
            ok = false;
        }
        if (motDePasse.isEmpty()) {
            champMotDePasse.setError(getString(R.string.erreur_champ_vide));
            ok = false;
        } else if (motDePasse.length() < 8) {
            champMotDePasse.setError(getString(R.string.erreur_mot_de_passe));
            ok = false;
        }
        return ok;
    }

    private void connecter() {
        String courriel = champCourriel.getText().toString().trim();
        String motDePasse = champMotDePasse.getText().toString();
        if (!valider(courriel, motDePasse)) return;

        chargement.setVisibility(View.VISIBLE);
        btnConnexion.setEnabled(false);

        ApiClient.get(this).connexion(new ConnexionRequest(courriel, motDePasse))
                .enqueue(new ApiCallback<ConnexionResponse>(this) {
                    @Override
                    public void onSucces(ConnexionResponse r) {
                        // On garde le jeton, puis on ouvre l'ecran principal (onglets selon le role)
                        new SessionManager(LoginActivity.this).enregistrer(r.token, r.nom, r.role);
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }

                    @Override
                    public void onFin() {
                        chargement.setVisibility(View.GONE);
                        btnConnexion.setEnabled(true);
                    }
                });
    }
}
