package com.example.loginactivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtEmail, edtCode, edtId, edtPw, edtPwConfirm, edtNickname;
    private Button btnSendCode, btnCheckCode, btnIdCheck, btnRegister;
    private LinearLayout layoutVerify;
    private ImageView imgPwCheck, btnBack;

    private String generatedCode = "";
    private boolean isVerified = false;

    private FirebaseAuth auth;

    // "아이디@campusroom.id" 형태로 Auth 계정 만들기 위한 도메인
    private static final String ID_LOGIN_DOMAIN = "@campusroom.id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#FFFFFF"));
        window.setNavigationBarColor(Color.parseColor("#FFFFFF"));

        auth = FirebaseAuth.getInstance();

        edtEmail = findViewById(R.id.edtEmail);
        edtCode = findViewById(R.id.edtVerifyCode);
        edtId = findViewById(R.id.edtId);
        edtPw = findViewById(R.id.edtPw);
        edtNickname = findViewById(R.id.edtNickname);
        imgPwCheck = findViewById(R.id.imgPwCheck);
        btnBack = findViewById(R.id.btnBack);

        btnSendCode = findViewById(R.id.btnEmailCheck);
        btnCheckCode = findViewById(R.id.btnCheckCode);
        btnIdCheck = findViewById(R.id.btnIdCheck);
        edtPwConfirm = findViewById(R.id.edtPwConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        layoutVerify = findViewById(R.id.layoutVerify);

        btnIdCheck.setEnabled(false);
        edtPw.setEnabled(false);
        edtPwConfirm.setEnabled(false);
        btnRegister.setEnabled(false);

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        btnSendCode.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "이메일을 입력하세요", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.endsWith("@sungshin.ac.kr")) {
                Toast.makeText(this, "성신여자대학교 이메일만 가입 가능합니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            isVerified = false;
            edtPw.setEnabled(false);
            btnRegister.setEnabled(false);
            layoutVerify.setVisibility(View.VISIBLE);

            generatedCode = generateCode();
            sendEmail(email, generatedCode);
        });

        btnCheckCode.setOnClickListener(v -> {
            String inputCode = edtCode.getText().toString().trim();

            if (generatedCode.isEmpty()) {
                Toast.makeText(this, "먼저 인증번호를 발송해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!inputCode.equals(generatedCode)) {
                Toast.makeText(this, "인증번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            isVerified = true;
            Toast.makeText(this, "이메일 인증 완료!", Toast.LENGTH_SHORT).show();

            layoutVerify.setVisibility(View.GONE);
            edtEmail.setEnabled(false);
            btnSendCode.setEnabled(false);
            btnSendCode.setText("인증 완료");
            btnSendCode.setBackgroundResource(R.drawable.register_btn_blue);
            btnSendCode.setTextColor(Color.WHITE);

            edtId.setEnabled(true);
            btnIdCheck.setEnabled(true);
            btnRegister.setEnabled(true);
        });

        // 아이디 중복확인: RTDB가 아니라 Auth로 확인 (RTDB Rules 때문에 로그인 전 읽기 불가)
        btnIdCheck.setOnClickListener(v -> {
            String id = edtId.getText().toString().trim();
            if (id.isEmpty()) {
                Toast.makeText(this, "아이디를 입력하세요", Toast.LENGTH_SHORT).show();
                return;
            }

            // 아이디 로그인용 Auth 이메일로 변환
            String authEmail = idToAuthEmail(id);

            auth.fetchSignInMethodsForEmail(authEmail)
                    .addOnSuccessListener(result -> {
                        List<String> methods = result.getSignInMethods();

                        // methods가 null이거나 비어있으면 가입 안된 이메일 → 사용 가능
                        boolean exists = (methods != null && !methods.isEmpty());

                        if (exists) {
                            Toast.makeText(this, "이미 존재하는 아이디입니다.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "사용 가능한 아이디입니다!", Toast.LENGTH_SHORT).show();
                            edtPw.setEnabled(true);
                            edtPwConfirm.setEnabled(true);
                            btnRegister.setEnabled(true);
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "중복 확인 실패: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });

        edtPwConfirm.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String pw1 = edtPw.getText().toString().trim();
                String pw2 = edtPwConfirm.getText().toString().trim();

                if (pw2.isEmpty()) {
                    imgPwCheck.setVisibility(View.GONE);
                    edtPwConfirm.setError(null);
                    return;
                }

                if (!isValidPassword(pw1)) {
                    edtPw.setError("비밀번호 조건(영문+숫자+특수문자)을 먼저 충족해야 합니다.");
                    imgPwCheck.setVisibility(View.GONE);
                    return;
                }

                if (pw1.equals(pw2)) {
                    imgPwCheck.setVisibility(View.VISIBLE);
                    edtPwConfirm.setError(null);
                } else {
                    imgPwCheck.setVisibility(View.GONE);
                    edtPwConfirm.setError("비밀번호가 일치하지 않습니다.");
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnRegister.setOnClickListener(v -> {
            if (!isVerified) {
                Toast.makeText(this, "이메일 인증을 먼저 완료해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            String pw1 = edtPw.getText().toString().trim();
            String pw2 = edtPwConfirm.getText().toString().trim();

            if (pw1.isEmpty() || pw2.isEmpty()) {
                Toast.makeText(this, "비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pw1.equals(pw2)) {
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            registerUserToFirebase();
        });
    }

    private String generateCode() {
        int num = (int) (Math.random() * 900000) + 100000;
        return String.valueOf(num);
    }

    private void sendEmail(String toEmail, String code) {
        new Thread(() -> {
            try {
                String host = "smtp.gmail.com";
                String fromEmail = "weydy10@gmail.com";
                String password = "kpiyorzikzrejupe";

                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", host);
                props.put("mail.smtp.port", "587");

                Session session = Session.getInstance(props,
                        new javax.mail.Authenticator() {
                            protected PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(fromEmail, password);
                            }
                        });

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(fromEmail));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject("[캠퍼스룸] 이메일 인증번호");
                message.setText("안녕하세요, 캠퍼스룸입니다! 🏠✨\n\n" +
                        "회원가입을 위해 요청하신 인증번호를 보내드립니다.\n" +
                        "앱으로 돌아가 아래 인증번호를 입력해주세요.\n\n" +
                        "인증번호: " + code);

                Transport.send(message);

                runOnUiThread(() ->
                        Toast.makeText(RegisterActivity.this, "인증번호가 이메일로 전송되었습니다", Toast.LENGTH_SHORT).show()
                );

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(RegisterActivity.this, "전송 실패: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private boolean isValidPassword(String password) {
        String pwPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()\\-_=+{};:,<.>/?]).{8,20}$";
        return password.matches(pwPattern);
    }

    //  아이디 → Auth 이메일 변환 함수
    private String idToAuthEmail(String id) {
        // 공백 제거 + 소문자 권장 (대소문자 섞이면 다른 계정 취급될 수 있음)
        String safe = id.trim().toLowerCase();
        return safe + ID_LOGIN_DOMAIN;
    }

    //  Auth 계정 생성: "학교 이메일"이 아니라 "아이디@campusroom.id"로 생성해야 아이디로 로그인 가능
    private void registerUserToFirebase() {
        String schoolEmail = edtEmail.getText().toString().trim(); // 학교 이메일(검증/프로필)
        String id = edtId.getText().toString().trim();
        String pw = edtPw.getText().toString().trim();
        String nickname = edtNickname.getText().toString().trim();

        if (schoolEmail.isEmpty() || id.isEmpty() || pw.isEmpty()) {
            Toast.makeText(this, "이메일/아이디/비밀번호를 입력하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        String authEmail = idToAuthEmail(id); // 아이디 로그인용 Auth 이메일

        auth.createUserWithEmailAndPassword(authEmail, pw)
                .addOnSuccessListener(result -> {

                    FirebaseUser user = auth.getCurrentUser();
                    if (user == null) {
                        Toast.makeText(this, "Auth 생성 실패(유저 null)", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String authUid = user.getUid(); //이 uid가 RTDB/Firestore 규칙의 기준

                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");

                    UserLoginRegisterData userData = new UserLoginRegisterData(schoolEmail, id, nickname); //pw제거함

                    ref.child(authUid).setValue(userData)
                            .addOnSuccessListener(a -> {
                                Toast.makeText(this, "회원가입 성공!", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                intent.putExtra("id", id);
                                intent.putExtra("pw", pw);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "RTDB 저장 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Auth 회원가입 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}

/*package com.example.loginactivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Properties;

import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;


public class RegisterActivity extends AppCompatActivity {

    private EditText edtEmail, edtCode, edtId, edtPw, edtPwConfirm, edtNickname;
    private Button btnSendCode,btnCheckCode, btnIdCheck, btnRegister;
    private LinearLayout layoutVerify;
    private ImageView imgPwCheck, btnBack;
    private String generatedCode = "";  // 발송된 인증번호 저장
    private boolean isVerified = false;
    private FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#FFFFFF"));
        window.setNavigationBarColor(Color.parseColor("#FFFFFF"));

        auth = FirebaseAuth.getInstance();
        edtEmail = findViewById(R.id.edtEmail);
        edtCode = findViewById(R.id.edtVerifyCode);
        edtId = findViewById(R.id.edtId);
        edtPw = findViewById(R.id.edtPw);
        edtNickname = findViewById(R.id.edtNickname);
        imgPwCheck = findViewById(R.id.imgPwCheck);
        btnBack = findViewById(R.id.btnBack);

        btnSendCode = findViewById(R.id.btnEmailCheck);
        btnCheckCode = findViewById(R.id.btnCheckCode);
        btnIdCheck = findViewById(R.id.btnIdCheck);
        edtPwConfirm = findViewById(R.id.edtPwConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        layoutVerify = findViewById(R.id.layoutVerify);

        // 처음엔 비활성화
        btnIdCheck.setEnabled(false);
        edtPw.setEnabled(false);
        edtPwConfirm.setEnabled(false);
        btnRegister.setEnabled(false);

        // x 버튼 누르면 로그인 화면으로 이동
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();   // 회원가입 화면 종료
        });

        // 인증번호 보내기 버튼 눌렀을 때
        btnSendCode.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "이메일을 입력하세요", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.endsWith("@sungshin.ac.kr")) {
                Toast.makeText(this, "성신여자대학교 이메일만 가입 가능합니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            isVerified = false;
            edtPw.setEnabled(false);
            btnRegister.setEnabled(false);
            layoutVerify.setVisibility(View.VISIBLE);

            generatedCode = generateCode();  // 6자리 인증코드 생성
            sendEmail(email, generatedCode); // 이메일 전송
        });

        // 인증번호 확인 버튼
        btnCheckCode.setOnClickListener(v -> {
            String inputCode = edtCode.getText().toString().trim();

            if (generatedCode.isEmpty()) {
                Toast.makeText(this, "먼저 인증번호를 발송해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!inputCode.equals(generatedCode)) {
                Toast.makeText(this, "인증번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 여기까지 왔으면 인증 성공
            isVerified = true;
            Toast.makeText(this, "이메일 인증 완료!", Toast.LENGTH_SHORT).show();

            layoutVerify.setVisibility(View.GONE);
            edtEmail.setEnabled(false);
            btnSendCode.setEnabled(false);
            btnSendCode.setText("인증 완료");
            btnSendCode.setBackgroundResource(R.drawable.register_btn_blue);
            btnSendCode.setTextColor(Color.WHITE);

            // 아이디 입력 버튼 활성화
            edtId.setEnabled(true);
            btnIdCheck.setEnabled(true);
            btnRegister.setEnabled(true);
        });

        // 아이디가 중복되는지 확인
        btnIdCheck.setOnClickListener(v -> {
            String id = edtId.getText().toString().trim();
            if (id.isEmpty()) {
                Toast.makeText(this, "아이디를 입력하세요", Toast.LENGTH_SHORT).show();
                return;
            }

            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");

            // users/{authUid} 구조이므로 child(id)로는 중복검사가 불가능
            ref.orderByChild("id").equalTo(id).get().addOnCompleteListener(task -> {
                if (!task.isSuccessful() || task.getResult() == null) {
                    Toast.makeText(this, "실패: " + (task.getException() != null ? task.getException().getMessage() : ""), Toast.LENGTH_LONG).show();
                    return;
                }

                if (task.getResult().exists()) {
                    Toast.makeText(this, "이미 존재하는 아이디입니다.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "사용 가능한 아이디입니다!", Toast.LENGTH_SHORT).show();
                    edtPw.setEnabled(true);
                    edtPwConfirm.setEnabled(true);
                    btnRegister.setEnabled(true);
                }
            });
        });


        // 비밀번호 확인 기능
        edtPwConfirm.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String pw1 = edtPw.getText().toString().trim();
                String pw2 = edtPwConfirm.getText().toString().trim();

                // 비번 확인란 비어있으면 초기화
                if (pw2.isEmpty()) {
                    imgPwCheck.setVisibility(View.GONE);
                    edtPwConfirm.setError(null);
                    return;
                }

                // 첫 번째: 원본 비밀번호가 조건 충족하는지 확인
                if (!isValidPassword(pw1)) {
                    edtPw.setError("비밀번호 조건(영문+숫자+특수문자)을 먼저 충족해야 합니다.");
                    imgPwCheck.setVisibility(View.GONE);
                    return;
                }

                // 세 번째: 두 비밀번호 일치 여부 검사
                if (pw1.equals(pw2)) {
                    imgPwCheck.setVisibility(View.VISIBLE);
                    edtPwConfirm.setError(null);
                } else {
                    imgPwCheck.setVisibility(View.GONE);
                    edtPwConfirm.setError("비밀번호가 일치하지 않습니다.");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 회원가입 버튼
        btnRegister.setOnClickListener(v -> {
            String inputCode = edtCode.getText().toString().trim();

            // 메일 인증이 완료됐는지 확인
            if (!isVerified) {
                Toast.makeText(this, "이메일 인증을 먼저 완료해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            String pw1 = edtPw.getText().toString().trim();
            String pw2 = edtPwConfirm.getText().toString().trim();

            edtId.setEnabled(true);
            edtPw.setEnabled(true);
            edtPwConfirm.setEnabled(true);
            btnRegister.setEnabled(true);

            if (pw1.isEmpty() || pw2.isEmpty()) {
                Toast.makeText(this, "비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pw1.equals(pw2)) {
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show();
                return;
            }

            registerUserToFirebase();
        });
    }


    // 6자리 코드를 생성하는 함수
    private String generateCode() {
        int num = (int) (Math.random() * 900000) + 100000;
        return String.valueOf(num);
    }

    // 이메일 전송
    private void sendEmail(String toEmail, String code) {
        new Thread(() -> {
            try {
                String host = "smtp.gmail.com";
                String fromEmail = "weydy10@gmail.com";
                String password = "kpiyorzikzrejupe";

                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", host);
                props.put("mail.smtp.port", "587");

                Session session = Session.getInstance(props,
                        new javax.mail.Authenticator() {
                            protected PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(fromEmail, password);
                            }
                        });

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(fromEmail));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject("[캠퍼스룸] 이메일 인증번호");
                message.setText("안녕하세요, 캠퍼스룹입니다! 🏠✨\n\n" +
                                "회원가입을 위해 요청하신 인증번호를 보내드립니다.\n" +
                                "앱으로 돌아가 아래 인증번호를 입력해주세요.\n\n" +
                                "인증번호: " + code);

                Transport.send(message);

                runOnUiThread(() ->
                        Toast.makeText(RegisterActivity.this, "인증번호가 이메일로 전송되었습니다", Toast.LENGTH_SHORT).show());

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(RegisterActivity.this, "전송 실패: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    // 비밀번호 유효성 검사 (영문 + 숫자 + 특수문자 1개 이상)
    private boolean isValidPassword(String password) {
        String pwPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()\\-_=+{};:,<.>/?]).{8,20}$";
        return password.matches(pwPattern);
    }

    // Firebase DB에 회원 정보 저장 (+ FirebaseAuth 계정 생성까지)
    private void registerUserToFirebase() {
        String email = edtEmail.getText().toString().trim();
        String id = edtId.getText().toString().trim();
        String pw = edtPw.getText().toString().trim();
        String nickname = edtNickname.getText().toString().trim();

        if (email.isEmpty() || id.isEmpty() || pw.isEmpty()) {
            Toast.makeText(this, "이메일/아이디/비밀번호를 입력하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        // FirebaseAuth 계정 생성 (Firestore rules용 auth.uid 확보)
        auth.createUserWithEmailAndPassword(email, pw)
                .addOnSuccessListener(result -> {

                    FirebaseUser user = auth.getCurrentUser();
                    if (user == null) {
                        Toast.makeText(this, "Auth 생성 실패(유저 null)", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String authUid = user.getUid(); // Firestore 규칙에서 쓰는 uid

                    //  RTDB에는 authUid를 key로 저장하는 게 관리하기 가장 좋음
                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");

                    UserLoginRegisterData userData = new UserLoginRegisterData(email, id, pw, nickname);

                    // push() 대신 authUid로 저장 (로그인/조회 시 매칭 쉬움)
                    ref.child(authUid).setValue(userData)
                            .addOnSuccessListener(a -> {
                                Toast.makeText(this, "회원가입 성공!", Toast.LENGTH_SHORT).show();

                                // LoginActivity로 자동 입력 전달 (기존 id/pw 처리 방식 유지)
                                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                intent.putExtra("id", id);
                                intent.putExtra("pw", pw);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "RTDB 저장 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });

                })
                .addOnFailureListener(e -> {
                    // 흔한 케이스: 이미 가입된 이메일 / 비번 규칙 위반 / Auth 비활성화
                    Toast.makeText(this, "Auth 회원가입 실패: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}*/
