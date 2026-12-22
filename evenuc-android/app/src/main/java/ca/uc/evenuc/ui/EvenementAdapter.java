package ca.uc.evenuc.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import ca.uc.evenuc.R;
import ca.uc.evenuc.model.Evenement;
import ca.uc.evenuc.util.Format;
import java.util.ArrayList;
import java.util.List;

/**
 * Affiche une liste d'evenements (cartes).
 * modeOrganisateur = true : badge du statut + "28 / 40 confirmes".
 * modeOrganisateur = false : badge des places restantes ou "COMPLET".
 */
public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.Vue> {

    public interface OnClic {
        void onClic(Evenement evenement);
    }

    private final List<Evenement> evenements = new ArrayList<>();
    private final boolean modeOrganisateur;
    private final OnClic onClic;

    public EvenementAdapter(boolean modeOrganisateur, OnClic onClic) {
        this.modeOrganisateur = modeOrganisateur;
        this.onClic = onClic;
    }

    public void setEvenements(List<Evenement> nouveaux) {
        evenements.clear();
        if (nouveaux != null) evenements.addAll(nouveaux);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evenement, parent, false);
        return new Vue(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue h, int position) {
        Evenement e = evenements.get(position);
        h.titre.setText(e.titre);
        h.date.setText(Format.date(e.dateDebut));
        h.lieu.setText(e.lieu + " · " + e.categorie);

        if (modeOrganisateur) {
            Format.badge(h.badge, e.statut, e.statut);
            h.confirmes.setVisibility(View.VISIBLE);
            h.confirmes.setText(h.itemView.getContext()
                    .getString(R.string.confirmes_sur_capacite, e.nbConfirmes, e.capacite));
        } else {
            h.confirmes.setVisibility(View.GONE);
            if (e.placesRestantes <= 0) {
                Format.badge(h.badge, h.itemView.getContext().getString(R.string.complet), "COMPLET");
            } else {
                Format.badge(h.badge, h.itemView.getContext()
                        .getString(R.string.places_restantes, e.placesRestantes), "PUBLIE");
            }
        }
        h.itemView.setOnClickListener(v -> onClic.onClic(e));
    }

    @Override
    public int getItemCount() {
        return evenements.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final TextView titre, date, lieu, badge, confirmes;

        Vue(View v) {
            super(v);
            titre = v.findViewById(R.id.texteTitre);
            date = v.findViewById(R.id.texteDate);
            lieu = v.findViewById(R.id.texteLieu);
            badge = v.findViewById(R.id.badge);
            confirmes = v.findViewById(R.id.texteConfirmes);
        }
    }
}
