package com.example.mycart;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        TextView tvMessage = findViewById(R.id.tvOrderSuccessMessage);
        tvMessage.setText("Pesanan berhasil dibuat!\nTerima kasih telah berbelanja.");
    }
}
