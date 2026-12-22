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
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.ApiCallback;
import ca.uc.evenuc.api.ApiClient;
import ca.uc.evenuc.api.SessionManager;
import ca.uc.evenuc.model.Utilisateur;

/** Onglet "Profil" : nom, courriel, role + deconnexion (efface le jeton). */
public class ProfilFragment extends Fragment {

    private TextView texteNom, texteCourriel, texteRole;
    private ProgressBar chargement;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vue = inflater.inflate(R.layout.fragment_profil, container, false);
        texteNom = vue.findViewById(R.id.texteNom);
        texteCourriel = vue.findViewById(R.id.texteCourriel);
        texteRole = vue.findViewById(R.id.texteRole);
        chargement = vue.findViewById(R.id.chargement);

        vue.findViewById(R.id.btnDeconnexion).setOnClickListener(v -> {
            new SessionManager(requireContext()).deconnecter();
            Intent intent = new Intent(requireContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        return vue;
    }

    @Override
    public void onResume() {
        super.onResume();
        chargement.setVisibility(View.VISIBLE);
        ApiClient.get(requireContext()).moi().enqueue(new ApiCallback<Utilisateur>(requireContext()) {
            @Override
            public void onSucces(Utilisateur u) {
                if (!isAdded() || u == null) return;
                texteNom.setText(getString(R.string.profil_nom, u.nom));
                texteCourriel.setText(getString(R.string.profil_courriel, u.courriel));
                texteRole.setText(getString(R.string.profil_role, u.role));
            }

            @Override
            public void onFin() {
                if (isAdded()) chargement.setVisibility(View.GONE);
            }
        });
    }
}
