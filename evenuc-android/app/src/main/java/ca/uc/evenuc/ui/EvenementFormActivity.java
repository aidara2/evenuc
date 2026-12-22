package ca.uc.evenuc.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.model.Categorie;
import ca.uc.evenuc.model.Evenement;
import ca.uc.evenuc.model.EvenementRequest;
import ca.uc.evenuc.util.Format;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * ORGANISATEUR : creer OU modifier un evenement.
 * Sans extra -> creation (POST). Avec EXTRA_ID -> modification (PUT) + bouton "Annuler l'evenement".
 */
public class EvenementFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "evenement_id";

    private long evenementId = -1;   // -1 = creation
    private EditText champTitre, champDescription, champLieu, champCapacite;
    private Spinner spinnerCategorie;
    private Button btnDateDebut, btnDateFin, btnEnregistrer, btnAnnulerEvenement;
    private ProgressBar chargement;

    private Calendar debut;  // null tant que pas choisi
    private Calendar fin;
    private final List<Categorie> categories = new ArrayList<>();
    private ArrayAdapter<Categorie> adapterCategories;
    private Long categorieAChoisir; // en modification : la categorie actuelle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evenement_form);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        evenementId = getIntent().getLongExtra(EXTRA_ID, -1);
        setTitle(evenementId == -1 ? R.string.titre_creer : R.string.titre_modifier);

        champTitre = findViewById(R.id.champTitre);
        champDescription = findViewById(R.id.champDescription);
        champLieu = findViewById(R.id.champLieu);
        champCapacite = findViewById(R.id.champCapacite);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        btnDateDebut = findViewById(R.id.btnDateDebut);
        btnDateFin = findViewById(R.id.btnDateFin);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnAnnulerEvenement = findViewById(R.id.btnAnnulerEvenement);
        chargement = findViewById(R.id.chargement);

        adapterCategories = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategorie.setAdapter(adapterCategories);

        btnDateDebut.setOnClickListener(v -> choisirDateHeure(true));
        btnDateFin.setOnClickListener(v -> choisirDateHeure(false));
        btnEnregistrer.setOnClickListener(v -> enregistrer());
        btnAnnulerEvenement.setOnClickListener(v -> confirmerAnnulation());

        chargerCategories();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ---------- Chargement ----------

    private void chargerCategories() {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(this).categories().enqueue(new ApiCallback<List<Categorie>>(this) {
            @Override
            public void onSucces(List<Categorie> reponse) {
                if (reponse != null) categories.addAll(reponse);
                adapterCategories.notifyDataSetChanged();
                // En modification, on charge l'evenement APRES les categories
                if (evenementId != -1) chargerEvenement();
            }

            @Override
            public void onFin() {
                chargement.setVisibility(View.GONE);
            }
        });
    }

    private void chargerEvenement() {
        ApiClient.get(this).evenement(evenementId).enqueue(new ApiCallback<Evenement>(this) {
            @Override
            public void onSucces(Evenement e) {
                champTitre.setText(e.titre);
                champDescription.setText(e.description);
                champLieu.setText(e.lieu);
                champCapacite.setText(String.valueOf(e.capacite));
                debut = Format.depuisIso(e.dateDebut);
                fin = Format.depuisIso(e.dateFin);
                majBoutonsDates();
                categorieAChoisir = e.categorieId;
                selectionnerCategorie();
                btnAnnulerEvenement.setVisibility("PUBLIE".equals(e.statut) ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void selectionnerCategorie() {
        if (categorieAChoisir == null) return;
        for (int i = 0; i < categories.size(); i++) {
            if (categorieAChoisir.equals(categories.get(i).id)) {
                spinnerCategorie.setSelection(i);
                return;
            }
        }
    }

    // ---------- Dates : DatePickerDialog puis TimePickerDialog ----------

    private void choisirDateHeure(boolean pourDebut) {
        Calendar actuel = pourDebut ? debut : fin;
        Calendar cal = (actuel != null) ? (Calendar) actuel.clone() : Calendar.getInstance();

        new DatePickerDialog(this, (vue, annee, mois, jour) -> {
            cal.set(annee, mois, jour);
            new TimePickerDialog(this, (vueHeure, heure, minute) -> {
                cal.set(Calendar.HOUR_OF_DAY, heure);
                cal.set(Calendar.MINUTE, minute);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                if (pourDebut) debut = cal; else fin = cal;
                majBoutonsDates();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void majBoutonsDates() {
        if (debut != null) btnDateDebut.setText(getString(R.string.debut_choisi, Format.date(Format.versIso(debut))));
        if (fin != null) btnDateFin.setText(getString(R.string.fin_choisie, Format.date(Format.versIso(fin))));
    }

    // ---------- Validation + enregistrement ----------

    private boolean valider() {
        boolean ok = true;
        if (champTitre.getText().toString().trim().isEmpty()) {
            champTitre.setError(getString(R.string.erreur_champ_vide));
            ok = false;
        }
        if (champLieu.getText().toString().trim().isEmpty()) {
            champLieu.setError(getString(R.string.erreur_champ_vide));
            ok = false;
        }
        int capacite = lireCapacite();
        if (capacite <= 0) {
            champCapacite.setError(getString(R.string.erreur_capacite));
            ok = false;
        }
        if (debut == null || fin == null) {
            Toast.makeText(this, R.string.erreur_dates, Toast.LENGTH_SHORT).show();
            ok = false;
        } else if (!fin.after(debut)) {
            Toast.makeText(this, R.string.erreur_ordre_dates, Toast.LENGTH_SHORT).show();
            ok = false;
        } else if (!debut.after(Calendar.getInstance())) {
            Toast.makeText(this, R.string.erreur_date_passee, Toast.LENGTH_SHORT).show();
            ok = false;
        }
        return ok && spinnerCategorie.getSelectedItem() != null;
    }

    private int lireCapacite() {
        try {
            return Integer.parseInt(champCapacite.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void enregistrer() {
        if (!valider()) return;

        EvenementRequest req = new EvenementRequest();
        req.titre = champTitre.getText().toString().trim();
        req.description = champDescription.getText().toString().trim();
        req.lieu = champLieu.getText().toString().trim();
        req.capacite = lireCapacite();
        req.dateDebut = Format.versIso(debut);
        req.dateFin = Format.versIso(fin);
        req.categorieId = ((Categorie) spinnerCategorie.getSelectedItem()).id;

        chargement.setVisibility(View.VISIBLE);
        btnEnregistrer.setEnabled(false);

        ApiCallback<Evenement> callback = new ApiCallback<Evenement>(this) {
            @Override
            public void onSucces(Evenement e) {
                Toast.makeText(EvenementFormActivity.this, R.string.evenement_enregistre, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFin() {
                chargement.setVisibility(View.GONE);
                btnEnregistrer.setEnabled(true);
            }
        };

        if (evenementId == -1) {
            ApiClient.get(this).creerEvenement(req).enqueue(callback);
        } else {
            ApiClient.get(this).modifierEvenement(evenementId, req).enqueue(callback);
        }
    }

    // ---------- Annulation (R5) ----------

    private void confirmerAnnulation() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirmer_annulation_evenement)
                .setPositiveButton(R.string.oui, (d, w) -> annulerEvenement())
                .setNegativeButton(R.string.non, null)
                .show();
    }

    private void annulerEvenement() {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(this).annulerEvenement(evenementId).enqueue(new ApiCallback<Evenement>(this) {
            @Override
            public void onSucces(Evenement e) {
                Toast.makeText(EvenementFormActivity.this, R.string.evenement_annule, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFin() {
                chargement.setVisibility(View.GONE);
            }
        });
    }
}
