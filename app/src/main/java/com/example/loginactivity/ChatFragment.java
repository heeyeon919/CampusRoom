package com.example.loginactivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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
import java.util.Date;

public class ChatFragment extends Fragment {

    private static final String TAG = "ChatFragment";

    // 파이어베이스 인스턴스 변수
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;

    // UI 및 데이터 변수
    private RecyclerView recyclerView;
    private ChatListAdapter adapter;
    private ArrayList<Chat> chatRoomList;
    private ArrayList<Chat> filteredList;

    private Button btnAll;
    private Button btnUnread;
    private boolean showOnlyUnread = false;

    public ChatFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // 레이아웃 인플레이트 (activity_chat_list.xml 연결)
        return inflater.inflate(R.layout.activity_chat_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 파이어베이스 초기화
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            currentUserId = "temp_user_id"; // 로그인 안 된 경우 처리
        } else {
            currentUserId = user.getUid();
        }

        // 2. View 초기화 (view.findViewById 사용)
        btnAll = view.findViewById(R.id.btn_all);
        btnUnread = view.findViewById(R.id.btn_unread);
        recyclerView = view.findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        chatRoomList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new ChatListAdapter(filteredList);
        recyclerView.setAdapter(adapter);

        // 버튼 클릭 리스너
        btnAll.setOnClickListener(v -> {
            showOnlyUnread = false;
            updateButtonStyle();
            filterChatRooms();
        });

        btnUnread.setOnClickListener(v -> {
            showOnlyUnread = true;
            updateButtonStyle();
            filterChatRooms();
        });

        updateButtonStyle(); // 초기 버튼 상태
        loadChatRooms();     // 데이터 로드 시작
    }

    private void updateButtonStyle() {
        // 프래그먼트가 붙어있지 않으면 실행 중지
        if (!isAdded()) return;

        if (showOnlyUnread) {
            btnAll.setBackgroundResource(R.drawable.button_unselected);
            btnUnread.setBackgroundResource(R.drawable.button_selected);
        } else {
            btnAll.setBackgroundResource(R.drawable.button_selected);
            btnUnread.setBackgroundResource(R.drawable.button_unselected);
        }
    }

    private void filterChatRooms() {
        filteredList.clear();

        if (showOnlyUnread) {
            for (Chat room : chatRoomList) {
                if (!room.isRead()) {
                    filteredList.add(room);
                }
            }
        } else {
            filteredList.addAll(chatRoomList);
        }
        adapter.notifyDataSetChanged();
    }

    private void loadChatRooms() {
        CollectionReference chatRef = db.collection("chats");

        chatRef.whereArrayContains("participants", currentUserId)
                .orderBy("lastMessageAt", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.w(TAG, "Listen failed.", e);
                            return;
                        }

                        // 프래그먼트가 화면에서 사라졌을 때 업데이트 방지
                        if (!isAdded() || snapshots == null) return;

                        chatRoomList.clear();

                        for (DocumentSnapshot doc : snapshots) {
                            // 데이터 파싱 로직 (ChatListActivity와 동일)
                            String chatRoomId = doc.getId();
                            String partnerNickname = "상대방";


                            int partnerProfileImage = R.drawable.profile_img;

                            String lastMessage = doc.getString("lastMessage");
                            Date lastMessageAt = doc.getDate("lastMessageAt");

                            String roomId = doc.getString("roomId");
                            String roomPrice = doc.getString("roomPrice");
                            String roomAddress = doc.getString("roomAddress");

                            Boolean isRead = doc.getBoolean("readBy_" + currentUserId);
                            if (isRead == null) isRead = false;

                            Chat roomInfo = new Chat(
                                    partnerProfileImage,
                                    partnerNickname,
                                    lastMessageAt,
                                    lastMessage,
                                    chatRoomId,
                                    isRead,
                                    roomId,
                                    roomPrice,
                                    roomAddress
                            );
                            chatRoomList.add(roomInfo);
                        }
                        filterChatRooms();
                    }
                });
    }
}