package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.model.Evenement;
import java.util.List;

/** Onglet ORGANISATEUR "Mes evenements" : statut, "28 / 40 confirmes" et bouton +. */
public class MesEvenementsFragment extends Fragment {

    private ProgressBar chargement;
    private TextView texteVide;
    private EvenementAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_mes_evenements, container, false);
        chargement = vue.findViewById(R.id.chargement);
        texteVide = vue.findViewById(R.id.texteVide);

        RecyclerView liste = vue.findViewById(R.id.liste);
        liste.setLayoutManager(new LinearLayoutManager(requireContext()));
        // Clic sur un evenement : gestion des inscrits
        adapter = new EvenementAdapter(true, evenement -> {
            Intent intent = new Intent(requireContext(), GestionInscritsActivity.class);
            intent.putExtra(GestionInscritsActivity.EXTRA_ID, evenement.id);
            startActivity(intent);
        });
        liste.setAdapter(adapter);

        vue.findViewById(R.id.btnAjouter).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EvenementFormActivity.class)));
        return vue;
    }

    @Override
    public void onResume() {
        super.onResume();
        charger();
    }

    private void charger() {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(requireContext()).mesEvenements().enqueue(new ApiCallback<List<Evenement>>(requireContext()) {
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
