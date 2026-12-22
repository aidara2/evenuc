package ca.uc.evenuc.api;

import android.content.Context;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Cree une seule instance de Retrofit pour toute l'application. */
public final class ApiClient {

    /** 10.0.2.2 = l'ordinateur, vu depuis l'emulateur Android. */
    public static final String BASE_URL = "http://10.0.2.2:8080/";

    private static ApiService service;

    private ApiClient() { }

    public static synchronized ApiService get(Context context) {
        if (service == null) {
            SessionManager session = new SessionManager(context);

            // Ajoute automatiquement "Authorization: Bearer <jeton>" a chaque requete
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request.Builder requete = chain.request().newBuilder();
                        String token = session.getToken();
                        if (token != null) {
                            requete.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(requete.build());
                    })
                    .build();

            service = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return service;
    }
}
