package ca.uc.evenuc.api;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import ca.uc.evenuc.R;
import ca.uc.evenuc.model.Erreur;
import ca.uc.evenuc.ui.LoginActivity;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback commun a tous les appels :
 *  - succes (2xx)          -> onSucces(...)
 *  - 401 alors qu'on etait connecte -> jeton expire : retour a l'ecran de connexion
 *  - autre erreur HTTP     -> on affiche le "message" envoye par le serveur
 *  - onFailure (panne reseau / API arretee) -> "Impossible de joindre le serveur"
 * Les appels sont faits avec enqueue(), donc JAMAIS sur le thread principal.
 */
public abstract class ApiCallback<T> implements Callback<T> {

    private final Context context;

    protected ApiCallback(Context context) {
        this.context = context;
    }

    /** Appele quand la requete reussit. */
    public abstract void onSucces(T reponse);

    /** Par defaut : on affiche le message. Peut etre redefini. */
    public void onErreur(String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    /** Toujours appele a la fin (ex. : cacher l'indicateur de chargement). */
    public void onFin() { }

    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        onFin();
        if (response.isSuccessful()) {
            onSucces(response.body());
            return;
        }
        SessionManager session = new SessionManager(context);
        if (response.code() == 401 && session.estConnecte()) {
            // Jeton expire ou invalide : on deconnecte et on retourne a la connexion
            session.deconnecter();
            Toast.makeText(context, R.string.session_expiree, Toast.LENGTH_LONG).show();
            Intent intent = new Intent(context, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
            if (context instanceof Activity) {
                ((Activity) context).finish();
            }
            return;
        }
        onErreur(lireMessage(response));
    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        onFin();
        onErreur(context.getString(R.string.erreur_reseau));
    }

    /** Lit le champ "message" du JSON d'erreur {statut, message, horodatage}. */
    private String lireMessage(Response<T> response) {
        try {
            if (response.errorBody() != null) {
                Erreur erreur = new Gson().fromJson(response.errorBody().charStream(), Erreur.class);
                if (erreur != null && erreur.message != null) {
                    return erreur.message;
                }
            }
        } catch (Exception ignore) {
            // corps illisible : on utilise le message generique
        }
        return context.getString(R.string.erreur_serveur, response.code());
    }
}
