package com.example.loginactivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.ArrayList;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class HomeFragment extends Fragment {

    private RecyclerView rvLatest;
    private ListingAdapter listingAdapter;

    // 화면에 보여줄 리스트(필터 결과)
    private final ArrayList<Listing> filteredList = new ArrayList<>();

    // 필터 버튼
    private ImageView btnFilter;

    // Activity Result API
    private ActivityResultLauncher<Intent> filterLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        filterLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (getActivity() == null) return;

                    if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) {
                        // 취소면 기존 필터 유지
                        refreshList();
                        return;
                    }

                    FilterCriteria f =
                            (FilterCriteria) result.getData().getSerializableExtra("filter");

                    ((MainActivity) getActivity()).setCurrentFilter(f);
                    refreshList();
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_home, container, false);

        rvLatest = v.findViewById(R.id.recyclerLatestRooms);
        rvLatest.setLayoutManager(new LinearLayoutManager(requireContext()));

        listingAdapter = new ListingAdapter(filteredList, requireContext());
        rvLatest.setAdapter(listingAdapter);

        // 1순위: btnFilter id가 있으면 사용
        btnFilter = v.findViewById(R.id.btnFilter);

        //  2순위: btnFilter가 없으면 btnAlarm 재활용
        if (btnFilter == null) {
            btnFilter = v.findViewById(R.id.btnAlarm);
        }

        //  버튼이 실제로 존재할 때만 클릭 연결 (NPE 방지)
        if (btnFilter != null) {
            btnFilter.setOnClickListener(view -> openFilter());
        }

        refreshList();
        return v;
    }

    // 홈 돌아올 때 갱신
    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    // MainActivity를 show/hide 캐싱으로 바꿨다면 “보일 때” 갱신
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) refreshList();
    }

    private void openFilter() {
        MainActivity act = (MainActivity) getActivity();
        if (act == null) return;

        Intent i = new Intent(requireContext(), FilterActivity.class);

        FilterCriteria current = act.getCurrentFilter();
        if (current != null) i.putExtra("currentFilter", current);

        filterLauncher.launch(i);
    }

    // refreshList() 완성
    private void refreshList() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("listings")
                .orderBy("createdAt", Query.Direction.DESCENDING) // 최신순
                .get()
                .addOnSuccessListener(snapshot -> {
                    filteredList.clear();

                    MainActivity act = (MainActivity) getActivity();
                    FilterCriteria f = (act != null) ? act.getCurrentFilter() : null;

                    snapshot.getDocuments().forEach(doc -> {
                        Listing l = doc.toObject(Listing.class);
                        if (l != null) { // 수정함
                            l.id = doc.getId();

                            // 필터 조건 확인 후 리스트에 추가
                            if (matchesFilter(l, f)) {
                                filteredList.add(l);
                            }
                        }
                    });

                    if (listingAdapter != null) listingAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> { });
    }

    private boolean matchesFilter(Listing l, @Nullable FilterCriteria f) {
        if (f == null) return true;

        // 1) 거래유형
        if (f.contractType != null && !f.contractType.isEmpty()) {
            if (l.contractType == null || !f.contractType.equals(l.contractType)) return false;
        }

        int deposit = parseIntOrZero(l.deposit);
        int monthly = parseIntOrZero(l.monthly);

        // 2) 보증금 범위
        if (f.minDeposit != null && deposit < f.minDeposit) return false;
        if (f.maxDeposit != null && deposit > f.maxDeposit) return false;

        // 3) 월세 범위
        if (f.minMonthly != null && monthly < f.minMonthly) return false;
        if (f.maxMonthly != null && monthly > f.maxMonthly) return false;

        // 4) 옵션
        if (f.petOnly) {
            if (l.extraOptions == null || !l.extraOptions.contains("반려동물 가능")) return false;
        }
        if (f.hasukOnly) {
            if (l.extraOptions == null || !l.extraOptions.contains("하숙")) return false;
        }
        if (f.elevatorOnly) {
            if (l.extraOptions == null || !l.extraOptions.contains("엘리베이터")) return false;
        }
        if (f.rooftopOnly) {
            if (l.extraOptions == null || !l.extraOptions.contains("옥탑")) return false;
        }
        if (f.above3FOnly) {
            if (l.extraOptions == null || !l.extraOptions.contains("3층 이상 건물")) return false;
        }
        if (f.duplexOnly) {
            if (l.extraOptions == null || !l.extraOptions.contains("복층")) return false;
        }

        return true;
    }

    private int parseIntOrZero(String s) {
        if (s == null || s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
