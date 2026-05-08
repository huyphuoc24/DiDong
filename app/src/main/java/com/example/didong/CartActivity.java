package com.example.didong;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private int burgerCount = 0, pizzaCount = 0, milkTeaCount = 0, chickenCount = 0, pastaCount = 0;
    private int sushiCount = 0, phoCount = 0, banhMiCount = 0, riceCount = 0, juiceCount = 0;
    private int burgerTomCount = 0, pizzaGaCount = 0, chickenBuffaloCount = 0, coffeeCount = 0;

    private TextView tvCartSummary, tvTotalPrice;
    private LinearLayout cartItemsContainer;

    private final long BURGER_PRICE = 75000, PIZZA_PRICE = 159000, MILK_TEA_PRICE = 45000, CHICKEN_PRICE = 50000;
    private final long PASTA_PRICE = 85000, SUSHI_PRICE = 120000, PHO_PRICE = 55000, BANH_MI_PRICE = 30000;
    private final long RICE_PRICE = 45000, JUICE_PRICE = 25000, BURGER_TOM_PRICE = 80000;
    private final long PIZZA_GA_PRICE = 145000, CHICKEN_BUFFALO_PRICE = 65000, COFFEE_PRICE = 30000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        tvCartSummary = findViewById(R.id.tvCartSummary);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        cartItemsContainer = findViewById(R.id.cartItemsContainer);
        ImageButton btnBack = findViewById(R.id.btnBack);
        android.widget.Button btnCheckout = findViewById(R.id.btnCheckout);

        loadData();
        refreshCartList();

        btnBack.setOnClickListener(v -> sendDataBack());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                sendDataBack();
            }
        });

        btnCheckout.setOnClickListener(v -> {
            if (getTotalItemCount() > 0) {
                saveOrderToHistory();
                Toast.makeText(this, "Đặt hàng thành công! Đã lưu lịch sử.", Toast.LENGTH_LONG).show();
                clearCart();
            } else {
                Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadData() {
        Intent intent = getIntent();
        burgerCount = intent.getIntExtra("BURGER_COUNT", 0);
        pizzaCount = intent.getIntExtra("PIZZA_COUNT", 0);
        milkTeaCount = intent.getIntExtra("MILK_TEA_COUNT", 0);
        chickenCount = intent.getIntExtra("CHICKEN_COUNT", 0);
        pastaCount = intent.getIntExtra("PASTA_COUNT", 0);
        sushiCount = intent.getIntExtra("SUSHI_COUNT", 0);
        phoCount = intent.getIntExtra("PHO_COUNT", 0);
        banhMiCount = intent.getIntExtra("BANH_MI_COUNT", 0);
        riceCount = intent.getIntExtra("RICE_COUNT", 0);
        juiceCount = intent.getIntExtra("JUICE_COUNT", 0);
        burgerTomCount = intent.getIntExtra("BURGER_TOM_COUNT", 0);
        pizzaGaCount = intent.getIntExtra("PIZZA_GA_COUNT", 0);
        chickenBuffaloCount = intent.getIntExtra("CHICKEN_BUFFALO_COUNT", 0);
        coffeeCount = intent.getIntExtra("COFFEE_COUNT", 0);
    }

    private void refreshCartList() {
        cartItemsContainer.removeAllViews();
        if (burgerCount > 0) addItemView("Burger Bò Phô Mai", burgerCount, BURGER_PRICE, "burger");
        if (pizzaCount > 0) addItemView("Pizza Hải Sản", pizzaCount, PIZZA_PRICE, "pizza");
        if (milkTeaCount > 0) addItemView("Trà Sữa Trân Châu", milkTeaCount, MILK_TEA_PRICE, "milktea");
        if (chickenCount > 0) addItemView("Gà Rán Giòn Cay", chickenCount, CHICKEN_PRICE, "chicken");
        if (pastaCount > 0) addItemView("Mì Ý Sốt Bò Bằm", pastaCount, PASTA_PRICE, "pasta");
        if (sushiCount > 0) addItemView("Sushi Thập Cẩm", sushiCount, SUSHI_PRICE, "sushi");
        if (phoCount > 0) addItemView("Phở Bò Tái Lăn", phoCount, PHO_PRICE, "pho");
        if (banhMiCount > 0) addItemView("Bánh Mì Thịt Nướng", banhMiCount, BANH_MI_PRICE, "banhmi");
        if (riceCount > 0) addItemView("Cơm Tấm Sườn Bì Chả", riceCount, RICE_PRICE, "rice");
        if (juiceCount > 0) addItemView("Nước Ép Cam Tươi", juiceCount, JUICE_PRICE, "juice");
        if (burgerTomCount > 0) addItemView("Burger Tôm Chiên Xù", burgerTomCount, BURGER_TOM_PRICE, "burgertom");
        if (pizzaGaCount > 0) addItemView("Pizza Gà Nướng", pizzaGaCount, PIZZA_GA_PRICE, "pizzaga");
        if (chickenBuffaloCount > 0) addItemView("Cánh Gà Buffalo", chickenBuffaloCount, CHICKEN_BUFFALO_PRICE, "chickenbuffalo");
        if (coffeeCount > 0) addItemView("Cà Phê Sữa Đá", coffeeCount, COFFEE_PRICE, "coffee");
        updateSummary();
    }

    private void addItemView(String name, int count, long price, String type) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_cart, cartItemsContainer, false);
        ((TextView) view.findViewById(R.id.tvItemName)).setText(name);
        ((TextView) view.findViewById(R.id.tvItemPrice)).setText(new DecimalFormat("#,###").format(price) + "đ");
        ((TextView) view.findViewById(R.id.tvQuantity)).setText(String.valueOf(count));
        view.findViewById(R.id.btnPlus).setOnClickListener(v -> { updateQty(type, 1); refreshCartList(); });
        view.findViewById(R.id.btnMinus).setOnClickListener(v -> { updateQty(type, -1); refreshCartList(); });
        cartItemsContainer.addView(view);
    }

    private void updateQty(String type, int d) {
        switch (type) {
            case "burger": burgerCount = Math.max(0, burgerCount+d); break;
            case "pizza": pizzaCount = Math.max(0, pizzaCount+d); break;
            case "milktea": milkTeaCount = Math.max(0, milkTeaCount+d); break;
            case "chicken": chickenCount = Math.max(0, chickenCount+d); break;
            case "pasta": pastaCount = Math.max(0, pastaCount+d); break;
            case "sushi": sushiCount = Math.max(0, sushiCount+d); break;
            case "pho": phoCount = Math.max(0, phoCount+d); break;
            case "banhmi": banhMiCount = Math.max(0, banhMiCount+d); break;
            case "rice": riceCount = Math.max(0, riceCount+d); break;
            case "juice": juiceCount = Math.max(0, juiceCount+d); break;
            case "burgertom": burgerTomCount = Math.max(0, burgerTomCount+d); break;
            case "pizzaga": pizzaGaCount = Math.max(0, pizzaGaCount+d); break;
            case "chickenbuffalo": chickenBuffaloCount = Math.max(0, chickenBuffaloCount+d); break;
            case "coffee": coffeeCount = Math.max(0, coffeeCount+d); break;
        }
    }

    private int getTotalItemCount() {
        return burgerCount + pizzaCount + milkTeaCount + chickenCount + pastaCount + sushiCount + phoCount + banhMiCount + riceCount + juiceCount + burgerTomCount + pizzaGaCount + chickenBuffaloCount + coffeeCount;
    }

    private void updateSummary() {
        long total = calculateTotal();
        tvCartSummary.setText("Bạn có " + getTotalItemCount() + " món trong giỏ hàng");
        tvTotalPrice.setText(new DecimalFormat("#,###").format(total) + "đ");
    }

    private long calculateTotal() {
        return (burgerCount*BURGER_PRICE) + (pizzaCount*PIZZA_PRICE) + (milkTeaCount*MILK_TEA_PRICE)
                + (chickenCount*CHICKEN_PRICE) + (pastaCount*PASTA_PRICE) + (sushiCount*SUSHI_PRICE)
                + (phoCount*PHO_PRICE) + (banhMiCount*BANH_MI_PRICE) + (riceCount*RICE_PRICE)
                + (juiceCount*JUICE_PRICE) + (burgerTomCount*BURGER_TOM_PRICE) + (pizzaGaCount*PIZZA_GA_PRICE)
                + (chickenBuffaloCount*CHICKEN_BUFFALO_PRICE) + (coffeeCount*COFFEE_PRICE);
    }

    private void saveOrderToHistory() {
        SharedPreferences userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentEmail = userPrefs.getString("current_email", "guest");

        // Lưu vào file history riêng của user
        SharedPreferences.Editor editor = getSharedPreferences("OrderHistory_" + currentEmail, MODE_PRIVATE).edit();

        String time = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(new Date());
        
        StringBuilder details = new StringBuilder();
        details.append("Time:").append(time).append("|");
        details.append("Total:").append(tvTotalPrice.getText()).append("|");
        
        if (burgerCount > 0) details.append("Burger Bò Phô Mai x").append(burgerCount).append(" - ").append(new DecimalFormat("#,###").format(burgerCount * BURGER_PRICE)).append("đ;");
        if (pizzaCount > 0) details.append("Pizza Hải Sản x").append(pizzaCount).append(" - ").append(new DecimalFormat("#,###").format(pizzaCount * PIZZA_PRICE)).append("đ;");
        if (milkTeaCount > 0) details.append("Trà Sữa Trân Châu x").append(milkTeaCount).append(" - ").append(new DecimalFormat("#,###").format(milkTeaCount * MILK_TEA_PRICE)).append("đ;");
        if (chickenCount > 0) details.append("Gà Rán Giòn Cay x").append(chickenCount).append(" - ").append(new DecimalFormat("#,###").format(chickenCount * CHICKEN_PRICE)).append("đ;");
        if (pastaCount > 0) details.append("Mì Ý Sốt Bò Bằm x").append(pastaCount).append(" - ").append(new DecimalFormat("#,###").format(pastaCount * PASTA_PRICE)).append("đ;");
        if (sushiCount > 0) details.append("Sushi Thập Cẩm x").append(sushiCount).append(" - ").append(new DecimalFormat("#,###").format(sushiCount * SUSHI_PRICE)).append("đ;");
        if (phoCount > 0) details.append("Phở Bò Tái Lăn x").append(phoCount).append(" - ").append(new DecimalFormat("#,###").format(phoCount * PHO_PRICE)).append("đ;");
        if (banhMiCount > 0) details.append("Bánh Mì Thịt Nướng x").append(banhMiCount).append(" - ").append(new DecimalFormat("#,###").format(banhMiCount * BANH_MI_PRICE)).append("đ;");
        if (riceCount > 0) details.append("Cơm Tấm Sườn Bì Chả x").append(riceCount).append(" - ").append(new DecimalFormat("#,###").format(riceCount * RICE_PRICE)).append("đ;");
        if (juiceCount > 0) details.append("Nước Ép Cam Tươi x").append(juiceCount).append(" - ").append(new DecimalFormat("#,###").format(juiceCount * JUICE_PRICE)).append("đ;");
        if (burgerTomCount > 0) details.append("Burger Tôm Chiên Xù x").append(burgerTomCount).append(" - ").append(new DecimalFormat("#,###").format(burgerTomCount * BURGER_TOM_PRICE)).append("đ;");
        if (pizzaGaCount > 0) details.append("Pizza Gà Nướng x").append(pizzaGaCount).append(" - ").append(new DecimalFormat("#,###").format(pizzaGaCount * PIZZA_GA_PRICE)).append("đ;");
        if (chickenBuffaloCount > 0) details.append("Cánh Gà Buffalo x").append(chickenBuffaloCount).append(" - ").append(new DecimalFormat("#,###").format(chickenBuffaloCount * CHICKEN_BUFFALO_PRICE)).append("đ;");
        if (coffeeCount > 0) details.append("Cà Phê Sữa Đá x").append(coffeeCount).append(" - ").append(new DecimalFormat("#,###").format(coffeeCount * COFFEE_PRICE)).append("đ;");

        editor.putString(String.valueOf(System.currentTimeMillis()), details.toString());
        editor.apply();
    }

    private void clearCart() {
        burgerCount = pizzaCount = milkTeaCount = chickenCount = pastaCount = sushiCount = phoCount = banhMiCount = riceCount = juiceCount = burgerTomCount = pizzaGaCount = chickenBuffaloCount = coffeeCount = 0;
        sendDataBack();
    }

    private void sendDataBack() {
        Intent data = new Intent();
        data.putExtra("BURGER_COUNT", burgerCount);
        data.putExtra("PIZZA_COUNT", pizzaCount);
        data.putExtra("MILK_TEA_COUNT", milkTeaCount);
        data.putExtra("CHICKEN_COUNT", chickenCount);
        data.putExtra("PASTA_COUNT", pastaCount);
        data.putExtra("SUSHI_COUNT", sushiCount);
        data.putExtra("PHO_COUNT", phoCount);
        data.putExtra("BANH_MI_COUNT", banhMiCount);
        data.putExtra("RICE_COUNT", riceCount);
        data.putExtra("JUICE_COUNT", juiceCount);
        data.putExtra("BURGER_TOM_COUNT", burgerTomCount);
        data.putExtra("PIZZA_GA_COUNT", pizzaGaCount);
        data.putExtra("CHICKEN_BUFFALO_COUNT", chickenBuffaloCount);
        data.putExtra("COFFEE_COUNT", coffeeCount);
        setResult(RESULT_OK, data);
        finish();
    }
}
