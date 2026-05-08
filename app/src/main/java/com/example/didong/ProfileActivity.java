package com.example.didong;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;
import java.util.TreeMap;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileEmail;
    private LinearLayout historyContainer;
    private TextView tvEmptyHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        historyContainer = findViewById(R.id.historyContainer);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        ImageButton btnBack = findViewById(R.id.btnBackProfile);
        Button btnLogout = findViewById(R.id.btnLogout);

        // Hiển thị thông tin tài khoản đang đăng nhập
        SharedPreferences userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String name = userPrefs.getString("name", "N/A");
        String email = userPrefs.getString("current_email", "N/A");

        tvProfileName.setText("Họ tên: " + name);
        tvProfileEmail.setText("Email: " + email);

        // Hiển thị lịch sử hóa đơn
        loadOrderHistory();

        btnBack.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> {
            // Xóa trạng thái đăng nhập hiện tại nếu cần (tùy chọn)
            // SharedPreferences.Editor editor = userPrefs.edit();
            // editor.remove("current_email");
            // editor.apply();

            // Quay về màn hình đăng nhập
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadOrderHistory() {
        SharedPreferences userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentEmail = userPrefs.getString("current_email", "guest");

        // Đọc từ file history riêng của user hiện tại
        SharedPreferences historyPrefs = getSharedPreferences("OrderHistory_" + currentEmail, MODE_PRIVATE);
        Map<String, ?> allOrders = historyPrefs.getAll();

        if (allOrders == null || allOrders.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            historyContainer.removeAllViews();
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            historyContainer.removeAllViews();

            // Sắp xếp đơn hàng theo thời gian (giảm dần)
            Map<String, Object> sortedOrders = new TreeMap<>((o1, o2) -> o2.compareTo(o1));
            sortedOrders.putAll((Map<String, Object>) allOrders);

            for (Map.Entry<String, Object> entry : sortedOrders.entrySet()) {
                addOrderToView(entry.getValue().toString());
            }
        }
    }

    private void addOrderToView(String details) {
        View orderView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, historyContainer, false);
        TextView text1 = orderView.findViewById(android.R.id.text1);
        TextView text2 = orderView.findViewById(android.R.id.text2);

        // Parse format: Time:HH:mm dd/MM/yyyy|Total:123,456đ|...
        String[] parts = details.split("\\|");
        String displayTime = "N/A";
        String displayTotal = "0đ";

        if (parts.length >= 2) {
            displayTime = parts[0].replace("Time:", "");
            displayTotal = parts[1].replace("Total:", "");
        }

        text1.setText("Đơn hàng: " + displayTime);
        text1.setTextColor(getResources().getColor(android.R.color.black));
        text1.setTextSize(16);
        text1.setPadding(0, 8, 0, 4);
        
        text2.setText("Tổng cộng: " + displayTotal + " (Nhấn để xem chi tiết)");
        text2.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        text2.setPadding(0, 0, 0, 8);

        orderView.setClickable(true);
        orderView.setBackgroundResource(android.R.drawable.list_selector_background);
        orderView.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, OrderDetailActivity.class);
            intent.putExtra("ORDER_DATA", details);
            startActivity(intent);
        });

        // Thêm đường kẻ ngang
        View line = new View(this);
        LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2);
        lineParams.setMargins(0, 4, 0, 4);
        line.setLayoutParams(lineParams);
        line.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        
        historyContainer.addView(orderView);
        historyContainer.addView(line);
    }
}
