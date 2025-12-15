package com.example.loginactivity;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<Review> reviewList;
    private final String currentUserId;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy.MM.dd", Locale.KOREA);

    public ReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
        // 현재 로그인된 사용자 ID를 가져옴
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            this.currentUserId = "unknown_user";
        }
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.review_item, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);

        // 후기 작성자에 따라 텍스트와 프로필 설정
        if (review.getWriterUid().equals(currentUserId)) {
            // 내가 쓴 후기 - 프로필 숨김(사진, 닉네임)
            holder.profileImage.setVisibility(View.GONE);
            holder.reviewerNickname.setVisibility(View.GONE);
            holder.myReviewTitle.setVisibility(View.VISIBLE);
            holder.myReviewTitle.setText(review.getTargetNickname() + "님에게 남긴 후기");
        } else {
            // 받은 후기 - 프로필 보임
            holder.profileImage.setVisibility(View.VISIBLE);
            holder.reviewerNickname.setVisibility(View.VISIBLE);
            holder.myReviewTitle.setVisibility(View.GONE);
            holder.reviewerNickname.setText(review.getWriterNickname());

            // Picasso로 이미지 로드
            if (review.getWriterProfileUrl() != null) {
                Picasso.get().load(review.getWriterProfileUrl()).into(holder.profileImage);
            } else {
                holder.profileImage.setImageResource(R.drawable.profile_img);
            }
        }

        // 별점 설정
        float rating = review.getRating();
        holder.ratingBar.setRating(review.getRating());

        // 별점 점수 텍스트로 표시
        holder.rating_score.setText(String.format(Locale.getDefault(), "%.1f", rating));

        // 내용 및 날짜 설정
        holder.reviewContent.setText(review.getContent());
        if (review.getTimestamp() != null) {
            holder.reviewDate.setText(dateFormat.format(review.getTimestamp()));
        }

        // 상단의 방 정보 누르면 해당 방 상세 페이지로 이동함
        holder.roomInfoLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (review.getRoomId() != null) {
                    Toast.makeText(v.getContext(), "방 상세 페이지로 이동 (ID: " + review.getRoomId() + ")", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(v.getContext(), ListingDetailActivity.class);
                    intent.putExtra("roomId", review.getRoomId());
                    v.getContext().startActivity(intent);
                } else {
                    Toast.makeText(v.getContext(), "방 정보가 없습니다.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    // 뷰 홀더
    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        RatingBar ratingBar;
        TextView reviewContent;
        TextView reviewDate;
        TextView rating_score;
        TextView reviewerNickname;
        TextView myReviewTitle;
        LinearLayout roomInfoLayout;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.reviewer_profile);
            ratingBar = itemView.findViewById(R.id.rating_bar_review);
            reviewContent = itemView.findViewById(R.id.review_content);
            reviewDate = itemView.findViewById(R.id.review_date);
            rating_score = itemView.findViewById(R.id.tv_rating);
            reviewerNickname = itemView.findViewById(R.id.reviewer_nickname);
            myReviewTitle = itemView.findViewById(R.id.my_review_title);
            roomInfoLayout = itemView.findViewById(R.id.room_info_layout);

        }
    }
}