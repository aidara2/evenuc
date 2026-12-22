package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import androidx.appcompat.app.AppCompatActivity;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.api.SessionManager;
import ca.uc.evenuc.model.ConnexionRequest;
import ca.uc.evenuc.model.ConnexionResponse;
import ca.uc.evenuc.model.InscriptionCompteRequest;
import ca.uc.evenuc.model.Utilisateur;

/** Creation de compte (le role est choisi ici), puis connexion automatique. */
public class RegisterActivity extends AppCompatActivity {

    private EditText champNom, champCourriel, champMotDePasse;
    private RadioGroup groupeRole;
    private Button btnInscription;
    private ProgressBar chargement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        setTitle(R.string.titre_inscription);

        champNom = findViewById(R.id.champNom);
        champCourriel = findViewById(R.id.champCourriel);
        champMotDePasse = findViewById(R.id.champMotDePasse);
        groupeRole = findViewById(R.id.groupeRole);
        btnInscription = findViewById(R.id.btnInscription);
        chargement = findViewById(R.id.chargement);

        btnInscription.setOnClickListener(v -> inscrire());
    }

    private boolean valider(String nom, String courriel, String motDePasse) {
        boolean ok = true;
        if (nom.isEmpty()) {
            champNom.setError(getString(R.string.erreur_champ_vide));
            ok = false;
        }
        if (courriel.isEmpty()) {
            champCourriel.setError(getString(R.string.erreur_champ_vide));
            ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(courriel).matches()) {
            champCourriel.setError(getString(R.string.erreur_courriel));
            ok = false;
        }
        if (motDePasse.length() < 8) {
            champMotDePasse.setError(getString(R.string.erreur_mot_de_passe));
            ok = false;
        }
        return ok;
    }

    private void inscrire() {
        String nom = champNom.getText().toString().trim();
        String courriel = champCourriel.getText().toString().trim();
        String motDePasse = champMotDePasse.getText().toString();
        if (!valider(nom, courriel, motDePasse)) return;

        String role = (groupeRole.getCheckedRadioButtonId() == R.id.radioOrganisateur)
                ? "ORGANISATEUR" : "ETUDIANT";

        chargement.setVisibility(View.VISIBLE);
        btnInscription.setEnabled(false);

        ApiClient.get(this).inscription(new InscriptionCompteRequest(nom, courriel, motDePasse, role))
                .enqueue(new ApiCallback<Utilisateur>(this) {
                    @Override
                    public void onSucces(Utilisateur u) {
                        connecterAutomatiquement(courriel, motDePasse);
                    }

                    @Override
                    public void onErreur(String message) {
                        super.onErreur(message);
                        chargement.setVisibility(View.GONE);
                        btnInscription.setEnabled(true);
                    }
                });
    }

    private void connecterAutomatiquement(String courriel, String motDePasse) {
        ApiClient.get(this).connexion(new ConnexionRequest(courriel, motDePasse))
                .enqueue(new ApiCallback<ConnexionResponse>(this) {
                    @Override
                    public void onSucces(ConnexionResponse r) {
                        new SessionManager(RegisterActivity.this).enregistrer(r.token, r.nom, r.role);
                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }

                    @Override
                    public void onFin() {
                        chargement.setVisibility(View.GONE);
                        btnInscription.setEnabled(true);
                    }
                });
    }
}
