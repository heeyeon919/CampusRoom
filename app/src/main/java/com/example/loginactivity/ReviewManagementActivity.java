package com.example.loginactivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ReviewManagementActivity extends AppCompatActivity {

    private static final String TAG = "ReviewManagement";

    private RecyclerView recyclerView;
    private ReviewAdapter reviewAdapter;
    private List<Review> allReview; // 전체 리뷰 목록 (DB에서 로드)
    private List<Review> filteredReview; // 필터링된 목록(내 후기/받은 후기)

    private Button btnMyReview;
    private Button btnReceivedReview;

    // 현재 필터 상태 (true - 내 후기, false - 받은 후기)
    private boolean showMyReviews = true;

    private FirebaseFirestore db;
    private String currentUserId;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.review_management);

        // Firebase 초기화
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            currentUserId = user.getUid();
        } else {
            // 로그인 안 된 경우
            currentUserId = "temp_user_id";
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish(); // 실제로는 로그인 화면으로 이동
        }

        // View 초기화
        btnBack = findViewById(R.id.btnBack);
        btnMyReview = findViewById(R.id.btn_my_review);
        btnReceivedReview = findViewById(R.id.btn_received_review);
        recyclerView = findViewById(R.id.review_recyclerview);

        // 뒤로가기 버튼 리스너
        btnBack.setOnClickListener(v -> finish());

        // RecyclerView 설정
        allReview = new ArrayList<>();
        filteredReview = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(filteredReview);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(reviewAdapter);

        // '내 후기' 버튼 리스너
        btnMyReview.setOnClickListener(v -> {
            showMyReviews = true;
            updateButtonStyle();
            filterReview();
        });

        // '받은 후기' 버튼 리스너
        btnReceivedReview.setOnClickListener(v -> {
            showMyReviews = false;
            updateButtonStyle();
            filterReview();
        });

        // 초기 상태 설정
        updateButtonStyle();

        // 데이터 로드
        loadReviews();
    }

    private void updateButtonStyle() {
        if (showMyReviews) {
            // '내 후기' 버튼 선택됨
            btnMyReview.setBackgroundResource(R.drawable.button_selected);
            btnReceivedReview.setBackgroundResource(R.drawable.button_unselected);
        } else {
            // '받은 후기' 버튼 선택됨
            btnReceivedReview.setBackgroundResource(R.drawable.button_selected);
            btnMyReview.setBackgroundResource(R.drawable.button_unselected);
        }
    }

    private void loadReviews() {
        if (currentUserId == null) return;

        CollectionReference reviewsRef = db.collection("reviews");

        // 내가 쓴 후기 가져오기
        reviewsRef.whereEqualTo("writerUid", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allReview.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Review review = doc.toObject(Review.class);
                        if (review != null) {
                            allReview.add(review);
                        }
                    }

                    // 내가 받은 후기 가져오기
                    reviewsRef.whereEqualTo("targetUid", currentUserId)
                            .get()
                            .addOnSuccessListener(snapshots -> {
                                for (DocumentSnapshot doc : snapshots) {
                                    Review r = doc.toObject(Review.class);

                                    // 중복 제거
                                    boolean exists = false;
                                    for (Review existing : allReview) {
                                        if (existing.getReviewId() != null && existing.getReviewId().equals(r.getReviewId())) {
                                            exists = true;
                                            break;
                                        }
                                    }

                                    if (r != null && !exists) {
                                        allReview.add(r);
                                    }
                                }
                                // 모든 데이터 로드 후 필터링 실행
                                filterReview();
                            });
                })
                .addOnFailureListener(e -> Log.e(TAG, "데이터 로드 실패", e));
    }

    private void filterReview() {
        filteredReview.clear();
        for (Review review : allReview) {
            if (showMyReviews) {
                // 내 후기 (작성자가 나)
                if (review.getWriterUid().equals(currentUserId)) {
                    filteredReview.add(review);
                }
            } else {
                // 받은 후기 (대상자가 나)
                if (review.getTargetUid().equals(currentUserId)) {
                    filteredReview.add(review);
                }
            }
        }
        reviewAdapter.notifyDataSetChanged();
    }
}