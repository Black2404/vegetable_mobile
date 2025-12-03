package com.example.vegetable_shop.models;

public class Review {
    private int id;
    private int user_id;
    private int product_id;
    private int rating;
    private String comment;
    private User user; // 🔹 Quan hệ user

    // ✅ Getter & Setter
    public int getId() {
        return id;
    }

    public int getUser_id() {
        return user_id;
    }

    // ✅ Thêm hàm tiện cho Adapter
    public int getUserId() {
        return user_id;
    }

    public int getProduct_id() {
        return product_id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public User getUser() {
        return user;
    }

    // ✅ Trả về tên user tiện cho hiển thị
    public String getUserName() {
        return user != null ? user.getName() : "Ẩn danh";
    }
}
