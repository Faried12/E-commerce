package com.example.mycart.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.util.Log;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.mycart.R;
import com.example.mycart.models.Product;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnAddToCartListener {
        void onAddToCartSuccess(Product product, int newQuantity);
        void onAddToCartFailed(Product product, String message);
    }

    private final Context context;
    private final List<Product> productList;
    private final OnAddToCartListener listener;
    private final String userId; // ✅ dari login / SharedPreferences

    private static final String URL_ADD_TO_CART = "http://10.0.2.2/mycart/add_to_cart.php";

    public ProductAdapter(Context context, List<Product> productList, String userId, OnAddToCartListener listener) {
        this.context = context;
        this.productList = productList;
        this.userId = userId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        // tampilkan data produk
        holder.textName.setText(product.getName());
        holder.textDescription.setText(product.getDescription());

        try {
            double price = Double.parseDouble(product.getPrice());
            holder.textPrice.setText(context.getString(R.string.price_format_int, (int) price));
        } catch (Exception e) {
            holder.textPrice.setText(product.getPrice());
        }

        try {
            double oldPrice = Double.parseDouble(product.getOldPrice());
            holder.textOldPrice.setText(context.getString(R.string.price_format_int, (int) oldPrice));
        } catch (Exception e) {
            holder.textOldPrice.setText(product.getOldPrice());
        }

        holder.textOldPrice.setPaintFlags(
                holder.textOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
        );

        Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.ic_image_placeholder)
                .into(holder.imageProduct);

        // ✅ tombol Add to Cart
        holder.btnAddToCart.setOnClickListener(v -> {
            if (product.getId() == null || product.getId().isEmpty()) {
                String msg = "Product ID kosong";
                Log.e("ProductAdapter", msg);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onAddToCartFailed(product, msg);
                return;
            }

            if (userId == null || userId.isEmpty()) {
                String msg = "User belum login / userId kosong";
                Log.e("ProductAdapter", msg);
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onAddToCartFailed(product, msg);
                return;
            }

            RequestQueue queue = Volley.newRequestQueue(context);
            StringRequest request = new StringRequest(Request.Method.POST, URL_ADD_TO_CART,
                    response -> {
                        try {
                            JSONObject obj = new JSONObject(response.trim());
                            boolean success = obj.optBoolean("success", false);
                            String message = obj.optString("message", "Terjadi kesalahan");

                            if (success) {
                                int newQty = obj.optInt("quantity", 1);
                                Toast.makeText(context, "Ditambahkan ke cart", Toast.LENGTH_SHORT).show();
                                if (listener != null) listener.onAddToCartSuccess(product, newQty);
                            } else {
                                Toast.makeText(context, "Gagal: " + message, Toast.LENGTH_SHORT).show();
                                if (listener != null) listener.onAddToCartFailed(product, message);
                            }
                        } catch (JSONException e) {
                            String msg = "Parse response error: " + e.getMessage();
                            Log.e("ProductAdapter", msg);
                            if (listener != null) listener.onAddToCartFailed(product, msg);
                        }
                    },
                    error -> {
                        String msg = "Volley error: " + error.toString();
                        Log.e("ProductAdapter", msg);
                        Toast.makeText(context, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onAddToCartFailed(product, msg);
                    }) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("user_id", userId);
                    params.put("product_id", product.getId());
                    params.put("quantity", "1");

                    Log.d("ProductAdapter", "AddToCart params: " + params); // ✅ debug log
                    return params;
                }
            };

            queue.add(request);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        final ImageView imageProduct;
        final TextView textName, textDescription, textPrice, textOldPrice;
        final Button btnAddToCart;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduct = itemView.findViewById(R.id.imageProduct);
            textName = itemView.findViewById(R.id.textName);
            textDescription = itemView.findViewById(R.id.textDescription);
            textPrice = itemView.findViewById(R.id.textPrice);
            textOldPrice = itemView.findViewById(R.id.textOldPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}