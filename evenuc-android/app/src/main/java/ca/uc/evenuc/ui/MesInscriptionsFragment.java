package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.model.Inscription;
import ca.uc.evenuc.model.StatutRequest;
import java.util.List;

/** Onglet ETUDIANT "Mes inscriptions" : statut colore + bouton Annuler. */
public class MesInscriptionsFragment extends Fragment {

    private ProgressBar chargement;
    private TextView texteVide;
    private InscriptionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_liste, container, false);
        chargement = vue.findViewById(R.id.chargement);
        texteVide = vue.findViewById(R.id.texteVide);

        RecyclerView liste = vue.findViewById(R.id.liste);
        liste.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new InscriptionAdapter(false, new InscriptionAdapter.Ecouteur() {
            @Override
            public void onAction(Inscription inscription, String nouveauStatut) {
                confirmerAnnulation(inscription);
            }

            @Override
            public void onClic(Inscription inscription) {
                Intent intent = new Intent(requireContext(), DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_ID, inscription.evenement.id);
                startActivity(intent);
            }
        });
        liste.setAdapter(adapter);
        return vue;
    }

    @Override
    public void onResume() {
        super.onResume();
        charger();
    }

    private void charger() {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(requireContext()).mesInscriptions().enqueue(new ApiCallback<List<Inscription>>(requireContext()) {
            @Override
            public void onSucces(List<Inscription> reponse) {
                if (!isAdded()) return;
                adapter.setInscriptions(reponse);
                texteVide.setVisibility(reponse == null || reponse.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFin() {
                if (isAdded()) chargement.setVisibility(View.GONE);
            }
        });
    }

    private void confirmerAnnulation(Inscription inscription) {
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirmer_annulation_inscription)
                .setPositiveButton(R.string.oui, (d, w) -> annuler(inscription))
                .setNegativeButton(R.string.non, null)
                .show();
    }

    private void annuler(Inscription inscription) {
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(requireContext())
                .changerStatut(inscription.id, new StatutRequest("ANNULEE"))
                .enqueue(new ApiCallback<Inscription>(requireContext()) {
                    @Override
                    public void onSucces(Inscription reponse) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.statut_modifie, Toast.LENGTH_SHORT).show();
                        charger();
                    }

                    @Override
                    public void onFin() {
                        if (isAdded()) chargement.setVisibility(View.GONE);
                    }
                });
    }
}
