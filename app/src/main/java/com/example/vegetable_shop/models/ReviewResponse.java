package com.example.vegetable_shop.models;

import java.util.List;

public class ReviewResponse {
    private boolean success;
    private int product_id;
    private String message;
    private Review review; // khi thêm review mới trả về 1 review
    private List<Review> reviews; // khi load danh sách trả về nhiều review

    public boolean isSuccess() { return success; }
    public int getProduct_id() { return product_id; }
    public String getMessage() { return message; }
    public Review getReview() { return review; }
    public List<Review> getReviews() { return reviews; }
}
