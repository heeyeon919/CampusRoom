package com.example.loginactivity;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_SENT_TEXT = 1;
    private static final int VIEW_TYPE_RECEIVED_TEXT = 2;
    private static final int VIEW_TYPE_SENT_IMAGE = 3;
    private static final int VIEW_TYPE_RECEIVED_IMAGE = 4;

    private ArrayList<Message> messageList;
    private String currentUserId; // 현재 로그인된 사용자 uid

    public MessageAdapter(ArrayList<Message> messageList) {
        this.messageList = messageList;
        // 현재 사용자 id 가져와 내 메시지와 상대방 메시지 구분
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            this.currentUserId = "temp_user_id";
        }
    }

    // 특정 포지션의 메시지가 어떤 뷰 타입인지 결정
    @Override
    public int getItemViewType(int position) {
        Message message = messageList.get(position);
        // 메시지 발신자가 현재 사용자와 같은지 확인
        boolean isSentByMe = message.getSenderUid().equals(currentUserId);

        // 메시지 타입에 따라 4가지 중 하나 return
        if ("image".equals(message.getMessageType())) {
            return isSentByMe ? VIEW_TYPE_SENT_IMAGE : VIEW_TYPE_RECEIVED_IMAGE;
        } else {
            // 텍스트 메시지
            return isSentByMe ? VIEW_TYPE_SENT_TEXT : VIEW_TYPE_RECEIVED_TEXT;
        }
    }

    // 뷰 타입에 맞는 레이아웃 inflate, ViewHolder 생성함
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;

        switch (viewType) {
            case VIEW_TYPE_SENT_TEXT:
                // 내가 보낸 텍스트 메시지 레이아웃
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.sent_message_item, parent, false);
                return new TextMessageViewHolder(view);

            case VIEW_TYPE_RECEIVED_TEXT:
                // 상대방이 보낸 텍스트 메시지 레이아웃
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.receive_message_item, parent, false);
                return new TextMessageViewHolder(view);

            case VIEW_TYPE_SENT_IMAGE:
                // 내가 보낸 이미지 메시지 레이아웃
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.sent_img_item, parent, false);
                return new ImageMessageViewHolder(view);

            case VIEW_TYPE_RECEIVED_IMAGE:
                // 상대방이 보낸 이미지 메시지 레이아웃
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.receive_img_item, parent, false);
                return new ImageMessageViewHolder(view);

            default:
                // 기본값(에러 방지)
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.sent_message_item, parent, false);
                return new TextMessageViewHolder(view);
        }
    }

    // ViewHolder에 실제 메시지 데이터 바인딩
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messageList.get(position);

        if (holder instanceof TextMessageViewHolder) {
            // 텍스트 메시지인 경우 텍스트뷰에 내용 설정
            ((TextMessageViewHolder) holder).messageText.setText(message.getText());
        } else if (holder instanceof ImageMessageViewHolder) {
            // 이미지 메시지면 Picasso 써서 URL에서 이미지 표시
            String imageUrl = message.getImgUrl();

            if (imageUrl != null && !imageUrl.isEmpty()) {
                com.squareup.picasso.Picasso.get()
                        .load(imageUrl)
                        .error(R.drawable.ic_image_error)       // 에러 시 보여줄 이미지
                        .fit()                           // 이미지 크기 맞추기
                        .centerCrop()
                        .into(((ImageMessageViewHolder) holder).messageImage);
            } else {
                // 이미지 x
                ((ImageMessageViewHolder) holder).messageImage.setImageResource(R.drawable.oneroom);
            }
        }
    }

    // 전체 메시지 개수 반환
    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // 텍스트 메시지  ViewHolder
    static class TextMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;

        public TextMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.tv_message_text); // 텍스트뷰 id 연결
        }
    }

    // 이미지 메시지 ViewHolder
    static class ImageMessageViewHolder extends RecyclerView.ViewHolder {
        ImageView messageImage;

        public ImageMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageImage = itemView.findViewById(R.id.message_img);
        }
    }
}