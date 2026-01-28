package com.example.mycart.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycart.R;
import com.example.mycart.models.CartItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartActionListener {
        void onRemove(CartItem item, int position);
        void onQuantityChange(CartItem item, int newQuantity);
    }

    private final Context context;
    private final List<CartItem> cartItems;
    private final OnCartActionListener listener;
    private final NumberFormat currencyFormat;

    public CartAdapter(Context context, List<CartItem> cartItems, OnCartActionListener listener) {
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("in", "ID")); // Rp
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        // Nama produk
        holder.tvCartName.setText(item.getProduct().getName());

        // Harga satuan
        double price = 0;
        try {
            price = Double.parseDouble(item.getProduct().getPrice());
        } catch (Exception ignored) {}

        holder.tvCartUnitPrice.setText(
                context.getString(R.string.cart_unit_price, currencyFormat.format(price))
        );

        // Jumlah produk
        holder.tvCartQuantity.setText(String.valueOf(item.getQuantity()));

        // Subtotal (harga x qty)
        double subtotal = price * item.getQuantity();
        holder.tvCartPrice.setText(currencyFormat.format(subtotal));

        // Hapus item
        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemove(item, holder.getAdapterPosition());
            }
        });

        // Tambah qty
        holder.btnIncrease.setOnClickListener(v -> {
            if (listener != null) {
                int newQty = item.getQuantity() + 1;
                item.setQuantity(newQty);
                listener.onQuantityChange(item, newQty);
                notifyItemChanged(holder.getAdapterPosition());
            }
        });

        // Kurangi qty
        holder.btnDecrease.setOnClickListener(v -> {
            if (listener != null) {
                int newQty = Math.max(1, item.getQuantity() - 1);
                item.setQuantity(newQty);
                listener.onQuantityChange(item, newQty);
                notifyItemChanged(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    /** 🔹 Hitung total harga semua item */
    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            try {
                double price = Double.parseDouble(item.getProduct().getPrice());
                total += price * item.getQuantity();
            } catch (Exception ignored) {}
        }
        return total;
    }

    /** 🔹 Hapus item dari adapter */
    public void removeItem(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
        }
    }

    /** 🔹 Akses daftar cart item */
    public List<CartItem> getItems() {
        return cartItems;
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCartName, tvCartQuantity, tvCartPrice, tvCartUnitPrice;
        final ImageButton btnRemove, btnIncrease, btnDecrease;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCartName = itemView.findViewById(R.id.tvCartName);
            tvCartQuantity = itemView.findViewById(R.id.tvCartQuantity);
            tvCartPrice = itemView.findViewById(R.id.tvCartPrice);
            tvCartUnitPrice = itemView.findViewById(R.id.tvCartUnitPrice);

            btnRemove = itemView.findViewById(R.id.btnRemoveCart);
            btnIncrease = itemView.findViewById(R.id.btnIncreaseQty);
            btnDecrease = itemView.findViewById(R.id.btnDecreaseQty);
        }
    }
}