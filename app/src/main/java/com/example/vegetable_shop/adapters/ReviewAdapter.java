package com.example.vegetable_shop.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vegetable_shop.R;
import com.example.vegetable_shop.models.Review;
import com.example.vegetable_shop.models.ReviewResponse;
import com.example.vegetable_shop.network.ApiClient;
import com.example.vegetable_shop.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private final List<Review> list;
    private final int currentUserId; // Dùng int để so sánh trực tiếp
    private final String token;

    public ReviewAdapter(List<Review> list, int currentUserId, String token) {
        this.list = list;
        this.currentUserId = currentUserId;
        this.token = token;
    }

    @NonNull
    @Override
    public ReviewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewAdapter.ViewHolder holder, int position) {
        Review r = list.get(position);

        holder.txtUser.setText(r.getUserName());
        holder.txtComment.setText(r.getComment());
        holder.ratingBar.setRating(r.getRating());

        // Nếu là đánh giá của chính user thì hiện nút xóa
        if (r.getUserId() == currentUserId) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> deleteReview(holder, r.getId(), position));
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    private void deleteReview(ViewHolder holder, int reviewId, int pos) {
        ApiService api = ApiClient.getApiService();

        api.deleteReview("Bearer " + token, reviewId).enqueue(new Callback<ReviewResponse>() {
            @Override
            public void onResponse(@NonNull Call<ReviewResponse> call, @NonNull Response<ReviewResponse> response) {
                if (response.isSuccessful()) {
                    list.remove(pos);
                    notifyItemRemoved(pos);
                    Toast.makeText(holder.itemView.getContext(), "Đã xóa đánh giá", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(holder.itemView.getContext(), "Lỗi khi xóa đánh giá", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ReviewResponse> call, @NonNull Throwable t) {
                Toast.makeText(holder.itemView.getContext(), "Xóa thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtUser, txtComment;
        RatingBar ratingBar;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtUser = itemView.findViewById(R.id.txtUser);
            txtComment = itemView.findViewById(R.id.txtComment);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
