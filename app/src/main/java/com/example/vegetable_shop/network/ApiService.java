package com.example.vegetable_shop.network;

import com.example.vegetable_shop.models.LoginResponse;
import com.example.vegetable_shop.models.Product;
import com.example.vegetable_shop.models.ProductResponse;
import com.example.vegetable_shop.models.ProfileResponse;
import com.example.vegetable_shop.models.RegisterResponse;
import com.example.vegetable_shop.models.ReviewResponse;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("home")
    Call<ProductResponse> getHomeProducts();

    @GET("products")
    Call<ProductResponse> getAllProducts(
            @Query("page") int page,
            @Query("keyword") String keyword,
            @Query("price_range") String priceRange
    );

    @FormUrlEncoded
    @POST("register")
    Call<RegisterResponse> register(
            @Field("name") String name,
            @Field("email") String email,
            @Field("password") String password,
            @Field("password_confirmation") String confirmPassword
    );

    @FormUrlEncoded
    @POST("login")
    Call<LoginResponse> login(
            @Field("email") String email,
            @Field("password") String password
    );

    // Thông tin cá nhân
    @GET("profile")
    Call<ProfileResponse> getProfile(@Header("Authorization") String token);

    // Sủa thông tin cá nhân
    @FormUrlEncoded
    @POST("profile/update")
    Call<ProfileResponse> updateProfile(
            @Header("Authorization") String token,
            @Field("name") String name,
            @Field("address") String address,
            @Field("password") String password
    );

    @GET("product/{id}")
    Call<Product> getProductDetail(@Path("id") int id);

    // Lấy danh sách đánh giá
    @GET("products/{id}/reviews")
    Call<ReviewResponse> getReviews(@Path("id") int productId);

    // Thêm đánh giá (yêu cầu token)
    @FormUrlEncoded
    @POST("products/{id}/reviews")
    Call<ReviewResponse> addReview(
            @Header("Authorization") String token,
            @Path("id") int productId,
            @Field("comment") String comment,
            @Field("rating") int rating
    );

    // Xóa đánh giá (yêu cầu token)
    @DELETE("reviews/{id}")
    Call<ReviewResponse> deleteReview(
            @Header("Authorization") String token,
            @Path("id") int reviewId
    );
}
