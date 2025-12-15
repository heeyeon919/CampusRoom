
package com.example.loginactivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;

public class ListingDetailActivity extends AppCompatActivity {

    private Listing listing;

    // UI 변수
    private ViewPager2 vpPhotos;
    private TextView tvPhotoIndex;
    private TextView tvPriceMain, tvAddress, tvZipNo, tvMgmtFee, tvDepositAdjust;
    private TextView tvOneLine, tvRoomInfo, tvCampusInfo;
    private TextView tvContractInfo, tvMoveInDate, tvOptions, tvIntro, tvBottomPrice;
    private ImageView btnBack;
    private Button btnChat;

    // 추가: 찜 버튼, Firebase 관련
    private ImageButton btnFavorite;
    private boolean isFavorite = false;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listing_detail);

        // Firebase 초기화
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
        } else {
            currentUserId = null;
        }

        bindViews();

        // 1순위: 찜 목록/채팅방에서 넘어와서 ID만 있는 경우 (DB 조회 필요)
        String listingId = getIntent().getStringExtra("listingId");
        if (!TextUtils.isEmpty(listingId)) {
            loadById(listingId); // 시온님이 작성한 함수 호출
            return;
        }

        // 2순위: 홈 화면에서 넘어와서 데이터가 통째로 있는 경우
        listing = (Listing) getIntent().getSerializableExtra("listing");
        if (listing == null) {
            Toast.makeText(this, "방 정보가 없습니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 데이터가 이미 있으므로 바로 UI 세팅
        initUI();
    }

    // [시온님 작성] ID로 DB에서 방 정보 가져오기
    private void loadById(String listingId) {
        db.collection("listings")
                .document(listingId)
                .get()
                .addOnSuccessListener(doc -> {
                    listing = doc.toObject(Listing.class);
                    if (listing == null) {
                        Toast.makeText(this, "방 정보가 없습니다.", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    // ID가 누락될 수 있으니 수동으로 주입
                    listing.id = doc.getId();

                    // 데이터 로드 성공하면 UI 세팅
                    initUI();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "불러오기 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    // 화면 그리기 및 이벤트 연결 통합 함수
    private void initUI() {
        setupPhotos();
        bindDataToViews();
        setupEvents();
        checkFavoriteStatus(); // 찜 상태 확인 (하트 색칠하기)
    }

    private void bindViews() {
        vpPhotos = findViewById(R.id.vpPhotos);
        tvPhotoIndex = findViewById(R.id.tvPhotoIndex);

        tvPriceMain = findViewById(R.id.tvPriceMain);
        tvAddress = findViewById(R.id.tvAddress);
        tvZipNo = findViewById(R.id.tvZipNo);
        tvMgmtFee = findViewById(R.id.tvMgmtFee);
        tvDepositAdjust = findViewById(R.id.tvDepositAdjust);
        tvOneLine = findViewById(R.id.tvOneLine);
        tvRoomInfo = findViewById(R.id.tvRoomInfo);
        tvCampusInfo = findViewById(R.id.tvCampusInfo);
        tvContractInfo = findViewById(R.id.tvContractInfo);
        tvMoveInDate = findViewById(R.id.tvMoveInDate);
        tvOptions = findViewById(R.id.tvOptions);
        tvIntro = findViewById(R.id.tvIntro);
        tvBottomPrice = findViewById(R.id.tvBottomPrice);

        btnBack = findViewById(R.id.btnBack);
        btnChat = findViewById(R.id.btnChat);

        // [주의] 레이아웃 파일(xml)에 btn_favorite 아이디가 있어야 합니다!
        // 없으면 앱이 꺼질 수 있으니 xml 확인 필요
        btnFavorite = findViewById(R.id.btn_favorite);
    }

    private void setupPhotos() {
        if (listing.photos == null || listing.photos.isEmpty()) {
            tvPhotoIndex.setText("0 / 0");
            tvPhotoIndex.setAlpha(0.5f);
            return;
        }

        PhotoPagerAdapter adapter = new PhotoPagerAdapter(listing.photos);
        vpPhotos.setAdapter(adapter);

        tvPhotoIndex.setText("1 / " + listing.photos.size());
        vpPhotos.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                tvPhotoIndex.setText((position + 1) + " / " + listing.photos.size());
            }
        });
    }

    private void bindDataToViews() {
        String contract = safe(listing.contractType);
        String priceMain = Listing.formatPrice(listing);

        tvPriceMain.setText(priceMain);
        tvBottomPrice.setText(priceMain);

        // 주소 + 상세 + 우편번호
        StringBuilder addr = new StringBuilder();
        addr.append(safe(listing.address));

        if (!TextUtils.isEmpty(listing.addressDetail)) {
            addr.append(" ").append(listing.addressDetail);
        }
        if (!TextUtils.isEmpty(listing.zipNo)) {
            addr.append(" (우편번호: ").append(listing.zipNo).append(")");
        }
        tvAddress.setText(addr.toString());

        // 우편번호 표시/숨김
        if (!TextUtils.isEmpty(listing.zipNo)) {
            tvZipNo.setVisibility(View.VISIBLE);
            tvZipNo.setText("우편번호 : " + listing.zipNo);
        } else {
            tvZipNo.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(listing.mgmtFee)) {
            tvMgmtFee.setText("관리비 : " + listing.mgmtFee + "만원");
        } else {
            tvMgmtFee.setText("관리비 없음");
        }

        tvDepositAdjust.setText(listing.depositAdjustable ? "보증금 조정 가능" : "보증금 조정 불가");
        tvOneLine.setText(safe(listing.oneLine));

        // 방 정보 조합
        StringBuilder roomInfo = new StringBuilder();
        if (!TextUtils.isEmpty(listing.roomSize)) {
            roomInfo.append("전용 ").append(listing.roomSize);
            if (!TextUtils.isEmpty(listing.roomSizeUnit)) roomInfo.append(listing.roomSizeUnit);
        }
        if (!TextUtils.isEmpty(listing.roomType)) {
            if (roomInfo.length() > 0) roomInfo.append(" · ");
            roomInfo.append(listing.roomType);
        }
        if (!TextUtils.isEmpty(listing.roomStructure)) {
            if (roomInfo.length() > 0) roomInfo.append(" · ");
            roomInfo.append(listing.roomStructure);
        }
        tvRoomInfo.setText(roomInfo.toString());

        // 캠퍼스 정보
        StringBuilder campusInfo = new StringBuilder();
        if (!TextUtils.isEmpty(listing.campus)) campusInfo.append(listing.campus);
        if (!TextUtils.isEmpty(listing.campusDistance)) {
            if (campusInfo.length() > 0) campusInfo.append(" · ");
            campusInfo.append(listing.campusDistance);
        }
        if (campusInfo.length() == 0) campusInfo.append("캠퍼스 정보 없음");
        tvCampusInfo.setText(campusInfo.toString());

        // 계약 정보
        StringBuilder contractInfo = new StringBuilder();
        if (!TextUtils.isEmpty(listing.ownerType)) contractInfo.append(listing.ownerType);
        if (!TextUtils.isEmpty(contract)) {
            if (contractInfo.length() > 0) contractInfo.append(" · ");
            contractInfo.append(contract);
        }
        if (!TextUtils.isEmpty(listing.moveInType)) {
            if (contractInfo.length() > 0) contractInfo.append(" · ");
            contractInfo.append(listing.moveInType);
        }
        tvContractInfo.setText(contractInfo.toString());

        // 입주 가능일
        if (!TextUtils.isEmpty(listing.moveInDate)) {
            tvMoveInDate.setText("입주 가능일 : " + listing.moveInDate);
        } else {
            tvMoveInDate.setText("입주 가능일 : 즉시 또는 미정");
        }

        // 옵션
        if (listing.extraOptions != null && !listing.extraOptions.isEmpty()) {
            tvOptions.setText(TextUtils.join(", ", listing.extraOptions));
        } else {
            tvOptions.setText("등록된 기타 옵션이 없습니다.");
        }

        tvIntro.setText(safe(listing.intro));
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());

        // [통합] 채팅하기 버튼 (Toast 대신 실제 이동 로직 적용)
        btnChat.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (listing.ownerUid != null && listing.ownerUid.equals(user.getUid())) {
                Toast.makeText(this, "본인의 게시물입니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            String myUid = user.getUid();
            String ownerUid = listing.ownerUid != null ? listing.ownerUid : "unknown";

            // 방 ID를 포함한 채팅방 ID 생성
            String baseId = myUid.compareTo(ownerUid) < 0 ? myUid + "_" + ownerUid : ownerUid + "_" + myUid;
            String chatRoomId = baseId + "_" + listing.id;

            Intent intent = new Intent(ListingDetailActivity.this, ChatRoomActivity.class);
            intent.putExtra("chatRoomId", chatRoomId);
            intent.putExtra("partnerNickname", "집주인");

            // 방 정보 전달
            intent.putExtra("roomId", listing.id);
            intent.putExtra("roomRent", Listing.formatPrice(listing));
            intent.putExtra("roomAddress", safe(listing.address));

            if (listing.photos != null && !listing.photos.isEmpty()) {
                intent.putExtra("roomImageUrl", listing.photos.get(0));
            }
            startActivity(intent);
        });

        // [통합] 찜하기 버튼
        if (btnFavorite != null) {
            btnFavorite.setOnClickListener(v -> {
                if (currentUserId == null) {
                    Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
                    return;
                }
                toggleFavorite();
            });
        }
    }

    // --- 아래는 찜 기능 관련 헬퍼 함수들 ---

    private void checkFavoriteStatus() {
        if (currentUserId == null || listing == null || listing.id == null || btnFavorite == null) return;

        db.collection("users").document(currentUserId)
                .collection("favorites").document(listing.id)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        isFavorite = true;
                        btnFavorite.setImageResource(R.drawable.ic_favorite_filled);
                    } else {
                        isFavorite = false;
                        btnFavorite.setImageResource(R.drawable.ic_favorite);
                    }
                });
    }

    private void toggleFavorite() {
        DocumentReference docRef = db.collection("users").document(currentUserId)
                .collection("favorites").document(listing.id);

        if (isFavorite) {
            docRef.delete().addOnSuccessListener(aVoid -> {
                isFavorite = false;
                btnFavorite.setImageResource(R.drawable.ic_favorite);
                Toast.makeText(this, "찜 목록에서 삭제되었습니다.", Toast.LENGTH_SHORT).show();
            });
        } else {
            Room favoriteRoom = convertListingToRoom(listing);
            docRef.set(favoriteRoom).addOnSuccessListener(aVoid -> {
                isFavorite = true;
                btnFavorite.setImageResource(R.drawable.ic_favorite_filled);
                Toast.makeText(this, "찜 목록에 추가되었습니다.", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private Room convertListingToRoom(Listing listing) {
        Room r = new Room(
                R.drawable.oneroom, // 기본값
                safe(listing.roomType),
                Listing.formatPrice(listing),
                safe(listing.roomSize) + safe(listing.roomSizeUnit),
                "층수 정보 없음",
                safe(listing.address),
                String.join(", ", listing.extraOptions),
                false
        );
        r.setRoomId(listing.id);
        r.setFavorite(true);
        r.setCreateDate(new Date());

        if (listing.photos != null && !listing.photos.isEmpty()) {
            r.setImageUrl(listing.photos.get(0));
        }
        return r;
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}