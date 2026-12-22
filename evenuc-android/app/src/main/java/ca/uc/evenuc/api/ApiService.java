package ca.uc.evenuc.api;

import ca.uc.evenuc.model.Categorie;
import ca.uc.evenuc.model.ConnexionRequest;
import ca.uc.evenuc.model.ConnexionResponse;
import ca.uc.evenuc.model.Evenement;
import ca.uc.evenuc.model.EvenementRequest;
import ca.uc.evenuc.model.Inscription;
import ca.uc.evenuc.model.InscriptionCompteRequest;
import ca.uc.evenuc.model.StatutRequest;
import ca.uc.evenuc.model.Utilisateur;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/** Toutes les routes de l'API (Retrofit genere le code des appels). */
public interface ApiService {

    // ----- Authentification -----
    @POST("api/auth/connexion")
    Call<ConnexionResponse> connexion(@Body ConnexionRequest requete);

    @POST("api/auth/inscription")
    Call<Utilisateur> inscription(@Body InscriptionCompteRequest requete);

    @GET("api/moi")
    Call<Utilisateur> moi();

    // ----- Evenements -----
    @GET("api/categories")
    Call<List<Categorie>> categories();

    /** Un parametre null n'est pas envoye. */
    @GET("api/evenements")
    Call<List<Evenement>> evenements(@Query("categorie") Long categorie, @Query("recherche") String recherche);

    @GET("api/evenements/{id}")
    Call<Evenement> evenement(@Path("id") long id);

    @POST("api/evenements")
    Call<Evenement> creerEvenement(@Body EvenementRequest requete);

    @PUT("api/evenements/{id}")
    Call<Evenement> modifierEvenement(@Path("id") long id, @Body EvenementRequest requete);

    @PATCH("api/evenements/{id}/annuler")
    Call<Evenement> annulerEvenement(@Path("id") long id);

    @GET("api/organisateur/evenements")
    Call<List<Evenement>> mesEvenements();

    // ----- Inscriptions -----
    @GET("api/evenements/{id}/inscriptions")
    Call<List<Inscription>> inscrits(@Path("id") long evenementId);

    @POST("api/evenements/{id}/inscriptions")
    Call<Inscription> sInscrire(@Path("id") long evenementId);

    @GET("api/moi/inscriptions")
    Call<List<Inscription>> mesInscriptions();

    @PATCH("api/inscriptions/{id}/statut")
    Call<Inscription> changerStatut(@Path("id") long inscriptionId, @Body StatutRequest requete);
}
