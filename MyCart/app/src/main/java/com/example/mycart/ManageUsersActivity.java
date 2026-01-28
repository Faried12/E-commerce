package com.example.mycart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;
import com.example.mycart.adapters.UserAdapter;
import com.example.mycart.models.User;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageUsersActivity extends AppCompatActivity {

    private static final String TAG = "ManageUsers";
    private static final String URL_GET_USERS = "http://10.0.2.2/mycart/get_users.php";
    private static final String URL_DELETE_USER = "http://10.0.2.2/mycart/delete_user.php";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    private RecyclerView recyclerViewUsers;
    private ProgressBar progressLoading;
    private List<User> userList;
    private UserAdapter userAdapter;
    private RequestQueue requestQueue;

    // session
    private int currentUserId = -1;
    private String currentRole = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        // --- Ambil session dari SharedPreferences ---
        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);
        currentRole = prefs.getString("role", "");
        Log.d(TAG, "onCreate - currentUserId=" + currentUserId + " role=" + currentRole);

        if (currentUserId == -1 || !"admin".equals(currentRole)) {
            Toast.makeText(this, "User ID tidak valid atau bukan admin", Toast.LENGTH_SHORT).show();
            // kembali ke login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Toolbar
        toolbar = findViewById(R.id.toolbar_manage_users);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.nav_admin_manage_users);
        }

        // Drawer & Navigation
        drawerLayout = findViewById(R.id.drawer_layout_manage_users);
        navigationView = findViewById(R.id.navigation_view_manage_users);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin_product_list) {
                startActivity(new Intent(this, AdminProductListActivity.class));
                finish();
            } else if (id == R.id.nav_admin_add_product) {
                startActivity(new Intent(this, AddProductActivity.class));
                finish();
            } else if (id == R.id.nav_admin_manage_users) {
                // tetap di sini
            } else if (id == R.id.nav_logout) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // RecyclerView & ProgressBar
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        progressLoading = findViewById(R.id.progressLoading);

        userList = new ArrayList<>();
        userAdapter = new UserAdapter(this, userList, user -> deleteUser(user.getId()));

        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsers.setAdapter(userAdapter);

        requestQueue = Volley.newRequestQueue(this);

        // Fetch users from API (kirim user_id sebagai param)
        fetchUsersFromApi();

        // OnBackPressed modern
        this.getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    private void fetchUsersFromApi() {
        progressLoading.setVisibility(View.VISIBLE);

        if (currentUserId == -1) {
            Toast.makeText(this, "User ID tidak valid", Toast.LENGTH_SHORT).show();
            progressLoading.setVisibility(View.GONE);
            return;
        }

        String urlWithParam = URL_GET_USERS + "?user_id=" + currentUserId;
        Log.d(TAG, "Fetching users with url: " + urlWithParam);

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, urlWithParam, null,
                response -> {
                    progressLoading.setVisibility(View.GONE);
                    try {
                        String status = response.optString("status", "");
                        if ("success".equalsIgnoreCase(status)) {
                            JSONArray arr = response.optJSONArray("users");
                            userList.clear();
                            if (arr != null) {
                                for (int i = 0; i < arr.length(); i++) {
                                    JSONObject o = arr.getJSONObject(i);
                                    String id = o.optString("id", "");
                                    String name = o.optString("name", "");
                                    String email = o.optString("email", "");
                                    String role = o.optString("role", "");
                                    userList.add(new User(id, name, email, role));
                                }
                            }
                            userAdapter.notifyDataSetChanged();
                        } else {
                            String msg = response.optString("message", "Gagal memuat user");
                            Toast.makeText(ManageUsersActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "parse error", e);
                        Toast.makeText(ManageUsersActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressLoading.setVisibility(View.GONE);
                    NetworkResponse nr = error.networkResponse;
                    if (nr != null && nr.data != null) {
                        String body = new String(nr.data);
                        Log.e(TAG, "Volley error. StatusCode: " + nr.statusCode + " Body: " + body);
                        Toast.makeText(ManageUsersActivity.this, "Server error: " + nr.statusCode, Toast.LENGTH_LONG).show();
                    } else {
                        Log.e(TAG, "Volley error: " + error.getMessage(), error);
                        Toast.makeText(ManageUsersActivity.this, "Volley error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        requestQueue.add(req);
    }

    private void deleteUser(String userId) {
        progressLoading.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.POST, URL_DELETE_USER,
                response -> {
                    progressLoading.setVisibility(View.GONE);
                    Toast.makeText(ManageUsersActivity.this, "User berhasil dihapus", Toast.LENGTH_SHORT).show();
                    fetchUsersFromApi();
                },
                error -> {
                    progressLoading.setVisibility(View.GONE);
                    Toast.makeText(ManageUsersActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", userId);
                // jika server butuh admin id untuk authorisasi, tambahkan:
                params.put("admin_id", String.valueOf(currentUserId));
                return params;
            }
        };

        requestQueue.add(request);
    }
}