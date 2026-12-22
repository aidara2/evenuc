package ca.uc.evenuc.util;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Petites fonctions d'affichage (dates et couleurs des statuts). */
public final class Format {

    private static final SimpleDateFormat ISO =
            new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);

    private Format() { }

    /** "2026-12-18T13:00:00" -> "18/12/2026 13:00" */
    public static String date(String iso) {
        if (iso == null || iso.length() < 16) return "";
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4)
                + " " + iso.substring(11, 16);
    }

    /** Calendar -> "2026-12-18T13:00:00" (format attendu par l'API). */
    public static String versIso(Calendar cal) {
        return ISO.format(cal.getTime());
    }

    /** "2026-12-18T13:00:00" -> Calendar (null si le texte est invalide). */
    public static Calendar depuisIso(String iso) {
        try {
            Date d = ISO.parse(iso.substring(0, 19));
            Calendar cal = Calendar.getInstance();
            cal.setTime(d);
            return cal;
        } catch (Exception e) {
            return null;
        }
    }

    /** Vrai si la date est deja passee (l'evenement est commence). */
    public static boolean estPasse(String iso) {
        if (iso == null || iso.length() < 19) return false;
        String maintenant = ISO.format(new Date());
        return iso.substring(0, 19).compareTo(maintenant) <= 0;
    }

    /** Couleur associee a chaque statut. */
    public static int couleur(String statut) {
        if (statut == null) return Color.GRAY;
        switch (statut) {
            case "EN_ATTENTE": return Color.parseColor("#F57C00"); // orange
            case "CONFIRMEE":
            case "PUBLIE":     return Color.parseColor("#2E7D32"); // vert
            case "REFUSEE":
            case "COMPLET":    return Color.parseColor("#C62828"); // rouge
            case "PRESENT":    return Color.parseColor("#1565C0"); // bleu
            case "ABSENT":     return Color.parseColor("#6D4C41"); // brun
            case "TERMINE":    return Color.parseColor("#455A64"); // gris-bleu
            default:           return Color.parseColor("#757575"); // gris (ANNULEE, ANNULE)
        }
    }

    /** Affiche un badge colore. */
    public static void badge(TextView vue, String texte, String statutPourCouleur) {
        vue.setText(texte);
        vue.setBackgroundTintList(ColorStateList.valueOf(couleur(statutPourCouleur)));
    }
}
