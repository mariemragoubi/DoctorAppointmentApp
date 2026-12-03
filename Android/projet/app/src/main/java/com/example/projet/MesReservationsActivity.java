
package com.example.projet;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MesReservationsActivity extends AppCompatActivity {

    TextView txtReservations;

    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_reservations);

        txtReservations = findViewById(R.id.txtReservations);

        int userId = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getInt("user_id", -1);

        if (userId <= 0) {
            Toast.makeText(this, "Veuillez vous connecter", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        chargerReservations(userId);
    }

    private void chargerReservations(int userId) {

        executor.execute(() -> {

            String result = "";

            try {
                URL url = new URL(
                        "http://10.0.2.2/reservation_api/my_reservations.php"
                );

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestProperty(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                );

                String data = "user_id=" +
                        URLEncoder.encode(String.valueOf(userId), "UTF-8");

                OutputStream os = connection.getOutputStream();
                os.write(data.getBytes(StandardCharsets.UTF_8));
                os.flush();
                os.close();

                InputStream input = connection.getResponseCode() < 400
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(input, StandardCharsets.UTF_8)
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                result = response.toString();

            } catch (Exception e) {
                result = "";
            }

            final String finalResult = result;

            handler.post(() -> afficherReservations(finalResult));
        });
    }

    private void afficherReservations(String result) {

        if (result.isEmpty()) {
            txtReservations.setText(
                    "Impossible de contacter le serveur. Vérifiez votre connexion."
            );
            return;
        }

        try {
            JSONObject json = new JSONObject(result);

            if (!json.optBoolean("success", false)) {
                txtReservations.setText(
                        json.optString("message", "Erreur de chargement.")
                );
                return;
            }

            JSONArray reservations = json.optJSONArray("reservations");

            if (reservations == null || reservations.length() == 0) {
                txtReservations.setText("Vous n'avez aucune réservation.");
                return;
            }

            StringBuilder affichage = new StringBuilder();

            for (int i = 0; i < reservations.length(); i++) {

                JSONObject reservation = reservations.getJSONObject(i);

                String date = reservation.optString("reservation_date");
                String heure = reservation.optString("reservation_time");
                int personnes = reservation.optInt("persons");

                affichage.append("Réservation ")
                        .append(i + 1)
                        .append("\nDate : ").append(date)
                        .append("\nHeure : ").append(heure)
                        .append("\nNombre de personnes : ").append(personnes)
                        .append("\n\n------------------------\n\n");
            }

            txtReservations.setText(affichage.toString());

        } catch (Exception e) {
            txtReservations.setText("Erreur lors de la lecture des réservations.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
