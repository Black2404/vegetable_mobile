package com.example.vegetable_shop.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vegetable_shop.R;
import com.example.vegetable_shop.models.ProfileResponse;
import com.example.vegetable_shop.models.User;
import com.example.vegetable_shop.network.ApiClient;
import com.example.vegetable_shop.network.ApiService;
import com.example.vegetable_shop.utils.MenuHelper;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtAddress, edtPassword;
    private Button btnUpdate;
    private String token;
    private ImageButton btnMenu;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtAddress = findViewById(R.id.edtAddress);
        edtPassword = findViewById(R.id.edtPassword);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnMenu = findViewById(R.id.btnMenu);

        // menu chung
        MenuHelper.setupMenu(this, btnMenu);

        // Lấy token từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        token = prefs.getString("token", null);

        if (token == null) {
            Toast.makeText(this, "Vui lòng đăng nhập trước!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Tải thông tin người dùng
        loadProfile();

        // Sự kiện cập nhật
        btnUpdate.setOnClickListener(v -> updateProfile());
    }

    private void loadProfile() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getProfile("Bearer " + token).enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse body = response.body();
                    Log.e("PROFILE_RESPONSE", "Response: " + new Gson().toJson(body));

                    if (body.isStatus() && body.getData() != null) {
                        User user = body.getData();

                        // Gán dữ liệu vào các ô nhập
                        edtName.setText(user.getName());
                        edtEmail.setText(user.getEmail());
                        edtAddress.setText(user.getAddress() != null ? user.getAddress() : "");

                    } else {
                        Toast.makeText(ProfileActivity.this, body.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ProfileActivity.this, "Không thể tải thông tin người dùng!", Toast.LENGTH_SHORT).show();
                    Log.e("PROFILE_ERROR", "Error body: " + response.errorBody());
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Lỗi kết nối server!", Toast.LENGTH_SHORT).show();
                Log.e("PROFILE_FAILURE", "Error: ", t);
            }
        });
    }

    private void updateProfile() {
        String name = edtName.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.updateProfile("Bearer " + token, name, address, password)
                .enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                            Toast.makeText(ProfileActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                            edtPassword.setText("");
                        } else {
                            Toast.makeText(ProfileActivity.this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ProfileResponse> call, Throwable t) {
                        Toast.makeText(ProfileActivity.this, "Lỗi kết nối server!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
