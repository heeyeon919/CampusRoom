package com.example.loginactivity;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.Holder> {
    ArrayList<Chat> list;

    private SimpleDateFormat timeFormat = new SimpleDateFormat("a h:mm");

    ChatListAdapter(ArrayList<Chat> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.chat_item, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Chat currentItem = list.get(position);

        holder.profile.setImageResource(currentItem.getProfile());
        holder.nickname.setText(currentItem.getNickname());
        holder.last_message.setText(currentItem.getLast_message());

        // Date 객체 가져와서 null이 아닐 때만 문자열로 변환
        if (currentItem.getTimestamp() != null) {
            holder.timestamp.setText(timeFormat.format(currentItem.getTimestamp()));
        } else {
            holder.timestamp.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        ImageView profile;
        TextView nickname;
        TextView timestamp;
        TextView last_message;

        public Holder(View itemView) {
            super(itemView);
            profile = itemView.findViewById(R.id.profile);
            nickname = itemView.findViewById(R.id.nickname);
            timestamp = itemView.findViewById(R.id.timestamp);
            last_message = itemView.findViewById(R.id.last_message);

            // 채팅 목록의 아이템 클릭했을 때 이벤트 처리
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        Chat clickedRoom = list.get(pos);

                        Intent intent = new Intent(v.getContext(), ChatRoomActivity.class);
                        intent.putExtra("chatRoomId", clickedRoom.getChatroomID());
                        intent.putExtra("partnerNickname", clickedRoom.getNickname());
                        intent.putExtra("roomId", clickedRoom.getRoomId());
                        intent.putExtra("roomRent", clickedRoom.getRoomPrice());
                        intent.putExtra("roomAddress", clickedRoom.getRoomAddress());
                        intent.putExtra("roomImageUrl", clickedRoom.getRoomImageUrl());

                        v.getContext().startActivity(intent);
                    }
                }
            });
        }
    }
}

