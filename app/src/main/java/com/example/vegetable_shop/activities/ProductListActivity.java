package com.example.vegetable_shop.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vegetable_shop.R;
import com.example.vegetable_shop.adapters.ProductAdapter;
import com.example.vegetable_shop.models.Product;
import com.example.vegetable_shop.models.ProductResponse;
import com.example.vegetable_shop.network.ApiClient;
import com.example.vegetable_shop.network.ApiService;
import com.example.vegetable_shop.utils.MenuHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductListActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private ApiService apiService;

    private EditText edtSearch;
    private Spinner spPriceFilter;
    private Button btnSearch;
    private ImageButton btnMenu;

    private int currentPage = 1;
    private boolean isLoading = false;
    private boolean isLastPage = false;

    private String currentKeyword = "";
    private String currentPriceRange = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        rvProducts = findViewById(R.id.rvProducts);
        edtSearch = findViewById(R.id.edtSearch);
        spPriceFilter = findViewById(R.id.spPriceFilter);
        btnSearch = findViewById(R.id.btnSearch);
        btnMenu = findViewById(R.id.btnMenu);

        // menu chung
        MenuHelper.setupMenu(this, btnMenu);

        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        apiService = ApiClient.getClient().create(ApiService.class);

        // Gọi API lần đầu
        loadAllProducts(currentPage, "", "");

        // Phân trang
        rvProducts.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                GridLayoutManager layoutManager = (GridLayoutManager) recyclerView.getLayoutManager();

                if (!isLoading && !isLastPage && layoutManager != null &&
                        adapter != null && layoutManager.findLastVisibleItemPosition() == adapter.getItemCount() - 1) {
                    loadAllProducts(currentPage + 1, currentKeyword, currentPriceRange);
                }
            }
        });

        // Sự kiện nút tìm kiếm
        btnSearch.setOnClickListener(v -> {
            currentKeyword = edtSearch.getText().toString().trim();
            currentPriceRange = spPriceFilter.getSelectedItemPosition() == 0 ? "" :
                    String.valueOf(spPriceFilter.getSelectedItemPosition());

            currentPage = 1;
            isLastPage = false;
            loadAllProducts(currentPage, currentKeyword, currentPriceRange);
        });
    }

    // Gọi API Laravel (có tìm kiếm + lọc + phân trang)
    private void loadAllProducts(int page, String keyword, String priceRange) {
        isLoading = true;

        apiService.getAllProducts(page, keyword, priceRange).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> newProducts = response.body().getData();

                    if (page == 1) {
                        adapter = new ProductAdapter(ProductListActivity.this, newProducts);
                        rvProducts.setAdapter(adapter);
                    } else {
                        adapter.addProducts(newProducts);
                    }

                    currentPage = response.body().getCurrentPage();
                    isLastPage = (currentPage >= response.body().getLastPage());
                } else {
                    Toast.makeText(ProductListActivity.this, "Không có dữ liệu", Toast.LENGTH_SHORT).show();
                }
                isLoading = false;
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Toast.makeText(ProductListActivity.this, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
                isLoading = false;
            }
        });
    }
}
