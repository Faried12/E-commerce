package com.example.mycart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnProducts, btnCart, btnCheckout, btnProfile, btnAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Cek dulu apakah user sudah login
        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            // Belum login → arahkan ke LoginActivity
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // ✅ Sudah login → baru tampilkan layout
        setContentView(R.layout.activity_main);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnProducts = findViewById(R.id.btnProducts);
        btnCart = findViewById(R.id.btnCart);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnProfile = findViewById(R.id.btnProfile);
        btnAdmin = findViewById(R.id.btnAdmin);

        // Ambil data user
        String username = prefs.getString("user_name", "User");
        String role = prefs.getString("role", "user");

        // ✅ Tampilkan nama user
        tvWelcome.setText(getString(R.string.welcome_message, username));

        // ✅ Tombol admin hanya untuk role "admin"
        btnAdmin.setVisibility("admin".equals(role) ? View.VISIBLE : View.GONE);

        // ✅ Pindah halaman
        btnProducts.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProductsActivity.class)));

        btnCart.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CartActivity.class)));

        btnCheckout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CheckoutActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class)));

        btnAdmin.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AdminActivity.class)));
    }
}
