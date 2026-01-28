package com.example.mycart;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class CartUtils {

    private static final String BASE_URL = "http://10.0.2.2/mycart/";

    // Interface untuk callback
    public interface CartCallback {
        void onSuccess(JSONArray cartItems);
        void onError(String message);
    }

    // Tambah produk ke cart
    public static void addToCart(Context context, String productId, int quantity) {
        SharedPreferences prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        String userId = prefs.getString("user_id", null);

        if (userId == null) {
            Toast.makeText(context, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = BASE_URL + "add_to_cart.php";
        RequestQueue queue = Volley.newRequestQueue(context);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.optBoolean("success", false);
                        String message = obj.optString("message");

                        if (success) {
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Gagal: " + message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Parse error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String msg = "Volley error: " + error.toString();
                    Log.e("CartUtils", msg);
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", userId);
                params.put("product_id", productId);
                params.put("quantity", String.valueOf(quantity));
                return params;
            }
        };

        queue.add(request);
    }

    // Ambil semua cart user
    public static void getCart(Context context, CartCallback callback) {
        SharedPreferences prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        String userId = prefs.getString("user_id", null);

        if (userId == null) {
            callback.onError("User belum login");
            return;
        }

        String url = BASE_URL + "get_cart.php?user_id=" + userId;
        RequestQueue queue = Volley.newRequestQueue(context);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        boolean success = obj.optBoolean("success", false);
                        if (success) {
                            JSONArray items = obj.getJSONArray("items");
                            callback.onSuccess(items);
                        } else {
                            String message = obj.optString("message", "Gagal ambil cart");
                            callback.onError(message);
                        }
                    } catch (Exception e) {
                        callback.onError("Parse error: " + e.getMessage());
                    }
                },
                error -> {
                    callback.onError("Volley error: " + error.toString());
                });

        queue.add(request);
    }
}