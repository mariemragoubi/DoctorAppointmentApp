
package com.example.projet;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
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
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    EditText username, email, password;
    Button btnRegister, btnGoToLogin;

    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    private static final String REGISTER_URL =
            "http://10.0.2.2/reservation_api/register.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        username = findViewById(R.id.username);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);

        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);

        // Aller directement à la page Login
        btnGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
        });

        // Inscription
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String user = username.getText().toString().trim();
        String mail = email.getText().toString().trim();
        String pass = password.getText().toString().trim();

        if (user.isEmpty() || mail.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez remplir tous les champs",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegister.setEnabled(false);

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(REGISTER_URL);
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
                        "username=" + URLEncoder.encode(user, "UTF-8") +
                                "&email=" + URLEncoder.encode(mail, "UTF-8") +
                                "&password=" + URLEncoder.encode(pass, "UTF-8");

                OutputStream output = connection.getOutputStream();
                output.write(data.getBytes(StandardCharsets.UTF_8));
                output.close();

                int responseCode = connection.getResponseCode();

                InputStream input = responseCode >= 200 && responseCode < 300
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

                JSONObject json = new JSONObject(response.toString());

                boolean success = json.getBoolean("success");
                String message = json.getString("message");

                handler.post(() -> {

                    btnRegister.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();

                    if (success) {
                        Intent intent = new Intent(
                                MainActivity.this,
                                LoginActivity.class
                        );
                        startActivity(intent);
                        finish();
                    }
                });

            } catch (Exception e) {

                handler.post(() -> {
                    btnRegister.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            "Erreur serveur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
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
