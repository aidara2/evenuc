package ca.uc.evenuc.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.api.SessionManager;
import ca.uc.evenuc.model.Evenement;
import ca.uc.evenuc.model.Inscription;
import ca.uc.evenuc.util.Format;

/**
 * Detail d'un evenement (ouvert par Intent avec l'id en extra).
 * Bouton "M'inscrire" visible seulement pour un ETUDIANT, desactive si complet.
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "evenement_id";

    private long evenementId;
    private TextView texteTitre, badgeStatut, texteDescription, texteDates, texteLieu,
            texteCategorie, texteOrganisateur, textePlaces;
    private Button btnInscrire;
    private ProgressBar chargement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        evenementId = getIntent().getLongExtra(EXTRA_ID, -1);

        texteTitre = findViewById(R.id.texteTitre);
        badgeStatut = findViewById(R.id.badgeStatut);
        texteDescription = findViewById(R.id.texteDescription);
        texteDates = findViewById(R.id.texteDates);
        texteLieu = findViewById(R.id.texteLieu);
        texteCategorie = findViewById(R.id.texteCategorie);
        texteOrganisateur = findViewById(R.id.texteOrganisateur);
        textePlaces = findViewById(R.id.textePlaces);
        btnInscrire = findViewById(R.id.btnInscrire);
        chargement = findViewById(R.id.chargement);

        // Seul un etudiant connecte voit le bouton
        boolean etudiant = new SessionManager(this).estEtudiant();
        btnInscrire.setVisibility(etudiant ? View.VISIBLE : View.GONE);
        btnInscrire.setOnClickListener(v -> sInscrire());
    }

    @Override
    protected void onResume() {
        super.onResume();
        charger();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void charger() {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(this).evenement(evenementId).enqueue(new ApiCallback<Evenement>(this) {
            @Override
            public void onSucces(Evenement e) {
                afficher(e);
            }

            @Override
            public void onFin() {
                chargement.setVisibility(View.GONE);
            }
        });
    }

    private void afficher(Evenement e) {
        setTitle(e.titre);
        texteTitre.setText(e.titre);
        Format.badge(badgeStatut, e.statut, e.statut);
        texteDescription.setText(e.description);
        texteDates.setText(getString(R.string.detail_dates, Format.date(e.dateDebut), Format.date(e.dateFin)));
        texteLieu.setText(getString(R.string.detail_lieu, e.lieu));
        texteCategorie.setText(getString(R.string.detail_categorie, e.categorie));
        texteOrganisateur.setText(getString(R.string.detail_organisateur, e.organisateur));

        if (e.placesRestantes <= 0) {
            textePlaces.setText(R.string.complet);
        } else {
            textePlaces.setText(getString(R.string.detail_places, e.placesRestantes, e.capacite));
        }

        // Desactive si complet, annule/termine ou deja commence (confort : le serveur verifie aussi)
        boolean possible = e.placesRestantes > 0 && "PUBLIE".equals(e.statut) && !Format.estPasse(e.dateDebut);
        btnInscrire.setEnabled(possible);
        btnInscrire.setText(e.placesRestantes <= 0 ? getString(R.string.complet) : getString(R.string.btn_m_inscrire));
    }

    private void sInscrire() {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(this).sInscrire(evenementId).enqueue(new ApiCallback<Inscription>(this) {
            @Override
            public void onSucces(Inscription i) {
                Toast.makeText(DetailActivity.this, R.string.demande_envoyee, Toast.LENGTH_LONG).show();
                charger();
            }
            // En cas de doublon, le serveur repond 409 et ApiCallback affiche son message :
            // "Vous etes deja inscrit a cet evenement"

            @Override
            public void onFin() {
                chargement.setVisibility(View.GONE);
            }
        });
    }
}
