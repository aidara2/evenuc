package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.model.Evenement;
import ca.uc.evenuc.model.Inscription;
import ca.uc.evenuc.model.StatutRequest;
import java.util.List;

/** ORGANISATEUR : en-tete "28 / 40" + liste des inscrits avec Confirmer/Refuser/Present/Absent. */
public class GestionInscritsActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "evenement_id";

    private long evenementId;
    private TextView texteTitre, texteRemplissage, texteVide;
    private Button btnModifier;
    private ProgressBar chargement;
    private InscriptionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_inscrits);
        setTitle(R.string.titre_gestion);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        evenementId = getIntent().getLongExtra(EXTRA_ID, -1);
        texteTitre = findViewById(R.id.texteTitre);
        texteRemplissage = findViewById(R.id.texteRemplissage);
        texteVide = findViewById(R.id.texteVide);
        btnModifier = findViewById(R.id.btnModifier);
        chargement = findViewById(R.id.chargement);

        btnModifier.setOnClickListener(v -> {
            Intent intent = new Intent(this, EvenementFormActivity.class);
            intent.putExtra(EvenementFormActivity.EXTRA_ID, evenementId);
            startActivity(intent);
        });

        RecyclerView liste = findViewById(R.id.liste);
        liste.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InscriptionAdapter(true, new InscriptionAdapter.Ecouteur() {
            @Override
            public void onAction(Inscription inscription, String nouveauStatut) {
                changerStatut(inscription, nouveauStatut);
            }

            @Override
            public void onClic(Inscription inscription) { }
        });
        liste.setAdapter(adapter);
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
        // 1) L'evenement, pour l'en-tete "28 / 40"
        ApiClient.get(this).evenement(evenementId).enqueue(new ApiCallback<Evenement>(this) {
            @Override
            public void onSucces(Evenement e) {
                texteTitre.setText(e.titre);
                texteRemplissage.setText(getString(R.string.remplissage, e.nbConfirmes, e.capacite));
                btnModifier.setVisibility("PUBLIE".equals(e.statut) ? View.VISIBLE : View.GONE);
            }
        });

        // 2) La liste des inscrits
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(this).inscrits(evenementId).enqueue(new ApiCallback<List<Inscription>>(this) {
            @Override
            public void onSucces(List<Inscription> reponse) {
                adapter.setInscriptions(reponse);
                texteVide.setVisibility(reponse == null || reponse.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFin() {
                chargement.setVisibility(View.GONE);
            }
        });
    }

    private void changerStatut(Inscription inscription, String nouveauStatut) {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(this).changerStatut(inscription.id, new StatutRequest(nouveauStatut))
                .enqueue(new ApiCallback<Inscription>(this) {
                    @Override
                    public void onSucces(Inscription i) {
                        Toast.makeText(GestionInscritsActivity.this, R.string.statut_modifie, Toast.LENGTH_SHORT).show();
                        charger();
                    }
                    // Si la salle est pleine : 409 (R1) et le message du serveur est affiche

                    @Override
                    public void onFin() {
                        chargement.setVisibility(View.GONE);
                    }
                });
    }
}
