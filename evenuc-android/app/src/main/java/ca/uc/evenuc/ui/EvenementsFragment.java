package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.model.Categorie;
import ca.uc.evenuc.model.Evenement;
import java.util.ArrayList;
import java.util.List;

/** Onglet "Evenements" : liste publique, filtre par categorie (Spinner) et recherche. */
public class EvenementsFragment extends Fragment {

    private Spinner spinnerCategorie;
    private EditText champRecherche;
    private ProgressBar chargement;
    private TextView texteVide;
    private EvenementAdapter adapter;
    private final List<Categorie> categories = new ArrayList<>();
    private ArrayAdapter<Categorie> adapterCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_evenements, container, false);

        spinnerCategorie = vue.findViewById(R.id.spinnerCategorie);
        champRecherche = vue.findViewById(R.id.champRecherche);
        chargement = vue.findViewById(R.id.chargement);
        texteVide = vue.findViewById(R.id.texteVide);

        // Liste des evenements : un clic ouvre le detail (Intent avec l'id en extra)
        RecyclerView liste = vue.findViewById(R.id.liste);
        liste.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new EvenementAdapter(false, evenement -> {
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ID, evenement.id);
            startActivity(intent);
        });
        liste.setAdapter(adapter);

        // Spinner des categories (premier choix = toutes)
        categories.add(new Categorie(null, getString(R.string.toutes_categories)));
        adapterCategories = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategorie.setAdapter(adapterCategories);
        spinnerCategorie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                charger();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Recherche : bouton OK ou touche "rechercher" du clavier
        vue.findViewById(R.id.btnRechercher).setOnClickListener(v -> charger());
        champRecherche.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                charger();
                return true;
            }
            return false;
        });

        chargerCategories();
        return vue;
    }

    /** Rafraichir la liste a chaque retour sur l'ecran (cycle de vie). */
    @Override
    public void onResume() {
        super.onResume();
        charger();
    }

    private void chargerCategories() {
        ApiClient.get(requireContext()).categories().enqueue(new ApiCallback<List<Categorie>>(requireContext()) {
            @Override
            public void onSucces(List<Categorie> reponse) {
                if (!isAdded() || reponse == null) return;
                categories.addAll(reponse);
                adapterCategories.notifyDataSetChanged();
            }
        });
    }

    private void charger() {
        if (!isAdded()) return;
        Categorie choisie = (Categorie) spinnerCategorie.getSelectedItem();
        Long idCategorie = (choisie == null) ? null : choisie.id;
        String recherche = champRecherche.getText().toString().trim();

        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(requireContext())
                .evenements(idCategorie, recherche.isEmpty() ? null : recherche)
                .enqueue(new ApiCallback<List<Evenement>>(requireContext()) {
                    @Override
                    public void onSucces(List<Evenement> reponse) {
                        if (!isAdded()) return;
                        adapter.setEvenements(reponse);
                        texteVide.setVisibility(reponse == null || reponse.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onFin() {
                        if (isAdded()) chargement.setVisibility(View.GONE);
                    }
                });
    }
}
