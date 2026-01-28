package com.example.mycart;

import java.sql.Connection;
import java.sql.DriverManager;
import android.util.Log;

public class DBConnection {
    private static final String URL = "jdbc:mysql://180.178.94.251:3306/ecommerce_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";  // ganti sesuai username MySQL kamu
    private static final String PASSWORD = "";  // ganti sesuai password MySQL kamu

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            Log.d("DBConnection", "Koneksi berhasil!");
        } catch (Exception e) {
            Log.e("DBConnection", "Koneksi gagal: ", e);
        }
        return conn;
    }
}
