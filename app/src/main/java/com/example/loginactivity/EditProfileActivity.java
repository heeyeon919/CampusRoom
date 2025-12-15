package com.example.loginactivity;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EditProfileActivity extends AppCompatActivity {

    private TextView myEmail;
    private EditText myedtNickname, myedtid, myedtPw;
    private AppCompatButton btnSave;

    private ImageView btnEye;
    private String currentRealPassword = "";

    private ImageView imgProfile, btnChangePhoto;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private Uri cameraImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        myEmail = findViewById(R.id.myEmail);
        myedtNickname = findViewById(R.id.myedtNickname);
        myedtid = findViewById(R.id.myedtid);
        myedtPw = findViewById(R.id.myedtPW);  // 비번 재설정란
        btnSave = findViewById(R.id.btnSave);
        btnEye = findViewById(R.id.btnEye);

        imgProfile = findViewById(R.id.imgProfile);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);

        Glide.with(this)
                .load(R.drawable.ic_default_profile)
                .circleCrop()
                .into(imgProfile);

        loadUserData();
        loadPasswordFromFirebase();

        // SharedPreferences 가져오기
        SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);

        String email = prefs.getString("email", "");
        String nickname = prefs.getString("nickname", "");
        String userId = prefs.getString("id", "");

        // 화면에 표시
        myEmail.setText(email);
        myedtNickname.setText(nickname);
        myedtid.setText(userId);

        // 뒤로가기 버튼
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            Uri selectedImageUri = data.getData();

                            Glide.with(EditProfileActivity.this)
                                    .load(selectedImageUri)
                                    .circleCrop()
                                    .into(imgProfile);
                        }
                    }
                }
        );

        View.OnClickListener openGallery = v -> {
            Intent intent = new Intent(Intent.ACTION_PICK,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        };

        imgProfile.setOnClickListener(openGallery);
        btnChangePhoto.setOnClickListener(openGallery);


        final boolean[] isPwVisible = {false};

        btnEye.setOnClickListener(v -> {
            if (isPwVisible[0]) {
                // 비밀번호 숨김
                String maskedPw = new String(new char[currentRealPassword.length()]).replace("\0", "*");
                myedtPw.setText(maskedPw);
                myedtPw.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnEye.setImageResource(R.drawable.ic_eye_off);
                isPwVisible[0] = false;

            } else {
                // 비밀번호 보임
                myedtPw.setText(currentRealPassword);
                myedtPw.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnEye.setImageResource(R.drawable.ic_eye_on);
                isPwVisible[0] = true;
            }

            // 커서 맨 뒤로 이동
            myedtPw.setSelection(myedtPw.length());
        });

        // 저장 버튼 눌렀을 때
        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);

        String email = prefs.getString("userEmail", "");
        String nickname = prefs.getString("userNickname", "");
        String userId = prefs.getString("userId", "");

        myEmail.setText(email);
        myedtNickname.setText(nickname);
        myedtid.setText(userId);
    }

    private void loadPasswordFromFirebase() {

        SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String uid = prefs.getString("uid", "");

        if (uid.isEmpty()) return;

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");

        ref.child(uid).child("pw").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String realPw = task.getResult().getValue(String.class);

                if (realPw != null) {

                    // 실제 비밀번호 길이만큼 *로 가린 문자열 생성
                    String maskedPw = new String(new char[realPw.length()]).replace("\0", "*");

                    myedtPw.setText(maskedPw);

                    // 토글에서 보여줄 실제 비밀번호 저장을 위해 변수에 보관
                    currentRealPassword = realPw;
                }
            }
        });
    }

    private void saveProfile() {

        String newNickname = myedtNickname.getText().toString().trim();
        String newId = myedtid.getText().toString().trim();
        String newPw = myedtPw.getText().toString().trim();
        String email = myEmail.getText().toString().trim();

        if (newNickname.isEmpty() || newId.isEmpty()) {
            Toast.makeText(this, "닉네임과 아이디는 비워둘 수 없습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        // SharedPreferences에서 uid 가져오기
        SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);
        String uid = prefs.getString("uid", "");   // 로그인 시 저장했던 UID

        if (uid.isEmpty()) {
            Toast.makeText(this, "사용자 정보 오류: uid가 없습니다.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1) SharedPreferences 업데이트
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("nickname", newNickname);
        editor.putString("id", newId);
        editor.putString("email", email);
        editor.apply();

        // 2) Firebase 업데이트 (★ uid를 기준으로!!)
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users").child(uid);

        ref.child("nickname").setValue(newNickname);
        ref.child("id").setValue(newId);

        if (!newPw.isEmpty()) {
            ref.child("pw").setValue(newPw);
        }

        Toast.makeText(this, "프로필 수정이 저장되었습니다.", Toast.LENGTH_SHORT).show();

        finish();
    }
}

