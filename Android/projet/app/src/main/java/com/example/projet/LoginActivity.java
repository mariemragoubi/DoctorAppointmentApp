
package com.example.projet;

import android.content.Intent;
import android.content.SharedPreferences;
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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    EditText loginUser, loginPass;
    Button btnLogin, txtGoToRegister;

    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    private static final String LOGIN_URL =
            "http://10.0.2.2/reservation_api/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginactivity);

        loginUser = findViewById(R.id.loginUser);
        loginPass = findViewById(R.id.loginPass);
        btnLogin = findViewById(R.id.btnLogin);
        txtGoToRegister = findViewById(R.id.txtGoToRegister);

        btnLogin.setOnClickListener(v -> login());

        txtGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
        });
    }

    private void login() {

        String email = loginUser.getText().toString().trim();
        String password = loginPass.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez remplir tous les champs",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Connexion...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(LOGIN_URL);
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
                        "email=" + URLEncoder.encode(email, "UTF-8") +
                                "&password=" + URLEncoder.encode(password, "UTF-8");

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

                if (success) {

                    JSONObject user = json.getJSONObject("user");

                    int userId = user.getInt("id");
                    String username = user.optString("username");
                    String userEmail = user.optString("email");

                    SharedPreferences preferences =
                            getSharedPreferences(
                                    "UserSession",
                                    MODE_PRIVATE
                            );

                    preferences.edit()
                            .putInt("user_id", userId)
                            .putString("username", username)
                            .putString("email", userEmail)
                            .apply();

                    handler.post(() -> {

                        Toast.makeText(
                                LoginActivity.this,
                                "Bienvenue chez MediCare !",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(
                                LoginActivity.this,
                                HomeActivity.class
                        );

                        startActivity(intent);
                        finish();
                    });

                } else {

                    String message = json.optString(
                            "message",
                            "Email ou mot de passe incorrect"
                    );

                    handler.post(() -> {
                        Toast.makeText(
                                LoginActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();

                        btnLogin.setEnabled(true);
                        btnLogin.setText("Se connecter");
                    });
                }

            } catch (Exception e) {

                handler.post(() -> {
                    Toast.makeText(
                            LoginActivity.this,
                            "Erreur de connexion au serveur",
                            Toast.LENGTH_LONG
                    ).show();

                    btnLogin.setEnabled(true);
                    btnLogin.setText("Se connecter");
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
