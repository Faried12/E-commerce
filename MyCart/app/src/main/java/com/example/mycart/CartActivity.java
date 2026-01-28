package com.example.mycart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.mycart.adapters.CartAdapter;
import com.example.mycart.models.CartItem;
import com.example.mycart.models.Product;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private final ArrayList<CartItem> cartList = new ArrayList<>();
    private CartAdapter adapter;
    private TextView tvTotal;
    private int userId;

    private static final String URL_GET_CART = "http://10.0.2.2/mycart/get_cart.php";
    private static final String URL_UPDATE_CART = "http://10.0.2.2/mycart/update_cart.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Silakan login dulu", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recycler_view_cart);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tvTotal = findViewById(R.id.tvTotalPrice);

        adapter = new CartAdapter(this, cartList, new CartAdapter.OnCartActionListener() {
            @Override
            public void onRemove(CartItem item, int position) {
                // Kirim request hapus ke server
                updateCartOnServer(item.getProduct().getId(), 0);
                cartList.remove(position);
                adapter.notifyItemRemoved(position);
                updateTotal();
            }

            @Override
            public void onQuantityChange(CartItem item, int newQuantity) {
                // Kirim perubahan quantity ke server
                updateCartOnServer(item.getProduct().getId(), newQuantity);
                item.setQuantity(newQuantity);
                updateTotal();
            }
        });

        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnContinueShopping).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class))
        );

        findViewById(R.id.btnCheckout).setOnClickListener(v ->
                startActivity(new Intent(this, CheckoutActivity.class))
        );
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadCartFromServer();
    }

    private void loadCartFromServer() {
        RequestQueue queue = Volley.newRequestQueue(this);
        String url = URL_GET_CART + "?user_id=" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    cartList.clear();
                    double total = 0;

                    try {
                        boolean success = response.optBoolean("success", false);
                        if (!success) {
                            Toast.makeText(this,
                                    response.optString("message", "Cart kosong"),
                                    Toast.LENGTH_SHORT).show();
                            adapter.notifyDataSetChanged();
                            tvTotal.setText(String.format("Total: Rp %.0f", 0.0));
                            return;
                        }

                        JSONArray arr = response.optJSONArray("cart");
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);

                                String id = o.optString("product_id", "");
                                String name = o.optString("name", "");
                                String desc = o.optString("description", "");
                                String price = o.optString("price", "0");
                                String imageUrl = o.optString("image_url", "");
                                int quantity = o.optInt("quantity", 1);

                                Product p = new Product(id, name, desc, price, "0", imageUrl, "");
                                cartList.add(new CartItem(p, quantity));

                                try {
                                    total += Double.parseDouble(price) * quantity;
                                } catch (NumberFormatException e) {
                                    Log.e("CartActivity", "Invalid price: " + price);
                                }
                            }
                        }

                        adapter.notifyDataSetChanged();
                        tvTotal.setText(String.format("Total: Rp %.0f", total));

                    } catch (JSONException e) {
                        Log.e("CartActivity", "Parse error", e);
                        Toast.makeText(this, "Gagal memuat cart", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("CartActivity", "Volley error: " + error.getMessage());
                    Toast.makeText(this, "Gagal memuat cart", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    private void updateCartOnServer(String productId, int quantity) {
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest postRequest = new StringRequest(Request.Method.POST, URL_UPDATE_CART,
                response -> Log.d("CartActivity", "Update cart sukses: " + response),
                error -> Log.e("CartActivity", "Gagal update cart: " + error.getMessage())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("product_id", productId);
                params.put("quantity", String.valueOf(quantity));
                return params;
            }
        };

        queue.add(postRequest);
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartList) {
            try {
                total += Double.parseDouble(item.getProduct().getPrice()) * item.getQuantity();
            } catch (Exception ignored) {}
        }
        tvTotal.setText(String.format("Total: Rp %.0f", total));
    }
}
