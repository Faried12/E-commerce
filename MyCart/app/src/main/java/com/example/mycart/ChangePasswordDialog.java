package com.example.mycart;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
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

public class ChangePasswordDialog extends Dialog {

    public ChangePasswordDialog(Context context, int userId, String urlChangePassword, SharedPreferences prefs) {
        super(context);
        setContentView(R.layout.activity_change_password_dialog);

        EditText etOldPassword = findViewById(R.id.etOldPassword);
        EditText etNewPassword = findViewById(R.id.etNewPassword);
        EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnSave = findViewById(R.id.btnSavePassword);

        btnSave.setOnClickListener(v -> {
            String oldPass = etOldPassword.getText().toString().trim();
            String newPass = etNewPassword.getText().toString().trim();
            String confirmPass = etConfirmPassword.getText().toString().trim();

            // Validasi
            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(context, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPass.length() < 6) {
                Toast.makeText(context, "Password baru minimal 6 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirmPass)) {
                Toast.makeText(context, "Password baru dan konfirmasi tidak sama", Toast.LENGTH_SHORT).show();
                return;
            }

            // Request ke server
            RequestQueue queue = Volley.newRequestQueue(context);
            StringRequest request = new StringRequest(Request.Method.POST, urlChangePassword,
                    response -> {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if ("success".equals(obj.optString("status"))) {
                                // Update SharedPreferences (opsional)
                                prefs.edit()
                                        .putString("user_password", newPass)
                                        .apply();

                                Toast.makeText(context, "Password berhasil diubah", Toast.LENGTH_SHORT).show();
                                dismiss();
                            } else {
                                Toast.makeText(context, obj.optString("message","Gagal ubah password"), Toast.LENGTH_SHORT).show();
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
                    params.put("old_password", oldPass);
                    params.put("new_password", newPass);
                    return params;
                }
            };

            queue.add(request);
        });
    }
}