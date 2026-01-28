package com.example.mycart;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class EditProfileDialog extends Dialog {

    public interface OnProfileUpdatedListener {
        void onUpdated(Map<String, String> updatedData);
    }

    public EditProfileDialog(Context context,
                             String name,
                             String email,
                             String phone,
                             String address,
                             int userId,
                             String urlUpdate,
                             OnProfileUpdatedListener listener) {
        super(context);
        setContentView(R.layout.activity_edit_profile_dialog);

        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etAddress = findViewById(R.id.etAddress);
        Button btnSave = findViewById(R.id.btnSave);

        etName.setText(name);
        etEmail.setText(email);
        etPhone.setText(phone);
        etAddress.setText(address);

        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();
            String newAddress = etAddress.getText().toString().trim();

            // Validasi
            if (TextUtils.isEmpty(newName)) {
                Toast.makeText(context, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(newEmail) || !android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                Toast.makeText(context, "Email tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!TextUtils.isEmpty(newPhone) && !newPhone.matches("\\d{6,}")) {
                Toast.makeText(context, "Nomor telepon harus minimal 6 digit dan angka saja", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newAddress.length() > 200) {
                Toast.makeText(context, "Alamat terlalu panjang", Toast.LENGTH_SHORT).show();
                return;
            }

            // Request ke server
            RequestQueue queue = Volley.newRequestQueue(context);
            StringRequest request = new StringRequest(Request.Method.POST, urlUpdate,
                    response -> {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if ("success".equals(obj.optString("status"))) {
                                Map<String,String> updatedData = new HashMap<>();
                                updatedData.put("name", newName);
                                updatedData.put("email", newEmail);
                                updatedData.put("phone", newPhone);
                                updatedData.put("address", newAddress);

                                listener.onUpdated(updatedData);
                                Toast.makeText(context, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
                                dismiss();
                            } else {
                                Toast.makeText(context, obj.optString("message","Gagal update profil"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Error parsing response", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(context, "Gagal koneksi: " + error.getMessage(), Toast.LENGTH_SHORT).show()
            ){
                @Override
                protected Map<String, String> getParams() {
                    Map<String,String> params = new HashMap<>();
                    params.put("user_id", String.valueOf(userId));
                    params.put("name", newName);
                    params.put("email", newEmail);
                    params.put("phone", newPhone);
                    params.put("address", newAddress);
                    return params;
                }
            };

            queue.add(request);
        });
    }
}
