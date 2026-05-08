package com.example.didong;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private int totalItems = 0;
    private long totalPrice = 0;
    private TextView tvCartInfo;
    private TextView tvSectionTitle;
    
    private int burgerCount = 0, pizzaCount = 0, milkTeaCount = 0, chickenCount = 0, pastaCount = 0;
    private int sushiCount = 0, phoCount = 0, banhMiCount = 0, riceCount = 0, juiceCount = 0;
    private int burgerTomCount = 0, pizzaGaCount = 0, chickenBuffaloCount = 0, coffeeCount = 0;

    private final long BURGER_PRICE = 75000, PIZZA_PRICE = 159000, MILK_TEA_PRICE = 45000, CHICKEN_PRICE = 50000;
    private final long PASTA_PRICE = 85000, SUSHI_PRICE = 120000, PHO_PRICE = 55000, BANH_MI_PRICE = 30000;
    private final long RICE_PRICE = 45000, JUICE_PRICE = 25000, BURGER_TOM_PRICE = 80000;
    private final long PIZZA_GA_PRICE = 145000, CHICKEN_BUFFALO_PRICE = 65000, COFFEE_PRICE = 30000;

    private List<MaterialCardView> foodCards = new ArrayList<>();

    private final ActivityResultLauncher<Intent> cartLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    burgerCount = data.getIntExtra("BURGER_COUNT", 0);
                    pizzaCount = data.getIntExtra("PIZZA_COUNT", 0);
                    milkTeaCount = data.getIntExtra("MILK_TEA_COUNT", 0);
                    chickenCount = data.getIntExtra("CHICKEN_COUNT", 0);
                    pastaCount = data.getIntExtra("PASTA_COUNT", 0);
                    sushiCount = data.getIntExtra("SUSHI_COUNT", 0);
                    phoCount = data.getIntExtra("PHO_COUNT", 0);
                    banhMiCount = data.getIntExtra("BANH_MI_COUNT", 0);
                    riceCount = data.getIntExtra("RICE_COUNT", 0);
                    juiceCount = data.getIntExtra("JUICE_COUNT", 0);
                    burgerTomCount = data.getIntExtra("BURGER_TOM_COUNT", 0);
                    pizzaGaCount = data.getIntExtra("PIZZA_GA_COUNT", 0);
                    chickenBuffaloCount = data.getIntExtra("CHICKEN_BUFFALO_COUNT", 0);
                    coffeeCount = data.getIntExtra("COFFEE_COUNT", 0);
                    recalculateCartSummary();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvCartInfo = findViewById(R.id.tvCartInfo);
        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        ChipGroup chipGroupCategory = findViewById(R.id.chipGroupCategory);
        ImageButton btnProfile = findViewById(R.id.btnProfile);

        int[] cardIds = {R.id.cardFood1, R.id.cardFood2, R.id.cardFood3, R.id.cardFood4, R.id.cardFood5, 
                         R.id.cardFood6, R.id.cardFood7, R.id.cardFood8, R.id.cardFood9, R.id.cardFood10,
                         R.id.cardFood11, R.id.cardFood12, R.id.cardFood13, R.id.cardFood14};
        for (int id : cardIds) {
            MaterialCardView card = findViewById(id);
            if (card != null) foodCards.add(card);
        }

        setupAddButtons();

        // Mở trang cá nhân và lịch sử
        if (btnProfile != null) {
            btnProfile.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
            });
        }

        if (chipGroupCategory != null) {
            chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.isEmpty()) return;
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chipAll) { filterFood("all"); tvSectionTitle.setText("Tất Cả Các Món"); }
                else if (checkedId == R.id.chipPizza) { filterFood("pizza"); tvSectionTitle.setText("Danh mục: Pizza"); }
                else if (checkedId == R.id.chipBurger) { filterFood("burger"); tvSectionTitle.setText("Danh mục: Burger"); }
                else if (checkedId == R.id.chipGaran) { filterFood("garan"); tvSectionTitle.setText("Danh mục: Gà rán"); }
                else if (checkedId == R.id.chipMonA) { filterFood("mona"); tvSectionTitle.setText("Danh mục: Món Á"); }
                else if (checkedId == R.id.chipMonAu) { filterFood("monau"); tvSectionTitle.setText("Danh mục: Món Âu"); }
                else if (checkedId == R.id.chipDoUong) { filterFood("douong"); tvSectionTitle.setText("Danh mục: Đồ uống"); }
            });
        }

        MaterialCardView btnViewCart = findViewById(R.id.btnViewCart);
        if (btnViewCart != null) {
            btnViewCart.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, CartActivity.class);
                intent.putExtra("BURGER_COUNT", burgerCount);
                intent.putExtra("PIZZA_COUNT", pizzaCount);
                intent.putExtra("MILK_TEA_COUNT", milkTeaCount);
                intent.putExtra("CHICKEN_COUNT", chickenCount);
                intent.putExtra("PASTA_COUNT", pastaCount);
                intent.putExtra("SUSHI_COUNT", sushiCount);
                intent.putExtra("PHO_COUNT", phoCount);
                intent.putExtra("BANH_MI_COUNT", banhMiCount);
                intent.putExtra("RICE_COUNT", riceCount);
                intent.putExtra("JUICE_COUNT", juiceCount);
                intent.putExtra("BURGER_TOM_COUNT", burgerTomCount);
                intent.putExtra("PIZZA_GA_COUNT", pizzaGaCount);
                intent.putExtra("CHICKEN_BUFFALO_COUNT", chickenBuffaloCount);
                intent.putExtra("COFFEE_COUNT", coffeeCount);
                cartLauncher.launch(intent);
            });
        }
    }

    private void setupAddButtons() {
        if (findViewById(R.id.btnAdd1) != null) findViewById(R.id.btnAdd1).setOnClickListener(v -> { burgerCount++; recalculateCartSummary(); showToast("Burger Bò Phô Mai"); });
        if (findViewById(R.id.btnAdd2) != null) findViewById(R.id.btnAdd2).setOnClickListener(v -> { pizzaCount++; recalculateCartSummary(); showToast("Pizza Hải Sản"); });
        if (findViewById(R.id.btnAdd3) != null) findViewById(R.id.btnAdd3).setOnClickListener(v -> { milkTeaCount++; recalculateCartSummary(); showToast("Trà Sữa Trân Châu"); });
        if (findViewById(R.id.btnAdd4) != null) findViewById(R.id.btnAdd4).setOnClickListener(v -> { chickenCount++; recalculateCartSummary(); showToast("Gà Rán Giòn Cay"); });
        if (findViewById(R.id.btnAdd5) != null) findViewById(R.id.btnAdd5).setOnClickListener(v -> { pastaCount++; recalculateCartSummary(); showToast("Mì Ý Sốt Bò Bằm"); });
        if (findViewById(R.id.btnAdd6) != null) findViewById(R.id.btnAdd6).setOnClickListener(v -> { sushiCount++; recalculateCartSummary(); showToast("Sushi Thập Cẩm"); });
        if (findViewById(R.id.btnAdd7) != null) findViewById(R.id.btnAdd7).setOnClickListener(v -> { phoCount++; recalculateCartSummary(); showToast("Phở Bò Tái Lăn"); });
        if (findViewById(R.id.btnAdd8) != null) findViewById(R.id.btnAdd8).setOnClickListener(v -> { banhMiCount++; recalculateCartSummary(); showToast("Bánh Mì Thịt Nướng"); });
        if (findViewById(R.id.btnAdd9) != null) findViewById(R.id.btnAdd9).setOnClickListener(v -> { riceCount++; recalculateCartSummary(); showToast("Cơm Tấm Sườn Bì Chả"); });
        if (findViewById(R.id.btnAdd10) != null) findViewById(R.id.btnAdd10).setOnClickListener(v -> { juiceCount++; recalculateCartSummary(); showToast("Nước Ép Cam Tươi"); });
        if (findViewById(R.id.btnAdd11) != null) findViewById(R.id.btnAdd11).setOnClickListener(v -> { burgerTomCount++; recalculateCartSummary(); showToast("Burger Tôm Chiên Xù"); });
        if (findViewById(R.id.btnAdd12) != null) findViewById(R.id.btnAdd12).setOnClickListener(v -> { pizzaGaCount++; recalculateCartSummary(); showToast("Pizza Gà Nướng Mật Ong"); });
        if (findViewById(R.id.btnAdd13) != null) findViewById(R.id.btnAdd13).setOnClickListener(v -> { chickenBuffaloCount++; recalculateCartSummary(); showToast("Cánh Gà Buffalo"); });
        if (findViewById(R.id.btnAdd14) != null) findViewById(R.id.btnAdd14).setOnClickListener(v -> { coffeeCount++; recalculateCartSummary(); showToast("Cà Phê Sữa Đá"); });
    }

    private void filterFood(String tag) {
        for (MaterialCardView card : foodCards) {
            if (card == null) continue;
            if (tag.equals("all") || tag.equals(card.getTag())) {
                card.setVisibility(View.VISIBLE);
            } else {
                card.setVisibility(View.GONE);
            }
        }
    }

    private void showToast(String name) {
        Toast.makeText(this, "Đã thêm " + name + " vào giỏ hàng", Toast.LENGTH_SHORT).show();
    }

    private void recalculateCartSummary() {
        totalItems = burgerCount + pizzaCount + milkTeaCount + chickenCount + pastaCount + sushiCount + phoCount + banhMiCount + riceCount + juiceCount + burgerTomCount + pizzaGaCount + chickenBuffaloCount + coffeeCount;
        totalPrice = (burgerCount * BURGER_PRICE) + (pizzaCount * PIZZA_PRICE) + (milkTeaCount * MILK_TEA_PRICE) 
                    + (chickenCount * CHICKEN_PRICE) + (pastaCount * PASTA_PRICE) + (sushiCount * SUSHI_PRICE)
                    + (phoCount * PHO_PRICE) + (banhMiCount * BANH_MI_PRICE) + (riceCount * RICE_PRICE)
                    + (juiceCount * JUICE_PRICE) + (burgerTomCount * BURGER_TOM_PRICE) + (pizzaGaCount * PIZZA_GA_PRICE)
                    + (chickenBuffaloCount * CHICKEN_BUFFALO_PRICE) + (coffeeCount * COFFEE_PRICE);
        updateCartUI();
    }

    private void updateCartUI() {
        DecimalFormat formatter = new DecimalFormat("#,###");
        String formattedPrice = formatter.format(totalPrice) + "đ";
        tvCartInfo.setText(totalItems + " món | " + formattedPrice);
    }
}
