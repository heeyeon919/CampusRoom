package com.example.loginactivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MyFragment extends Fragment {

    private TextView tvUserName, tvUserUni, tvUserId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_my, container, false);

        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserUni = view.findViewById(R.id.tvUserUni);
        tvUserId = view.findViewById(R.id.tvUserId);

        // 최초 1회 로드
        loadUserInfo();

        LinearLayout btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        // 게시글 관리 클릭 → 내 게시글 목록 화면 이동
        LinearLayout menuPost = view.findViewById(R.id.menuPost);
        menuPost.setOnClickListener(v -> {

            // Firestore 규칙상 "로그인(auth)" 상태여야 내 글 조회 가능
            if (FirebaseAuth.getInstance().getCurrentUser() == null) {
                Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            startActivity(new Intent(requireContext(), MyListingsActivity.class));
        });

        // [추가함] 찜 관리 버튼 클릭 시
        LinearLayout menuZzim = view.findViewById(R.id.menuZzim);
        menuZzim.setOnClickListener(v -> {
            // MainActivity의 하단 탭을 '찜 목록'으로 변경
            if (getActivity() instanceof MainActivity) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNav);
                bottomNav.setSelectedItemId(R.id.nav_favorite);
            }
        });

        // [추가함] 채팅 관리 버튼 클릭 시
        LinearLayout menuChat = view.findViewById(R.id.menuChat);
        menuChat.setOnClickListener(v -> {
            // MainActivity의 하단 탭을 '채팅'으로 변경
            if (getActivity() instanceof MainActivity) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNav);
                bottomNav.setSelectedItemId(R.id.nav_chat);
            }
        });

        // [추가함] 후기 관리 버튼 클릭 시
        LinearLayout menuReview = view.findViewById(R.id.menuReview);
        menuReview.setOnClickListener(v -> {
            // 후기 관리로 이동
            Intent intent = new Intent(getActivity(), ReviewManagementActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // 프로필 수정 후 돌아왔을 때 항상 최신 정보 다시 표시
        loadUserInfo();
    }

    private void loadUserInfo() {
        SharedPreferences prefs = getActivity().getSharedPreferences("UserInfo", Context.MODE_PRIVATE);

        String nickname = prefs.getString("nickname", "닉네임 없음");
        String id = prefs.getString("id", "아이디 없음");

        tvUserName.setText(nickname);
        tvUserUni.setText("성신여자대학교 재학생");
        tvUserId.setText("아이디 : " + id);
    }
}