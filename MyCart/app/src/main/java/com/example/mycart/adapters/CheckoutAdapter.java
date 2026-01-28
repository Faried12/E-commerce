package com.example.mycart.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mycart.R;
import com.example.mycart.models.CartItem;

import java.util.List;

public class CheckoutAdapter extends RecyclerView.Adapter<CheckoutAdapter.ViewHolder> {

    private final Context context;
    private final List<CartItem> cartItems;

    public CheckoutAdapter(Context context, List<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_checkout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.tvName.setText(item.getProduct().getName());
        holder.tvPrice.setText("Rp " + item.getProduct().getPrice());
        holder.tvQty.setText("Qty: " + item.getQuantity());

        Glide.with(context)
                .load(item.getProduct().getImageUrl())
                .placeholder(R.drawable.ic_image_placeholder) // ganti sesuai placeholder kamu
                .into(holder.ivImage);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    // Fungsi untuk menghitung total harga
    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += Double.parseDouble(item.getProduct().getPrice()) * item.getQuantity();
        }
        return total;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvQty;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivProductImage);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQty = itemView.findViewById(R.id.tvProductQuantity);
        }
    }
}
