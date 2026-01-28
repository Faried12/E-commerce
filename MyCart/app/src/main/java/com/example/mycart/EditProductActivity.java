package com.example.mycart;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.mycart.adapters.VolleyMultipartRequest;
import com.example.mycart.adapters.VolleyMultipartRequest.DataPart;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class EditProductActivity extends AppCompatActivity {

    private static final String URL_UPDATE = "http://10.0.2.2/mycart/update_product.php";
    private static final String URL_UPLOAD = "http://10.0.2.2/mycart/upload_image.php";

    private EditText etName, etDescription, etPrice, etOldPrice, etCategory;
    private Button btnSave, btnChooseImage;
    private ImageView imgPreview;
    private ProgressBar progressBar;

    private String productId;
    private Uri imageUri;
    private String uploadedImageUrl = "";

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etOldPrice = findViewById(R.id.etOldPrice);
        etCategory = findViewById(R.id.etCategory);
        btnSave = findViewById(R.id.btnSave);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        imgPreview = findViewById(R.id.imgPreview);
        progressBar = findViewById(R.id.progressBar); // tambahkan ProgressBar di layout

        // Ambil data dari Intent
        Intent intent = getIntent();
        productId = intent.getStringExtra("id");
        etName.setText(intent.getStringExtra("name"));
        etDescription.setText(intent.getStringExtra("description"));
        etPrice.setText(intent.getStringExtra("price"));
        etOldPrice.setText(intent.getStringExtra("old_price"));
        etCategory.setText(intent.getStringExtra("category"));

        // Activity Result API
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        if (imageUri != null) {
                            imgPreview.setImageURI(imageUri);
                            uploadImageToServer(imageUri);
                        }
                    }
                });

        btnChooseImage.setOnClickListener(v -> openFileChooser());
        btnSave.setOnClickListener(v -> updateProduct());
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void uploadImageToServer(Uri uri) {
        progressBar.setVisibility(View.VISIBLE);

        try {
            InputStream iStream = getContentResolver().openInputStream(uri);
            if (iStream == null) return;
            byte[] inputData = getBytes(iStream);

            VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                    Request.Method.POST, URL_UPLOAD,
                    response -> {
                        progressBar.setVisibility(View.GONE);
                        try {
                            String result = new String(response.data);
                            JSONObject obj = new JSONObject(result);
                            if (obj.getString("status").equals("success")) {
                                uploadedImageUrl = obj.getString("image_url");
                                Toast.makeText(this, "Upload berhasil!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Upload gagal: " + obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("UploadError", e.getMessage(), e);
                        }
                    },
                    error -> {
                        progressBar.setVisibility(View.GONE);
                        String msg = (error.getMessage() != null) ? error.getMessage() : "Terjadi kesalahan jaringan";
                        Toast.makeText(this, "Error: " + msg, Toast.LENGTH_SHORT).show();
                    }) {
                @Override
                protected Map<String, DataPart> getByteData() {
                    Map<String, DataPart> params = new HashMap<>();
                    params.put("image", new DataPart("file.jpg", inputData));
                    return params;
                }
            };

            Volley.newRequestQueue(this).add(multipartRequest);

        } catch (Exception e) {
            Log.e("UploadException", e.getMessage(), e);
        }
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    private void updateProduct() {
        final String name = etName.getText().toString().trim();
        final String description = etDescription.getText().toString().trim();
        final String price = etPrice.getText().toString().trim();
        final String oldPrice = etOldPrice.getText().toString().trim();
        final String category = etCategory.getText().toString().trim();

        if (name.isEmpty() || description.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Nama, Deskripsi, dan Harga wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.POST, URL_UPDATE,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(EditProductActivity.this, "Produk berhasil diperbarui", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    String msg = (error.getMessage() != null) ? error.getMessage() : "Terjadi kesalahan jaringan";
                    Toast.makeText(EditProductActivity.this, "Error: " + msg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", productId);
                params.put("name", name);
                params.put("description", description);
                params.put("price", price);
                params.put("old_price", oldPrice);
                params.put("category", category);
                params.put("image_url", uploadedImageUrl);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
