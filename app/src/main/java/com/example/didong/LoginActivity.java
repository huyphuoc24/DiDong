package com.example.didong;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputEmail = etEmail.getText().toString().trim();
                String inputPassword = etPassword.getText().toString().trim();

                if (inputEmail.isEmpty() || inputPassword.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Lấy thông tin tài khoản từ SharedPreferences
                SharedPreferences pref = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                
                // Tìm mật khẩu đã lưu cho email cụ thể này
                String registeredPassword = pref.getString(inputEmail + "_password", null);
                String registeredName = pref.getString(inputEmail + "_name", "N/A");

                // Kiểm tra tài khoản và mật khẩu
                if (registeredPassword != null && inputPassword.equals(registeredPassword)) {
                    // Đăng nhập thành công
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putString("current_email", inputEmail);
                    editor.putString("name", registeredName); // Lưu tên để Profile hiển thị đúng
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else if (registeredPassword == null) {
                    Toast.makeText(LoginActivity.this, "Tài khoản không tồn tại, vui lòng đăng ký", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Mật khẩu không chính xác", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}