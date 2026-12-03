
package com.example.projet;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    Button btnBookDoctor1, btnBookDoctor2;
    Button btnBookDoctor3, btnBookDoctor4;
    Button btnHomeAppointments;

    EditText etSearchDoctor;

    LinearLayout cardAhmed, cardSara;
    LinearLayout cardDorra, cardMahdi;

    TextView txtNoResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Recherche
        etSearchDoctor = findViewById(R.id.etSearchDoctor);

        // Cartes des médecins
        cardAhmed = findViewById(R.id.cardAhmed);
        cardSara = findViewById(R.id.cardSara);
        cardDorra = findViewById(R.id.cardDorra);
        cardMahdi = findViewById(R.id.cardMahdi);

        txtNoResults = findViewById(R.id.txtNoResults);

        // Boutons
        btnBookDoctor1 = findViewById(R.id.btnBookDoctor1);
        btnBookDoctor2 = findViewById(R.id.btnBookDoctor2);
        btnBookDoctor3 = findViewById(R.id.btnBookDoctor3);
        btnBookDoctor4 = findViewById(R.id.btnBookDoctor4);

        btnHomeAppointments = findViewById(R.id.btnHomeAppointments);

        // Réservation des médecins
        btnBookDoctor1.setOnClickListener(v ->
                openReservation("Dr. Ahmed Ben Ali"));

        btnBookDoctor2.setOnClickListener(v ->
                openReservation("Dr. Sara Maarouf"));

        btnBookDoctor3.setOnClickListener(v ->
                openReservation("Dr. Dorra Mrad"));

        btnBookDoctor4.setOnClickListener(v ->
                openReservation("Dr. Mahdi Raboudi"));

        // Mes rendez-vous
        btnHomeAppointments.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    MesReservationsActivity.class
            );
            startActivity(intent);
        });

        // Recherche dynamique
        etSearchDoctor.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                rechercherMedecin(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void rechercherMedecin(String recherche) {

        String texte = recherche.toLowerCase(Locale.ROOT).trim();

        boolean afficherAhmed =
                "dr. ahmed ben ali cardiologue".contains(texte)
                        || ("ahmed cardiologue").contains(texte);

        boolean afficherSara =
                "dr. sara maarouf pediatre".contains(texte)
                        || ("sara pediatre").contains(texte);

        boolean afficherDorra =
                "dr. dorra mrad orthoptiste".contains(texte)
                        || ("dorra orthoptiste").contains(texte);

        boolean afficherMahdi =
                "dr. mahdi raboudi medecin generaliste".contains(texte)
                        || ("mahdi generaliste").contains(texte);

        if (texte.isEmpty()) {
            afficherAhmed = true;
            afficherSara = true;
            afficherDorra = true;
            afficherMahdi = true;
        }

        cardAhmed.setVisibility(
                afficherAhmed ? LinearLayout.VISIBLE : LinearLayout.GONE);

        cardSara.setVisibility(
                afficherSara ? LinearLayout.VISIBLE : LinearLayout.GONE);

        cardDorra.setVisibility(
                afficherDorra ? LinearLayout.VISIBLE : LinearLayout.GONE);

        cardMahdi.setVisibility(
                afficherMahdi ? LinearLayout.VISIBLE : LinearLayout.GONE);

        boolean aucunResultat =
                !afficherAhmed && !afficherSara
                        && !afficherDorra && !afficherMahdi;

        txtNoResults.setVisibility(
                aucunResultat ? TextView.VISIBLE : TextView.GONE);
    }

    private void openReservation(String doctorName) {

        Intent intent = new Intent(
                HomeActivity.this,
                ReservationActivity.class
        );

        intent.putExtra("doctor_name", doctorName);
        startActivity(intent);
    }
}
