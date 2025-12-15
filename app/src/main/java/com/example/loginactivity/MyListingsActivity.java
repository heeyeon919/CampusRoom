package com.example.loginactivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.widget.PopupMenu;

import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;


import java.util.ArrayList;

public class MyListingsActivity extends AppCompatActivity {

    private RecyclerView rv;
    private MyListingsAdapter adapter;
    private final ArrayList<MyListingsAdapter.Row> rows = new ArrayList<>();

    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_listings);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        rv = findViewById(R.id.rvMyListings);
        rv.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();

        adapter = new MyListingsAdapter(
                rows,
                row -> {
                    // 아이템 클릭 → 상세 화면
                    Intent i = new Intent(MyListingsActivity.this, ListingDetailActivity.class);
                    i.putExtra("listingId", row.listingId);
                    startActivity(i);
                },
                (row, anchorView) -> showItemMenu(row, anchorView)
        );

        rv.setAdapter(adapter);

        loadMyListings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyListings(); // 수정 후 돌아오면 갱신
    }

    private void loadMyListings() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("listings")
                .whereEqualTo("ownerUid", uid) // 내 글만
                .orderBy("createdAt", Query.Direction.DESCENDING) // 최신순 
                .get()
                .addOnSuccessListener(snapshot -> {
                    rows.clear();
                    snapshot.getDocuments().forEach(doc -> {
                        Listing l = doc.toObject(Listing.class);
                        if (l != null) rows.add(new MyListingsAdapter.Row(doc.getId(), l));
                    });
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "불러오기 실패: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    // PopupMenu
    private void showItemMenu(MyListingsAdapter.Row row, View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);

        popup.getMenu().add("수정");
        popup.getMenu().add("삭제");

        popup.setOnMenuItemClickListener(item -> {
            String title = item.getTitle().toString();

            if ("수정".equals(title)) {
                // 수정 화면 이동
                Intent i = new Intent(this, EditListingActivity.class);
                i.putExtra("listingId", row.listingId);
                startActivity(i);

            } else if ("삭제".equals(title)) {
                confirmDelete(row);
            }
            return true;
        });

        popup.show();
    }

    private void confirmDelete(MyListingsAdapter.Row row) {
        new AlertDialog.Builder(this)
                .setTitle("삭제할까요?")
                .setMessage("삭제하면 되돌릴 수 없습니다.")
                .setPositiveButton("삭제", (d, w) -> {

                    // 1) 사진 URL 목록 확보
                    Listing listing = row.listing;
                    ArrayList<String> photoUrls = new ArrayList<>();

                    if (listing.photos != null) {
                        for (String url : listing.photos) {
                            if (url != null && url.startsWith("http")) {
                                photoUrls.add(url);
                            }
                        }
                    }

                    FirebaseStorage storage = FirebaseStorage.getInstance();

                    // 2) Storage 사진 삭제 (비동기)
                    for (String url : photoUrls) {
                        try {
                            StorageReference ref = storage.getReferenceFromUrl(url);
                            ref.delete();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    // 3) Firestore 문서 삭제
                    db.collection("listings")
                            .document(row.listingId)
                            .delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "삭제 완료", Toast.LENGTH_SHORT).show();
                                loadMyListings();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "삭제 실패: " + e.getMessage(), Toast.LENGTH_LONG).show()
                            );
                })
                .setNegativeButton("취소", null)
                .show();
    }

}
