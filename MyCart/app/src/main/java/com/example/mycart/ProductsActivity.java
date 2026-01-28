package com.example.mycart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.mycart.adapters.ProductAdapter;
import com.example.mycart.models.Product;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;

public class ProductsActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private final ArrayList<Product> productList = new ArrayList<>();
    private static final String URL_PRODUCTS = "http://10.0.2.2/mycart/get_products.php";

    private String userId; // ✅ String, tapi diambil dari int (SharedPreferences)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_media_previous);
        }

        // Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        if (navigationView != null) navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // ✅ Ambil userId dari session (disimpan sebagai int di LoginActivity)
        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        int savedUserId = prefs.getInt("user_id", -1);

        if (savedUserId == -1) {
            // belum login → kembali ke login
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // convert ke String supaya seragam dengan PHP (user_id biasanya string di POST)
        userId = String.valueOf(savedUserId);

        // RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Adapter
        ProductAdapter adapter = new ProductAdapter(this, productList, userId, new ProductAdapter.OnAddToCartListener() {
            @Override
            public void onAddToCartSuccess(Product product, int newQuantity) {
                Toast.makeText(ProductsActivity.this,
                        product.getName() + " berhasil ditambahkan ke cart (Qty: " + newQuantity + ")",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAddToCartFailed(Product product, String message) {
                Toast.makeText(ProductsActivity.this,
                        "Gagal menambahkan " + product.getName() + ": " + message,
                        Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setAdapter(adapter);

        // Load produk dari server
        loadProductsFromServer(adapter);
    }

    private void loadProductsFromServer(ProductAdapter adapter) {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest objReq = new JsonObjectRequest(Request.Method.GET, URL_PRODUCTS, null,
                response -> {
                    try {
                        if (response.has("products")) {
                            JSONArray arr = response.getJSONArray("products");
                            parseProductsArray(arr, adapter);
                        } else {
                            Iterator<String> keys = response.keys();
                            boolean found = false;
                            while (keys.hasNext()) {
                                String key = keys.next();
                                try {
                                    Object v = response.get(key);
                                    if (v instanceof JSONArray) {
                                        parseProductsArray((JSONArray) v, adapter);
                                        found = true;
                                        break;
                                    }
                                } catch (JSONException ignored) {}
                            }
                            if (!found) {
                                Toast.makeText(this, "Response tidak berisi produk", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (JSONException e) {
                        Log.e("ProductsActivity", "Parse error", e);
                        Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("ProductsActivity", "Gagal ambil produk: " + error.getMessage());
                    Toast.makeText(this, "Gagal memuat produk", Toast.LENGTH_SHORT).show();
                });
        queue.add(objReq);
    }

    private void parseProductsArray(JSONArray arr, ProductAdapter adapter) {
        productList.clear();
        try {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String id = o.optString("id", o.optString("product_id", ""));
                String name = o.optString("name", "");
                String desc = o.optString("description", o.optString("desc", ""));
                String price = o.optString("price", "0");
                String oldPrice = o.optString("old_price", o.optString("oldPrice", "0"));
                String imageUrl = o.optString("image_url", o.optString("image", ""));
                String category = o.optString("category", "");

                if (!imageUrl.startsWith("http")) {
                    if (imageUrl.startsWith("/")) imageUrl = "http://10.0.2.2" + imageUrl;
                    else imageUrl = "http://10.0.2.2/mycart/" + imageUrl;
                }

                Product p = new Product(id, name, desc, price, oldPrice, imageUrl, category);
                productList.add(p);
            }
            adapter.notifyDataSetChanged();
        } catch (JSONException e) {
            Log.e("ProductsActivity", "Parse error produk", e);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_cart) startActivity(new Intent(this, CartActivity.class));
        else if (id == R.id.nav_checkout) startActivity(new Intent(this, CheckoutActivity.class));
        else if (id == R.id.nav_profile) startActivity(new Intent(this, ProfileActivity.class));
        else if (id == R.id.nav_logout) {
            // hapus session saat logout
            SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();

            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}