package com.example.loginactivity;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.UUID;

public class ReviewActivity extends AppCompatActivity {

    private LinearLayout ratingInitialLayout;
    private LinearLayout reviewInputLayout;
    private RatingBar ratingBar;
    private RatingBar ratingBarSmall;
    private EditText reviewText;
    private TextView charCount;
    private TextView tv_partnerNickname;
    private TextView reviewPrompt;
    private Button submitBtn;
    private ImageView partnerProfile;
    private ImageView partnerProfileSmall;
    private Toolbar toolbar;
    private LinearLayout roomInfoLayout;
    private String roomId;
    private ImageView btnBack;

    private String partnerNickname = "수정이"; // Intent로 받아올 닉네임 데이터
    private final FirebaseAuth auth = FirebaseAuth.getInstance(); // Firebase Auth 인스턴스

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // view 초기화
        ratingInitialLayout = findViewById(R.id.rating_initial_layout);
        reviewInputLayout = findViewById(R.id.review_input_layout);
        ratingBar = findViewById(R.id.rating_bar);
        ratingBarSmall = findViewById(R.id.rating_bar_small);
        reviewText = findViewById(R.id.review_text);
        charCount = findViewById(R.id.char_count);
        tv_partnerNickname = findViewById(R.id.partner_nickname);
        reviewPrompt = findViewById(R.id.review_prompt);
        submitBtn = findViewById(R.id.submit_btn);
        partnerProfile = findViewById(R.id.partner_profile);
        partnerProfileSmall = findViewById(R.id.partner_profile_small);
        roomInfoLayout = findViewById(R.id.room_info_layout);
        roomId = getIntent().getStringExtra("roomId");
        btnBack = findViewById(R.id.btnBack);


        setSupportActionBar(toolbar); // 툴바를 시스템 액션바로 설정

        roomId = getIntent().getStringExtra("roomId");

        // 뒤로가기 버튼 클릭 리스너
        btnBack.setOnClickListener(v -> finish());

        // 안내문구에 Intent로 받은 닉네임 설정
        reviewPrompt.setText(partnerNickname + "님의 후기를 남겨주세요.");

        // 큰 별점 리스너
        ratingBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if (fromUser && rating > 0) {
                    showReviewInputLayout(rating);
                }
            }
        });

        // 작은 별점 리스너
        ratingBarSmall.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if (fromUser) {
                    ReviewActivity.this.ratingBar.setRating(rating);
                }
            }
        });

        // 글자 수 카운터
        reviewText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                charCount.setText(s.length() + "/200");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 제출 버튼
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitReview();
            }
        });
    }

    // 별점 입력 후 리뷰 입력 화면으로 전환
    private void showReviewInputLayout(float rating) {
        ratingBarSmall.setRating(rating);

        // 애니메이션
        ratingInitialLayout.animate()
                .alpha(0f)
                .setDuration(200)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        ratingInitialLayout.setVisibility(View.GONE);
                        reviewInputLayout.setVisibility(View.VISIBLE);
                        reviewInputLayout.setAlpha(0f);
                        reviewInputLayout.animate()
                                .alpha(1f)
                                .setDuration(200)
                                .start();
                    }
                })
                .start();
    }

    // 후기 제출
    private void submitReview() {
        float rating = ratingBarSmall.getRating();
        String reviewContent = reviewText.getText().toString().trim();
        String currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        FirebaseUser currentUser = auth.getCurrentUser();

        if (rating == 0) {
            Toast.makeText(this, "별점을 선택해주세요", Toast.LENGTH_SHORT).show();
            return;
        }
        if (reviewContent.isEmpty()) {
            Toast.makeText(this, "후기를 작성해주세요", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentUserId == null || roomId == null) {
            Toast.makeText(this, "로그인 또는 방 정보가 누락되었습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        String reviewId = UUID.randomUUID().toString(); // 랜덤 리뷰 ID 생성
        String writerUid = currentUser.getUid();

        // DB에서 가져온 작성자의 닉네임과 프로필 URL을 넣어야됨..
        String writerNickname = "나(작성자)";
        String writerProfileUrl = "https://example.com/my_profile.jpg"; // 임시 URL

        // DB에서 가져온 상대방의 UID와 프로필 URL 넣어야됨
        // 지금은 partnerNickname만 있어서 나머지는 임시값 사용함
        String targetUid = "target_user_uid"; // 대상자 UID (방 정보에서 가져와야 함)
        String targetNickname = partnerNickname;
        String targetProfileUrl = "https://example.com/partner_profile.jpg"; // 임시 URL

        Date timestamp = new Date(); // 현재 시간

        // review 객체 생성
        Review newReview = new Review(
                reviewId,
                writerUid,
                writerNickname,
                writerProfileUrl,
                targetUid,
                targetNickname,
                reviewContent,
                rating,
                timestamp,
                roomId
        );

        // Firestore에 저장
        FirebaseFirestore.getInstance().collection("reviews").document(reviewId)
                .set(newReview)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "후기가 등록되었습니다", Toast.LENGTH_SHORT).show();
                    finish(); // 작성 후 화면 종료
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "후기 등록 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // 후기 작성 도중에 뒤로가기 버튼 누르면 다이얼로그 뜸
    private void showExitConfirmationDialog() {
        // 작성된 내용이 있는지 확인
        boolean hasRating = ratingBar.getRating() > 0;
        boolean hasText = reviewText.getText() != null && reviewText.getText().length() > 0;

        // 작성된 내용 없으면 바로 종료
        if (!hasRating && !hasText) {
            finish();
            return;
        }

        // 후기 작성 중 나가기 다이얼로그 설정
        new AlertDialog.Builder(this)
                .setTitle("아직 작성 중인 후기가 있습니다.\n작성을 취소하고 나가시겠습니까?")
                .setMessage("지금까지 작성한 후기는 저장되지 않습니다")

                // 나가기 버튼
                .setPositiveButton("나가기", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })

                // 계속 작성하기 버튼
                .setNegativeButton("계속 작성하기", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss(); // 다이얼로그만 닫고 작성 화면 유지
                    }
                })
                .show();
    }

}