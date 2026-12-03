
package com.example.projet;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReservationActivity extends AppCompatActivity {

    EditText etName, etPersons;
    Button btnDate, btnTime, btnConfirm, btnMesReservations;
    TextView txtDoctorName;

    String selectedDate = "";
    String selectedTime = "";

    int userId;

    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    private static final String RESERVE_URL =
            "http://10.0.2.2/reservation_api/reserve.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        etName = findViewById(R.id.etName);
        etPersons = findViewById(R.id.etPersons);

        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnMesReservations = findViewById(R.id.btnMesReservations);

        txtDoctorName = findViewById(R.id.txtDoctorName);

        // Médecin sélectionné depuis HomeActivity
        String doctorName = getIntent().getStringExtra("doctor_name");

        if (doctorName != null && !doctorName.isEmpty()) {
            txtDoctorName.setText("Médecin : " + doctorName);
        } else {
            txtDoctorName.setText("Médecin : Non sélectionné");
        }

        // Récupération de la session utilisateur
        SharedPreferences preferences =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        userId = preferences.getInt("user_id", -1);

        if (userId <= 0) {
            Toast.makeText(
                    this,
                    "Veuillez vous connecter à nouveau",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        btnDate.setOnClickListener(v -> chooseDate());

        btnTime.setOnClickListener(v -> chooseTime());

        btnConfirm.setOnClickListener(v -> confirmReservation());

        btnMesReservations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ReservationActivity.this,
                    MesReservationsActivity.class
            );
            startActivity(intent);
        });
    }

    // Choisir une date
    private void chooseDate() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    selectedDate = String.format(
                            java.util.Locale.US,
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    String displayDate = String.format(
                            java.util.Locale.FRANCE,
                            "%02d/%02d/%04d",
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear
                    );

                    btnDate.setText(displayDate);

                },
                year,
                month,
                day
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        dialog.show();
    }

    // Choisir une heure
    private void chooseTime() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    selectedTime = String.format(
                            java.util.Locale.US,
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    btnTime.setText(selectedTime);
                },
                hour,
                minute,
                true
        );

        dialog.show();
    }

    // Vérifier et confirmer le rendez-vous
    private void confirmReservation() {

        String name = etName.getText().toString().trim();
        String personsText = etPersons.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Entrez votre nom");
            return;
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(
                    this,
                    "Choisissez une date",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (selectedTime.isEmpty()) {
            Toast.makeText(
                    this,
                    "Choisissez une heure",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (personsText.isEmpty()) {
            etPersons.setError("Entrez le nombre de personnes");
            return;
        }

        int persons;

        try {
            persons = Integer.parseInt(personsText);

            if (persons <= 0) {
                etPersons.setError("Nombre invalide");
                return;
            }

        } catch (NumberFormatException e) {
            etPersons.setError("Nombre invalide");
            return;
        }

        sendReservation(persons);
    }

    // Envoyer la réservation au serveur PHP
    private void sendReservation(int persons) {

        btnConfirm.setEnabled(false);
        btnConfirm.setText("Enregistrement...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(RESERVE_URL);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                );

                String data =
                        "user_id=" + userId +
                                "&reservation_date=" +
                                URLEncoder.encode(selectedDate, "UTF-8") +
                                "&reservation_time=" +
                                URLEncoder.encode(selectedTime, "UTF-8") +
                                "&persons=" + persons;

                OutputStream output = connection.getOutputStream();

                output.write(data.getBytes("UTF-8"));
                output.flush();
                output.close();

                int responseCode = connection.getResponseCode();

                InputStream input;

                if (responseCode >= 200 && responseCode < 300) {
                    input = connection.getInputStream();
                } else {
                    input = connection.getErrorStream();
                }

                if (input == null) {
                    throw new Exception("Réponse serveur indisponible");
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(input, "UTF-8")
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject json = new JSONObject(response.toString());

                boolean success = json.optBoolean("success", false);

                String message = json.optString(
                        "message",
                        success
                                ? "Rendez-vous enregistré"
                                : "Erreur lors de la réservation"
                );

                handler.post(() -> {

                    Toast.makeText(
                            ReservationActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();

                    if (success) {
                        btnConfirm.setText("Rendez-vous enregistré");

                        btnConfirm.setEnabled(false);
                    } else {
                        btnConfirm.setEnabled(true);
                        btnConfirm.setText("Confirmer le rendez-vous");
                    }
                });

            } catch (Exception e) {

                handler.post(() -> {

                    Toast.makeText(
                            ReservationActivity.this,
                            "Erreur de connexion au serveur",
                            Toast.LENGTH_LONG
                    ).show();

                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("Confirmer le rendez-vous");
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
