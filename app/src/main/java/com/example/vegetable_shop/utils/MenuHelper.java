package com.example.vegetable_shop.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import com.example.vegetable_shop.R;
import com.example.vegetable_shop.activities.HomeActivity;
import com.example.vegetable_shop.activities.LoginActivity;
import com.example.vegetable_shop.activities.ProductListActivity;
import com.example.vegetable_shop.activities.ProfileActivity;
import com.example.vegetable_shop.activities.RegisterActivity;

public class MenuHelper {

    public static void setupMenu(Context context, ImageButton btnMenu) {
        btnMenu.setOnClickListener(v -> showMenu(context, v));
    }

    public static void showMenu(Context context, View anchor) {
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        PopupMenu popup = new PopupMenu(context, anchor);
        MenuInflater inflater = popup.getMenuInflater();

        if (isLoggedIn) {
            inflater.inflate(R.menu.menu_user, popup.getMenu());
        } else {
            inflater.inflate(R.menu.menu_guest, popup.getMenu());
        }

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            // Trang chủ
            if (id == R.id.nav_home) {
                context.startActivity(new Intent(context, HomeActivity.class));
                return true;
            }

            // Danh sách sản phẩm
            if (id == R.id.nav_products) {
                context.startActivity(new Intent(context, ProductListActivity.class));
                return true;
            }

            if (!isLoggedIn) {
                // Khi chưa đăng nhập
                if (id == R.id.nav_register) {
                    context.startActivity(new Intent(context, RegisterActivity.class));
                    return true;
                } else if (id == R.id.nav_login) {
                    context.startActivity(new Intent(context, LoginActivity.class));
                    return true;
                }
            } else {
                // Khi đã đăng nhập
                if (id == R.id.nav_profile) {
                    context.startActivity(new Intent(context, ProfileActivity.class));
                    return true;
                } else if (id == R.id.nav_logout) {
                    logoutUser(context);
                    return true;
                }
            }

            return false;
        });

        popup.show();
    }

    private static void logoutUser(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();

        Toast.makeText(context, "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(context, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
