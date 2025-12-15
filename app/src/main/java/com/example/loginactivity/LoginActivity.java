package com.example.loginactivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class LoginActivity extends AppCompatActivity {

    private EditText edtLoginEmail, edtLoginPw;
    private Button btnLogin, btnSignup;

    private FirebaseAuth auth;

    // RegisterActivity와 동일한 도메인 사용
    private static final String ID_LOGIN_DOMAIN = "@campusroom.id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        btnSignup = findViewById(R.id.btnSignup);
        edtLoginEmail = findViewById(R.id.inputId);       // 아이디 입력
        edtLoginPw = findViewById(R.id.inputPassword);    // 비밀번호
        btnLogin = findViewById(R.id.btnLogin);

        String idFromRegister = getIntent().getStringExtra("id");
        String pwFromRegister = getIntent().getStringExtra("pw");
        if (idFromRegister != null && !idFromRegister.isEmpty()) edtLoginEmail.setText(idFromRegister);
        if (pwFromRegister != null && !pwFromRegister.isEmpty()) edtLoginPw.setText(pwFromRegister);

        btnSignup.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String inputId = edtLoginEmail.getText().toString().trim();
            String inputPw = edtLoginPw.getText().toString().trim();

            if (inputId.isEmpty() || inputPw.isEmpty()) {
                Toast.makeText(this, "아이디/비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 아이디 → Auth 이메일로 변환 후 Auth 로그인
            String authEmail = idToAuthEmail(inputId);

            auth.signInWithEmailAndPassword(authEmail, inputPw)
                    .addOnSuccessListener(authResult -> {

                        FirebaseUser user = auth.getCurrentUser();
                        if (user == null) {
                            Toast.makeText(this, "Auth 로그인 실패(유저 null)", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String uid = user.getUid();

                        // RTDB는 전체 조회가 아니라 users/{uid}만 읽는다 (Rules 통과)
                        FirebaseDatabase.getInstance().getReference("users")
                                .child(uid)
                                .get()
                                .addOnSuccessListener(snapshot -> {

                                    String nickname = snapshot.child("nickname").getValue(String.class);
                                    String schoolEmail = snapshot.child("email").getValue(String.class);
                                    String id = snapshot.child("id").getValue(String.class);

                                    SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = prefs.edit();
                                    editor.putString("nickname", nickname != null ? nickname : "");
                                    editor.putString("id", id != null ? id : inputId);
                                    editor.putString("email", schoolEmail != null ? schoolEmail : "");
                                    editor.putString("uid", uid); // Firestore/Storage Rules에서 쓰는 uid
                                    editor.apply();

                                    Toast.makeText(this, "로그인 성공!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    // Auth는 성공했는데 RTDB에 프로필이 없을 때
                                    Toast.makeText(this, "프로필 로드 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });

                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "로그인 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    // 아이디 → Auth 이메일 변환
    private String idToAuthEmail(String id) {
        String safe = id.trim().toLowerCase();
        return safe + ID_LOGIN_DOMAIN;
    }
}





/*package com.example.loginactivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth; // [ADD]
import com.google.firebase.auth.FirebaseUser; // [ADD]
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginActivity extends AppCompatActivity {

    private EditText edtLoginEmail, edtLoginPw;
    private Button btnLogin, btnSignup;

    private FirebaseAuth auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance(); // [ADD]
        // 회원가입 버튼 연결
        btnSignup = findViewById(R.id.btnSignup);
        edtLoginEmail = findViewById(R.id.inputId);  // 아이디 or 이메일 입력칸
        edtLoginPw = findViewById(R.id.inputPassword);        // 비밀번호 입력칸
        btnLogin = findViewById(R.id.btnLogin);            // 로그인 버튼

        // RegisterActivity에서 보낸 값 자동 입력
        String idFromRegister = getIntent().getStringExtra("id");
        String pwFromRegister = getIntent().getStringExtra("pw");

        if (idFromRegister != null && !idFromRegister.isEmpty()) {
            edtLoginEmail.setText(idFromRegister);
        }

        if (pwFromRegister != null && !pwFromRegister.isEmpty()) {
            edtLoginPw.setText(pwFromRegister);
        }

        if (pwFromRegister != null && !pwFromRegister.isEmpty()) {
            edtLoginPw.setText(pwFromRegister);
        }

        // 회원가입 버튼 → 회원가입 화면 이동
        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // 로그인 버튼 눌렀을 때
        btnLogin.setOnClickListener(v -> {
            String inputId = edtLoginEmail.getText().toString().trim();
            String inputPw = edtLoginPw.getText().toString().trim();

            if (inputId.isEmpty() || inputPw.isEmpty()) {
                Toast.makeText(this, "아이디/비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");

            ref.get().addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Toast.makeText(this, "로그인 오류 발생", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean userFound = false;

                for (DataSnapshot userSnapshot : task.getResult().getChildren()) {

                    String dbId = userSnapshot.child("id").getValue(String.class);
                    String dbPw = userSnapshot.child("pw").getValue(String.class);

                    // 아이디 일치
                    if (dbId != null && dbId.equals(inputId)) {
                        userFound = true;

                        // 비밀번호 검증
                        if (dbPw != null && dbPw.equals(inputPw)) {

                            String nickname = userSnapshot.child("nickname").getValue(String.class);
                            String email = userSnapshot.child("email").getValue(String.class);

                            // ★중요: UID 저장 (추후 프로필 수정 시 사용)
                            String uid = userSnapshot.getKey();

                            // [IMPORTANT] Firestore 규칙 통과하려면 FirebaseAuth 로그인 상태여야 함
                            if (email == null || email.isEmpty()) {
                                Toast.makeText(this, "이 계정에 email이 없습니다. 회원가입 데이터를 확인해 주세요.", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            /*SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();

                            editor.putString("nickname", nickname);
                            editor.putString("id", dbId);
                            editor.putString("email", email);
                            editor.putString("uid", uid);  // ★이것도 저장해야 함

                            editor.apply();

                            Toast.makeText(this, "로그인 성공!", Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        }
                        else {
                            Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    }
                }*/
                            // [ADD] FirebaseAuth 로그인 (이게 성공해야 Firestore 읽기/쓰기 가능)
                           /* auth.signInWithEmailAndPassword(email, inputPw)
                                    .addOnSuccessListener(authResult -> {

                                        FirebaseUser user = auth.getCurrentUser();
                                        if (user == null) {
                                            Toast.makeText(this, "Auth 로그인 실패(유저 null)", Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        String authUid = user.getUid(); //

                                        SharedPreferences prefs = getSharedPreferences("UserInfo", MODE_PRIVATE);
                                        SharedPreferences.Editor editor = prefs.edit();
                                        editor.putString("nickname", nickname);
                                        editor.putString("id", dbId);
                                        editor.putString("email", email);

                                        // [CHANGE] 기존 RTDB key(uid) 대신 FirebaseAuth uid를 저장해야 함
                                        editor.putString("uid", authUid);

                                        editor.apply();

                                        Toast.makeText(this, "로그인 성공!", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        // 흔한 원인: Register에서 FirebaseAuth 계정을 안 만들었음
                                        Toast.makeText(this, "FirebaseAuth 로그인 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    });

                        } else {
                            Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    }
                }

                if (!userFound) {
                    Toast.makeText(this, "존재하지 않는 아이디입니다.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}*/