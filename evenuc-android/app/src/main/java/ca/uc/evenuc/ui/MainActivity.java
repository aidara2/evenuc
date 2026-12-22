package ca.uc.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import ca.uc.evenuc.R;
import ca.uc.evenuc.api.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Ecran principal avec les onglets du bas. Les onglets changent selon le role :
 *  - Visiteur     : Evenements · Connexion
 *  - ETUDIANT     : Evenements · Mes inscriptions · Profil
 *  - ORGANISATEUR : Mes evenements · Creer · Profil
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SessionManager session = new SessionManager(this);
        BottomNavigationView navigation = findViewById(R.id.navigation);

        int premierOnglet;
        if (session.estOrganisateur()) {
            navigation.inflateMenu(R.menu.menu_organisateur);
            premierOnglet = R.id.nav_mes_evenements;
        } else if (session.estEtudiant()) {
            navigation.inflateMenu(R.menu.menu_etudiant);
            premierOnglet = R.id.nav_evenements;
        } else {
            navigation.inflateMenu(R.menu.menu_visiteur);
            premierOnglet = R.id.nav_evenements;
        }

        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_evenements) {
                afficher(new EvenementsFragment());
            } else if (id == R.id.nav_mes_inscriptions) {
                afficher(new MesInscriptionsFragment());
            } else if (id == R.id.nav_mes_evenements) {
                afficher(new MesEvenementsFragment());
            } else if (id == R.id.nav_profil) {
                afficher(new ProfilFragment());
            } else if (id == R.id.nav_connexion) {
                startActivity(new Intent(this, LoginActivity.class));
                return false; // on reste sur l'onglet actuel
            } else if (id == R.id.nav_creer) {
                startActivity(new Intent(this, EvenementFormActivity.class));
                return false;
            }
            setTitle(item.getTitle());
            return true;
        });

        if (savedInstanceState == null) {
            navigation.setSelectedItemId(premierOnglet);
        }
    }

    private void afficher(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.conteneur, fragment)
                .commit();
    }
}
