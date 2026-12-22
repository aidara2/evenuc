package ca.uc.evenuc.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import ca.uc.evenuc.R;
import ca.uc.evenuc.model.Inscription;
import ca.uc.evenuc.util.Format;
import java.util.ArrayList;
import java.util.List;

/**
 * Liste d'inscriptions, dans deux modes :
 *  - ETUDIANT ("Mes inscriptions") : evenement + bouton Annuler si permis
 *  - ORGANISATEUR ("Gestion des inscrits") : etudiant + Confirmer/Refuser ou Present/Absent
 */
public class InscriptionAdapter extends RecyclerView.Adapter<InscriptionAdapter.Vue> {

    public interface Ecouteur {
        /** L'utilisateur veut passer l'inscription au statut "nouveauStatut". */
        void onAction(Inscription inscription, String nouveauStatut);

        /** Clic sur la carte. */
        void onClic(Inscription inscription);
    }

    private final List<Inscription> inscriptions = new ArrayList<>();
    private final boolean modeOrganisateur;
    private final Ecouteur ecouteur;

    public InscriptionAdapter(boolean modeOrganisateur, Ecouteur ecouteur) {
        this.modeOrganisateur = modeOrganisateur;
        this.ecouteur = ecouteur;
    }

    public void setInscriptions(List<Inscription> nouvelles) {
        inscriptions.clear();
        if (nouvelles != null) inscriptions.addAll(nouvelles);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inscription, parent, false);
        return new Vue(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue h, int position) {
        Inscription i = inscriptions.get(position);
        Context c = h.itemView.getContext();
        Format.badge(h.badge, i.statut, i.statut);
        h.btn1.setVisibility(View.GONE);
        h.btn2.setVisibility(View.GONE);

        if (modeOrganisateur) {
            h.titre.setText(i.etudiantNom);
            h.sousTitre.setText(i.etudiantCourriel);

            if ("EN_ATTENTE".equals(i.statut)) {
                afficherBouton(h.btn1, c.getString(R.string.btn_confirmer), i, "CONFIRMEE");
                afficherBouton(h.btn2, c.getString(R.string.btn_refuser), i, "REFUSEE");
            } else if ("CONFIRMEE".equals(i.statut)) {
                afficherBouton(h.btn1, c.getString(R.string.btn_present), i, "PRESENT");
                afficherBouton(h.btn2, c.getString(R.string.btn_absent), i, "ABSENT");
            }
        } else {
            h.titre.setText(i.evenement.titre);
            h.sousTitre.setText(Format.date(i.evenement.dateDebut) + " · " + i.evenement.lieu);

            // Annuler permis : EN_ATTENTE ou CONFIRMEE, et evenement pas commence
            boolean actif = "EN_ATTENTE".equals(i.statut) || "CONFIRMEE".equals(i.statut);
            boolean pasCommence = !Format.estPasse(i.evenement.dateDebut);
            boolean publie = "PUBLIE".equals(i.evenement.statut);
            if (actif && pasCommence && publie) {
                afficherBouton(h.btn1, c.getString(R.string.btn_annuler), i, "ANNULEE");
            }
        }
        h.itemView.setOnClickListener(v -> ecouteur.onClic(i));
    }

    private void afficherBouton(Button bouton, String texte, Inscription i, String statut) {
        bouton.setVisibility(View.VISIBLE);
        bouton.setText(texte);
        bouton.setOnClickListener(v -> ecouteur.onAction(i, statut));
    }

    @Override
    public int getItemCount() {
        return inscriptions.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final TextView titre, sousTitre, badge;
        final Button btn1, btn2;

        Vue(View v) {
            super(v);
            titre = v.findViewById(R.id.texteTitre);
            sousTitre = v.findViewById(R.id.texteSousTitre);
            badge = v.findViewById(R.id.badge);
            btn1 = v.findViewById(R.id.btnAction1);
            btn2 = v.findViewById(R.id.btnAction2);
        }
    }
}
