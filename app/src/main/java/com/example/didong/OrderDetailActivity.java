package com.example.didong;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrderDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        ImageButton btnBack = findViewById(R.id.btnBackDetail);
        TextView tvTime = findViewById(R.id.tvDetailTime);
        TextView tvTotal = findViewById(R.id.tvDetailTotal);
        LinearLayout itemsContainer = findViewById(R.id.itemsListContainer);

        btnBack.setOnClickListener(v -> finish());

        String orderData = getIntent().getStringExtra("ORDER_DATA");
        if (orderData != null) {
            parseAndShowOrder(orderData, tvTime, tvTotal, itemsContainer);
        }
    }

    private void parseAndShowOrder(String data, TextView tvTime, TextView tvTotal, LinearLayout container) {
        // Data format: Time:HH:mm dd/MM/yyyy|Total:123,456đ|Item1 xQty - Price;Item2 xQty - Price;
        String[] parts = data.split("\\|");
        
        if (parts.length >= 2) {
            tvTime.setText("Thời gian: " + parts[0].replace("Time:", ""));
            tvTotal.setText(parts[1].replace("Total:", ""));
        }

        if (parts.length >= 3) {
            String[] items = parts[2].split(";");
            for (String item : items) {
                if (item.trim().isEmpty()) continue;
                
                TextView itemView = new TextView(this);
                itemView.setText(item.trim());
                itemView.setTextSize(15);
                itemView.setPadding(0, 8, 0, 8);
                itemView.setTextColor(getResources().getColor(android.R.color.black));
                container.addView(itemView);
            }
        }
    }
}
