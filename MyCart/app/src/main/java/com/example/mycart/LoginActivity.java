package com.example.mycart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnRegister, btnAdminLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        // ✅ Cek auto-login hanya jika ada session tersimpan
        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        int savedUserId = prefs.getInt("user_id", -1);
        String savedRole = prefs.getString("role", "");
        String savedName = prefs.getString("user_name", "");

        if (savedUserId != -1 && !TextUtils.isEmpty(savedRole)) {
            // Auto login
            if ("admin".equals(savedRole)) {
                Intent i = new Intent(this, AdminDashboardActivity.class);
                i.putExtra("admin_name", savedName);
                startActivity(i);
            } else {
                Intent i = new Intent(this, MainActivity.class);
                i.putExtra("user_name", savedName);
                startActivity(i);
            }
            finish();
            return;
        }

        // Tombol login user
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show();
            } else {
                new Thread(() -> loginUser(email, password, false)).start();
            }
        });

        // Tombol register
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        // Tombol login admin
        btnAdminLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this, "Email dan password admin wajib diisi", Toast.LENGTH_SHORT).show();
            } else {
                new Thread(() -> loginUser(email, password, true)).start();
            }
        });
    }

    private void loginUser(String email, String password, boolean forceAdmin) {
        try {
            URL url = new URL("http://10.0.2.2/mycart/login.php");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);

            String data = "email=" + URLEncoder.encode(email, "UTF-8") +
                    "&password=" + URLEncoder.encode(password, "UTF-8");

            OutputStream os = conn.getOutputStream();
            os.write(data.getBytes());
            os.flush();
            os.close();

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            runOnUiThread(() -> {
                try {
                    JSONObject json = new JSONObject(response.toString());
                    if ("success".equals(json.getString("status"))) {
                        String role = json.optString("role", "user");
                        String name = json.optString("name", "User");
                        int userId = json.getInt("id");

                        // Jika user pakai tombol admin tapi role bukan admin
                        if (forceAdmin && !"admin".equals(role)) {
                            Toast.makeText(LoginActivity.this, "Akun ini bukan admin!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // ✅ Simpan session
                        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putInt("user_id", userId);
                        editor.putString("user_name", name);
                        editor.putString("role", role);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Login berhasil: " + name, Toast.LENGTH_SHORT).show();

                        // Redirect sesuai role
                        if ("admin".equals(role)) {
                            Intent i = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                            i.putExtra("admin_name", name);
                            startActivity(i);
                        } else {
                            Intent i = new Intent(LoginActivity.this, MainActivity.class);
                            i.putExtra("user_name", name);
                            startActivity(i);
                        }
                        finish();

                    } else {
                        Toast.makeText(LoginActivity.this, json.optString("message", "Login gagal"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(LoginActivity.this, "Response error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            runOnUiThread(() ->
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
            );
        }
    }
}