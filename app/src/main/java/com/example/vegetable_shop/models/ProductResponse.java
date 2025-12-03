package com.example.vegetable_shop.models;

import java.util.List;

public class ProductResponse {
    private List<Product> data;
    private int current_page;
    private int last_page;
    private int total;

    public List<Product> getData() {
        return data;
    }

    public int getCurrentPage() {
        return current_page;
    }

    public int getLastPage() {
        return last_page;
    }

    public int getTotal() {
        return total;
    }
}
