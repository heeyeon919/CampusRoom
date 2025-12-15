package com.example.loginactivity;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class FavoriteFragment extends Fragment {

    private static final String TAG = "FavoriteFragment";

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;

    // UI 멤버 변수
    private RoomFavoriteListAdapter myAdapter;
    private ArrayList<Room> list;
    private ArrayList<Room> filteredList;
    private RecyclerView recyclerView;
    private CheckBox hideCheckbox;

    public FavoriteFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.room_favorite_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Firebase 초기화
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            currentUserId = null;
            Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_LONG).show();
        } else {
            currentUserId = user.getUid();
        }

        // 2. startApp 호출 (여기서 view를 넘겨줍니다!)
        startApp(view);
    }

    // startApp 메소드 부활! (파라미터로 View를 받아야 함)
    private void startApp(View view) {
        // findViewById 앞에 view. 를 붙여야 합니다.
        recyclerView = view.findViewById(R.id.recyclerView);
        hideCheckbox = view.findViewById(R.id.hide_checkbox);

        list = new ArrayList<>();
        filteredList = new ArrayList<>();

        myAdapter = new RoomFavoriteListAdapter(filteredList, requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(myAdapter);

        // 구분선 추가
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(recyclerView.getContext(), new LinearLayoutManager(requireContext()).getOrientation());
        recyclerView.addItemDecoration(dividerItemDecoration);

        // 체크박스 리스너
        hideCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> filterRooms(isChecked));

        // 데이터 로드 시작
        loadFavorites();
    }

    private void loadFavorites() {
        if (currentUserId == null) {
            Log.e(TAG, "사용자 ID가 없습니다.");
            return;
        }

        CollectionReference favoritesRef = db.collection("users").document(currentUserId).collection("favorites");

        favoritesRef.orderBy("createDate", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.w(TAG, "Listen failed.", e);
                            return;
                        }

                        if (!isAdded() || snapshots == null) return;

                        list.clear();

                        for (DocumentSnapshot doc : snapshots) {
                            Room r = doc.toObject(Room.class);
                            if (r != null) {
                                r.setRoomId(doc.getId());

                                if (r.getPhoto() == 0) {
                                    r.setPhoto(R.drawable.oneroom);
                                }

                                list.add(r);
                            }
                        }

                        filterRooms(hideCheckbox.isChecked());
                        Log.d(TAG, "찜 목록 로드 완료. 총 아이템 수: " + list.size());
                    }
                });
    }

    private void filterRooms(boolean hideClosed) {
        filteredList.clear();

        if (hideClosed) {
            for (Room r : list) {
                if (!r.isFinished()) {
                    filteredList.add(r);
                }
            }
        } else {
            filteredList.addAll(list);
        }

        if (myAdapter != null) {
            myAdapter.notifyDataSetChanged();
        }
    }
}