package com.example.mycart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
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
import com.example.mycart.adapters.CheckoutAdapter;
import com.example.mycart.models.CartItem;
import com.example.mycart.models.Product;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private RecyclerView recyclerViewCheckout;
    private TextView tvTotalPrice;
    private Button btnPlaceOrder, btnBackToCart;
    private CheckoutAdapter checkoutAdapter;
    private final List<CartItem> cartItems = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));

    private RequestQueue requestQueue;
    private int userId;

    private static final String URL_GET_CART = "http://10.0.2.2/mycart/get_cart.php";
    private static final String URL_CHECKOUT = "http://10.0.2.2/mycart/checkout.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        recyclerViewCheckout = findViewById(R.id.recyclerViewCheckout);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnBackToCart = findViewById(R.id.btnBackToCart);

        requestQueue = Volley.newRequestQueue(this);

        SharedPreferences prefs = getSharedPreferences("MyCartPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Silakan login dulu", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        checkoutAdapter = new CheckoutAdapter(this, cartItems);
        recyclerViewCheckout.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCheckout.setAdapter(checkoutAdapter);

        loadCartFromServer();

        btnPlaceOrder.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang kosong!", Toast.LENGTH_SHORT).show();
            } else {
                placeOrder();
            }
        });

        btnBackToCart.setOnClickListener(v -> {
            startActivity(new Intent(CheckoutActivity.this, CartActivity.class));
            finish();
        });
    }

    private void loadCartFromServer() {
        String url = URL_GET_CART + "?user_id=" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean success = response.optBoolean("success", false);
                        if (success) {
                            JSONArray arr = response.getJSONArray("cart");
                            cartItems.clear();
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);

                                String id = obj.optString("id", "");
                                String name = obj.optString("name", "");
                                String desc = obj.optString("description", "");
                                String price = obj.optString("price", "0");
                                String oldPrice = obj.optString("old_price", "0");
                                String imageUrl = obj.optString("image_url", "");
                                String category = obj.optString("category", "");
                                int qty = obj.optInt("quantity", 1);

                                Product p = new Product(id, name, desc, price, oldPrice, imageUrl, category);
                                cartItems.add(new CartItem(p, qty));
                            }
                            checkoutAdapter.notifyDataSetChanged();
                            updateTotal();
                        } else {
                            Toast.makeText(this, "Cart kosong", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e("CheckoutActivity", "Parse error", e);
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal ambil data: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }

    private void placeOrder() {
        StringRequest postRequest = new StringRequest(Request.Method.POST, URL_CHECKOUT,
                response -> {
                    Toast.makeText(this, "Pesanan berhasil dibuat!", Toast.LENGTH_LONG).show();

                    // Kosongkan cart di local
                    cartItems.clear();
                    checkoutAdapter.notifyDataSetChanged();
                    updateTotal();

                    // Reload CartActivity supaya kosong
                    startActivity(new Intent(CheckoutActivity.this, CartActivity.class));
                    finish();
                },
                error -> Toast.makeText(this, "Checkout gagal: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                return params;
            }
        };

        requestQueue.add(postRequest);
    }

    private void updateTotal() {
        if (checkoutAdapter != null) {
            double total = checkoutAdapter.getTotalPrice();
            tvTotalPrice.setText(currencyFormat.format(total));
        }
    }
}