package com.example.mycart;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfile;
    private TextView tvName, tvEmail, tvPhone, tvAddress;
    private Button btnEditProfile, btnChangePassword, btnLogout;
    private SharedPreferences prefs;
    private int userId;

    private static final String URL_GET_USER = "http://10.0.2.2/mycart/get_user_profile.php";
    private static final String URL_UPDATE_PROFILE = "http://10.0.2.2/mycart/update_profile.php";
    private static final String URL_CHANGE_PASSWORD = "http://10.0.2.2/mycart/change_password.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ivProfile = findViewById(R.id.ivProfile);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvAddress = findViewById(R.id.tvAddress);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);

        prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadUserData();

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void loadUserData() {
        String url = URL_GET_USER + "?user_id=" + userId;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if ("success".equals(obj.getString("status"))) {
                            JSONObject user = obj.getJSONObject("user");

                            tvName.setText(user.getString("name"));
                            tvEmail.setText(user.getString("email"));
                            tvPhone.setText(user.optString("phone", ""));
                            tvAddress.setText(user.optString("address", ""));

                            // Simpan data terbaru ke SharedPreferences
                            prefs.edit()
                                    .putString("user_name", user.getString("name"))
                                    .putString("user_email", user.getString("email"))
                                    .putString("user_phone", user.optString("phone", ""))
                                    .putString("user_address", user.optString("address", ""))
                                    .apply();

                        } else {
                            Toast.makeText(this, obj.optString("message", "Gagal ambil data"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal ambil data: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }

    private void showEditProfileDialog() {
        EditProfileDialog dialog = new EditProfileDialog(
                this,
                tvName.getText().toString(),
                tvEmail.getText().toString(),
                tvPhone.getText().toString(),
                tvAddress.getText().toString(),
                userId,
                URL_UPDATE_PROFILE,
                updatedData -> {
                    tvName.setText(updatedData.get("name"));
                    tvEmail.setText(updatedData.get("email"));
                    tvPhone.setText(updatedData.getOrDefault("phone",""));
                    tvAddress.setText(updatedData.getOrDefault("address",""));

                    prefs.edit()
                            .putString("user_name", updatedData.get("name"))
                            .putString("user_email", updatedData.get("email"))
                            .putString("user_phone", updatedData.getOrDefault("phone",""))
                            .putString("user_address", updatedData.getOrDefault("address",""))
                            .apply();
                }
        );
        dialog.show();
    }

    private void showChangePasswordDialog() {
        // Gunakan SharedPreferences sebagai parameter
        ChangePasswordDialog dialog = new ChangePasswordDialog(
                this,
                userId,
                URL_CHANGE_PASSWORD,
                prefs
        );
        dialog.show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin logout?")
                .setPositiveButton("Ya", (dialog, which) -> logout())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void logout() {
        prefs.edit().clear().apply();
        startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
        finishAffinity();
    }
}
