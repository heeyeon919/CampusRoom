package com.example.loginactivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatRoomActivity extends AppCompatActivity {

    private static final String TAG = "OneToOneChatActivity";

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private FirebaseStorage storage;
    private String currentUserId;
    private String chatRoomId;
    private CollectionReference messagesRef;

    // View
    private RecyclerView recyclerView;
    private MessageAdapter adapter;
    private ArrayList<Message> messageList;
    private EditText etMessage;
    private Button btnSend;
    private Button btnImg;
    private LinearLayout bar;

    // 이미지 선택 런처
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private Uri cameraImageUri;
    private ActivityResultLauncher<String[]> permissionLauncher;
    private LinearLayout roomInfoLayout;
    private TextView roomRent;
    private TextView roomAddress;
    private ImageView roomImg;
    private String roomId;
    private RelativeLayout barChatRoom;
    private ImageView btnBack;
    private TextView tvPartnerNickname;
    private String roomImageUrl;
    private ImageView ivRoomPhoto; // 상단바에 있는 방 사진 이미지뷰 (ID 확인 필요)
    private ImageView btnExit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chattingroom);

        // Firebase 인스턴스 초기화
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        storage = FirebaseStorage.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            currentUserId = "temp_user_id";
        } else {
            currentUserId = user.getUid();
        }

        // Intent 데이터 받기
        chatRoomId = getIntent().getStringExtra("chatRoomId");
        String partnerNickname = getIntent().getStringExtra("partnerNickname");

        if (chatRoomId == null) {
            Log.e(TAG, "채팅방 ID가 없습니다.");
            finish();
            return;
        }

        roomId = getIntent().getStringExtra("roomId");
        String rent = getIntent().getStringExtra("roomRent");
        String address = getIntent().getStringExtra("roomAddress");
        String roomImageUrl = getIntent().getStringExtra("roomImageUrl");

        // messages 컬렉션 참조
        messagesRef = db.collection("chats").document(chatRoomId).collection("messages");

        // 상단바 View 초기화
        barChatRoom = findViewById(R.id.bar_chat_room);
        btnBack = findViewById(R.id.btnBack);
        tvPartnerNickname = findViewById(R.id.partner_nickname);
        btnExit = findViewById(R.id.btn_exit);
        roomImageUrl = getIntent().getStringExtra("roomImageUrl");
        // 상단바 이미지뷰 연결
        ivRoomPhoto = findViewById(R.id.room_img); // xml에 만든 이미지뷰 ID
        if (roomImageUrl != null && !roomImageUrl.isEmpty()) {
            com.squareup.picasso.Picasso.get()
                    .load(roomImageUrl)
                    .placeholder(R.drawable.oneroom) // 로딩 중 기본 이미지
                    .error(R.drawable.oneroom)       // 에러 시 기본 이미지
                    .into(ivRoomPhoto);
        }
        // 나가기 버튼 클릭 이벤트
        btnExit.setOnClickListener(v -> {
            // 1. 팝업 메뉴 생성 (버튼 바로 아래에 뜸)
            android.widget.PopupMenu popup = new android.widget.PopupMenu(ChatRoomActivity.this, btnExit);

            // 2. 메뉴 항목 추가 (그룹ID, 항목ID, 순서, "보여질 텍스트")
            popup.getMenu().add(0, 1, 0, "채팅방 나가기");

            // 3. 메뉴 클릭 리스너
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 1) {
                    // '채팅방 나가기' 메뉴를 눌렀을 때 -> 진짜 경고창 띄우기
                    showExitDialog();
                    return true;
                }
                return false;
            });

            // 4. 메뉴 보여주기
            popup.show();
        });

        ((TextView)barChatRoom.getChildAt(1)).setText(partnerNickname);

        // 뒤로가기 버튼 클릭 리스너 설정
        btnBack.setOnClickListener(v -> finish());

        roomInfoLayout = findViewById(R.id.room_info_layout);
        roomAddress = findViewById(R.id.room_address);
        roomRent = findViewById(R.id.room_rent);
        roomImg = findViewById(R.id.room_img);
        btnBack = findViewById(R.id.btnBack);

        if (rent != null) roomRent.setText(rent);
        if (address != null) roomAddress.setText(address);

        // 이미지 설정
        if (roomImageUrl != null && !roomImageUrl.isEmpty()) {
            com.squareup.picasso.Picasso.get()
                    .load(roomImageUrl)
                    .placeholder(R.drawable.oneroom) // 로딩 전 보여줄 기본 이미지
                    .error(R.drawable.oneroom)       // 에러 시 보여줄 기본 이미지
                    .into(roomImg);
        } else {
            roomImg.setImageResource(R.drawable.oneroom);
        }

        // 방 정보 클릭 리스너
        roomInfoLayout.setOnClickListener(v -> {
            if (roomId != null) {
                Intent intent = new Intent(ChatRoomActivity.this, ListingDetailActivity.class);
                intent.putExtra("listingId", roomId); // ID만 넘겨서 다시 로드하게 함
                startActivity(intent);
            }
        });

        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        btnImg = findViewById(R.id.btn_img);

        recyclerView = findViewById(R.id.recyclerView_messages);
        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        // 권한 요청 런처 초기화
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                new ActivityResultCallback<Map<String, Boolean>>() {
                    @Override
                    public void onActivityResult(Map<String, Boolean> result) {
                        Boolean cameraGranted = result.get(android.Manifest.permission.CAMERA);
                        Boolean storageGranted = result.get(android.Manifest.permission.READ_MEDIA_IMAGES);

                        if (cameraGranted != null && cameraGranted) {
                            Log.d(TAG, "카메라 권한 승인됨");
                        }
                        if (storageGranted != null && storageGranted) {
                            Log.d(TAG, "저장소 권한 승인됨");
                        }
                    }
                }
        );

        // 갤러리 런처 초기화
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri imageUri = result.getData().getData();
                            if (imageUri != null) {
                                uploadImgToFirebase(imageUri);
                            }
                        }
                    }
                }
        );

        // 카메라 런처 초기화
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            // 카메라로 찍은 사진 비트맵으로 가져오기
                            Bundle extras = result.getData().getExtras();
                            if (extras != null && extras.containsKey("data")) {
                                android.graphics.Bitmap imageBitmap = (android.graphics.Bitmap) extras.get("data");
                                if (imageBitmap != null) {
                                    uploadBitmapToFirebase(imageBitmap);
                                }
                            }
                        }
                    }
                }
        );

        // 메시지 전송 버튼
        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messageText = etMessage.getText().toString().trim();
                if (!messageText.isEmpty()) {
                    sendMessage(messageText);
                }
            }
        });

        // + 버튼 (사진/카메라 선택)
        btnImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imgPickDialog(); // 다이얼로그 띄우기 함수 호출
            }
        });

        // 메시지 불러오기, 읽음 처리
        loadMessages();
        markChatRead();

        // 카메라/갤러리 권한 요청
        requestPermissions();

        // Intent에 사진 정보가 없다면(채팅 목록에서 온 경우), DB에서 직접 가져오기
        if (roomImageUrl == null || roomImageUrl.isEmpty()) {
            db.collection("chats").document(chatRoomId).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    //  DB에 저장된 이미지 주소 가져오기
                    String dbImageUrl = documentSnapshot.getString("roomImageUrl");

                    // 이미지가 있다면 화면에 띄우기
                    if (dbImageUrl != null && !dbImageUrl.isEmpty()) {
                        // 상단바 작은 사진
                        if (ivRoomPhoto != null) {
                            com.squareup.picasso.Picasso.get()
                                    .load(dbImageUrl)
                                    .error(R.drawable.ic_image_error)
                                    .into(ivRoomPhoto);
                        }

                    }

                    // 3. (중요) 채팅 목록에서 들어오면 roomId(방 ID)도 없을 수 있으니 같이 챙기기
                    // 이게 없으면 상단바 눌렀을 때 상세페이지로 이동이 안 됩니다.
                    String dbRoomId = documentSnapshot.getString("roomId");
                    if (roomId == null && dbRoomId != null) {
                        roomId = dbRoomId;
                    }
                }
            });
        }
    }

    // 1. 정말 나갈 것인지 묻는 다이얼로그
    private void showExitDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("채팅방 나가기")
                .setMessage("채팅방을 나가면 대화 내용이 사라집니다.\n정말 나가시겠습니까?")
                .setPositiveButton("나가기", (dialog, which) -> {
                    leaveChatRoom(); // 실제 삭제 함수 호출
                })
                .setNegativeButton("취소", null)
                .show();
    }

    // 목록에서 삭제
    private void leaveChatRoom() {
        if (chatRoomId == null || currentUserId == null) return;

        db.collection("chats").document(chatRoomId)
                .update("participants", FieldValue.arrayRemove(currentUserId))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "채팅방을 나갔습니다.", Toast.LENGTH_SHORT).show();
                    finish(); // 채팅방 화면 닫기
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "오류가 발생했습니다.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "채팅방 나가기 실패", e);
                });
    }

    // 권한 요청
    private void requestPermissions() {
        String[] permissions = {
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.READ_MEDIA_IMAGES
        };
        permissionLauncher.launch(permissions);
    }

    // 이미지 선택 다이얼로그
    private void imgPickDialog() {
        String[] options = {"갤러리", "카메라"};

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("사진 전송")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // 갤러리
                        openGallery();
                    } else {
                        // 카메라
                        openCamera();
                    }
                })
                .show();
    }

    // 갤러리 열기
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    // 카메라 열기
    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "카메라를 사용할 수 없습니다", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "카메라 실행 오류", e);
        }
    }

    // Firebase Storage에 이미지 업로드
    private void uploadImgToFirebase(Uri imageUri) {
        if (imageUri == null) return;

        Toast.makeText(this, "이미지를 업로드 중입니다", Toast.LENGTH_SHORT).show();

        String fileName = UUID.randomUUID().toString() + ".jpg";
        StorageReference imageRef = storage.getReference()
                .child("chats")
                .child(chatRoomId)
                .child("images")
                .child(fileName);

        // 업로드
        UploadTask uploadTask = imageRef.putFile(imageUri);
        uploadTask.addOnSuccessListener(taskSnapshot -> {
            // 다운로드 URL 가져오기
            imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();
                sendImg(imageUrl);
                Toast.makeText(this, "이미지 전송 완료", Toast.LENGTH_SHORT).show();
            });
        }).addOnFailureListener(e -> {
            Log.e(TAG, "이미지 업로드 실패", e);
            Toast.makeText(this, "이미지 업로드 실패", Toast.LENGTH_SHORT).show();
        });
    }

    // Bitmap을 Firebase에 업로드
    private void uploadBitmapToFirebase(android.graphics.Bitmap bitmap) {
        Toast.makeText(this, "이미지 업로드 중...", Toast.LENGTH_SHORT).show();

        // Bitmap -> byte array
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] data = baos.toByteArray();

        // Storage 경로
        String fileName = UUID.randomUUID().toString() + ".jpg";
        StorageReference imageRef = storage.getReference()
                .child("chats")
                .child(chatRoomId)
                .child("images")
                .child(fileName);

        // 업로드
        UploadTask uploadTask = imageRef.putBytes(data);
        uploadTask.addOnSuccessListener(taskSnapshot -> {
            imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();
                sendImg(imageUrl);
                Toast.makeText(this, "이미지 전송 완료", Toast.LENGTH_SHORT).show();
            });
        }).addOnFailureListener(e -> {
            Log.e(TAG, "이미지 업로드 실패", e);
            Toast.makeText(this, "이미지 업로드 실패", Toast.LENGTH_SHORT).show();
        });
    }

    // 텍스트 메시지 전송
    private void sendMessage(String messageText) {
        Log.d(TAG, "sendMessage 호출됨: " + messageText);

        Map<String, Object> messageData = new HashMap<>();
        messageData.put("senderUid", currentUserId);
        messageData.put("text", messageText);
        messageData.put("messageType", "text");
        messageData.put("timestamp", FieldValue.serverTimestamp());

        messagesRef.add(messageData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "메시지 전송 성공");
                    updateChatRoom(messageText);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "메시지 전송 실패", e);
                });

        etMessage.setText("");
    }

    // 이미지 메시지 전송
    private void sendImg(String imageUrl) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("senderUid", currentUserId);
        messageData.put("imageUrl", imageUrl);
        messageData.put("messageType", "image");
        messageData.put("timestamp", FieldValue.serverTimestamp());

        messagesRef.add(messageData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "이미지 메시지 전송 성공");
                    updateChatRoom("사진을 보냈습니다");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "이미지 전송 실패", e);
                });
    }

    // 채팅방 정보 업데이트
    private void updateChatRoom(String lastMessage) {
        DocumentReference chatRoomDoc = db.collection("chats").document(chatRoomId);
        Map<String, Object> updates = new HashMap<>();

        // 기본 메시지 정보
        updates.put("lastMessage", lastMessage);
        updates.put("lastMessageAt", FieldValue.serverTimestamp());
        updates.put("readBy_" + currentUserId, true);

        if (chatRoomId != null && chatRoomId.contains("_")) {
            String[] parts = chatRoomId.split("_");
            if (parts.length >= 2) {
                // 앞의 두 개(사람 ID)만 참여자로 저장
                updates.put("participants", Arrays.asList(parts[0], parts[1]));
            }
        }

        // 방 정보 저장
        if (roomId != null) updates.put("roomId", roomId);
        if (roomRent != null) updates.put("roomPrice", roomRent.getText().toString());
        if (roomAddress != null) updates.put("roomAddress", roomAddress.getText().toString());

        String currentRoomImageUrl = getIntent().getStringExtra("roomImageUrl");
        if (currentRoomImageUrl != null) {
            updates.put("roomImageUrl", currentRoomImageUrl);
        }

        chatRoomDoc.set(updates, SetOptions.merge());
    }

    // 채팅방 읽음 처리
    private void markChatRead() {
        DocumentReference chatRoomDoc = db.collection("chats").document(chatRoomId);
        chatRoomDoc.update("readBy_" + currentUserId, true)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "채팅방 읽음 처리 완료");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "채팅방 읽음 처리 실패", e);
                });
    }

    // 실시간 메시지 로딩
    private void loadMessages() {
        Log.d(TAG, "loadMessages 시작");

        messagesRef.orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener(new EventListener<com.google.firebase.firestore.QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable com.google.firebase.firestore.QuerySnapshot snapshots,
                                        @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.w(TAG, "Listen failed.", e);
                            return;
                        }

                        if (snapshots == null) {
                            Log.w(TAG, "snapshots is null");
                            return;
                        }

                        Log.d(TAG, "스냅샷 받음. 문서 수: " + snapshots.size());

                        messageList.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            try {
                                String senderUid = doc.getString("senderUid");
                                String messageType = doc.getString("messageType");
                                Date timestamp = doc.getDate("timestamp");

                                Message message;
                                if ("image".equals(messageType)) {
                                    String imageUrl = doc.getString("imageUrl");
                                    message = new Message(senderUid, imageUrl, timestamp, "image");
                                } else {
                                    String text = doc.getString("text");
                                    message = new Message(senderUid, text, timestamp);
                                }

                                messageList.add(message);
                            } catch (Exception ex) {
                                Log.e(TAG, "메시지 파싱 오류", ex);
                            }
                        }

                        adapter.notifyDataSetChanged();

                        if (messageList.size() > 0) {
                            recyclerView.scrollToPosition(messageList.size() - 1);
                        }
                    }
                });
    }

}


