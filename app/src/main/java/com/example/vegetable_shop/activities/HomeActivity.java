package com.example.vegetable_shop.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vegetable_shop.R;
import com.example.vegetable_shop.adapters.ProductAdapter;
import com.example.vegetable_shop.models.Product;
import com.example.vegetable_shop.models.ProductResponse;
import com.example.vegetable_shop.network.ApiClient;
import com.example.vegetable_shop.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {
    private ImageButton btnMenu;
    private RecyclerView rvProducts;
    private boolean isLoggedIn = false; // trạng thái đăng nhập

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnMenu = findViewById(R.id.btnMenu);
        rvProducts = findViewById(R.id.rvProducts);

        // Lấy trạng thái đăng nhập từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        // Cài đặt RecyclerView 2 cột
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));

        // Gọi API lấy sản phẩm nổi bật
        loadHomeProducts();

        // Menu popup
        btnMenu.setOnClickListener(v -> showPopupMenu(v));
    }

    // Hàm tải sản phẩm nổi bật
    private void loadHomeProducts() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getHomeProducts().enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body().getData();
                    ProductAdapter adapter = new ProductAdapter(HomeActivity.this, products);
                    rvProducts.setAdapter(adapter);
                } else {
                    Toast.makeText(HomeActivity.this, "Không tải được dữ liệu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Lỗi kết nối server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Hàm hiển thị popup menu (tùy theo trạng thái đăng nhập)
    private void showPopupMenu(android.view.View v) {
        PopupMenu popup = new PopupMenu(this, v);

        if (isLoggedIn) {
            popup.getMenuInflater().inflate(R.menu.menu_user, popup.getMenu());
        } else {
            popup.getMenuInflater().inflate(R.menu.menu_guest, popup.getMenu());
        }

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Toast.makeText(HomeActivity.this, "Đang ở trang chủ", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.nav_products) {
                startActivity(new Intent(HomeActivity.this, ProductListActivity.class));
                return true;
            }

            if (!isLoggedIn) {
                // Nếu chưa đăng nhập
                if (id == R.id.nav_register) {
                    startActivity(new Intent(HomeActivity.this, RegisterActivity.class));
                    return true;
                } else if (id == R.id.nav_login) {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                    return true;
                }
            } else {
                // Nếu đã đăng nhập
                if (id == R.id.nav_profile) {
                    startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                    return true;
                } else if (id == R.id.nav_logout) {
                    logoutUser();
                    return true;
                }
            }

            return false;
        });

        popup.show();
    }

    // Hàm đăng xuất
    private void logoutUser() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();

        Toast.makeText(this, "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();

        // Quay lại HomeActivity ở trạng thái khách
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
