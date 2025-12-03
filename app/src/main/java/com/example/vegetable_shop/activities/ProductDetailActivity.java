package com.example.vegetable_shop.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.vegetable_shop.R;
import com.example.vegetable_shop.adapters.ReviewAdapter;
import com.example.vegetable_shop.models.Product;
import com.example.vegetable_shop.models.Review;
import com.example.vegetable_shop.models.ReviewResponse;
import com.example.vegetable_shop.network.ApiClient;
import com.example.vegetable_shop.network.ApiService;
import com.example.vegetable_shop.utils.MenuHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {
    private RecyclerView rvReviews;
    private EditText edtComment;
    private RatingBar ratingBar;
    private Button btnAddReview;
    private LinearLayout layoutAddReview;
    private ReviewAdapter reviewAdapter;
    private int productId;
    private int userId = -1;
    private String token = null;
    private ImageView imgProduct;
    private TextView txtProductName, txtProductPrice, txtDescription;
    private ImageButton btnMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Ánh xạ
        imgProduct = findViewById(R.id.imgProduct);
        txtProductName = findViewById(R.id.txtProductName);
        txtProductPrice = findViewById(R.id.txtProductPrice);
        txtDescription = findViewById(R.id.txtDescription);
        rvReviews = findViewById(R.id.rvReviews);
        edtComment = findViewById(R.id.edtComment);
        ratingBar = findViewById(R.id.ratingBarInput);
        btnAddReview = findViewById(R.id.btnAddReview);
        layoutAddReview = findViewById(R.id.layoutAddReview);
        btnMenu = findViewById(R.id.btnMenu);

        // menu chung
        MenuHelper.setupMenu(this, btnMenu);

        rvReviews.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);
        token = prefs.getString("token", null);

        Log.d("USER_PREF", "userId=" + userId + ", token=" + token);

        productId = getIntent().getIntExtra("product_id", -1);

        loadProductDetail();
        loadReviews();

        // Hiển thị hoặc ẩn phần thêm đánh giá
        if (userId == -1 || token == null) {
            layoutAddReview.setVisibility(View.GONE);
        } else {
            layoutAddReview.setVisibility(View.VISIBLE);
            btnAddReview.setOnClickListener(v -> addReview());
        }
    }

    private void loadProductDetail() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getProductDetail(productId).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Product product = response.body();
                    txtProductName.setText(product.getName());
                    txtProductPrice.setText(product.getPrice() + " đ");
                    txtDescription.setText(product.getDescription());

                    Glide.with(ProductDetailActivity.this)
                            .load("http://10.0.2.2:8000/images/" + product.getImage())
                            .placeholder(R.drawable.placeholder)
                            .into(imgProduct);
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Không thể tải thông tin sản phẩm", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Lỗi khi tải sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadReviews() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getReviews(productId).enqueue(new Callback<ReviewResponse>() {
            @Override
            public void onResponse(Call<ReviewResponse> call, Response<ReviewResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Review> reviews = response.body().getReviews();
                    reviewAdapter = new ReviewAdapter(reviews, userId, token);

                    rvReviews.setAdapter(reviewAdapter);
                }
            }

            @Override
            public void onFailure(Call<ReviewResponse> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Lỗi tải đánh giá", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addReview() {
        String comment = edtComment.getText().toString().trim();
        int rating = (int) ratingBar.getRating();

        if (comment.isEmpty() || rating == 0) {
            Toast.makeText(this, "Vui lòng nhập nội dung và chọn số sao", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.addReview("Bearer " + token, productId, comment, rating).enqueue(new Callback<ReviewResponse>() {
            @Override
            public void onResponse(Call<ReviewResponse> call, Response<ReviewResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductDetailActivity.this, "Đã thêm đánh giá!", Toast.LENGTH_SHORT).show();
                    edtComment.setText("");
                    ratingBar.setRating(0);
                    loadReviews();
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Không thể thêm đánh giá", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ReviewResponse> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Lỗi server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
