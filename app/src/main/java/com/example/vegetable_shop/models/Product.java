package com.example.vegetable_shop.models;

import java.util.List;

public class Product {
    private int id;
    private String name;
    private String description;
    private double price;
    private String image;
    private List<Review> reviews;

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getImage() { return image; }
    public List<Review> getReviews() { return reviews; }
}
