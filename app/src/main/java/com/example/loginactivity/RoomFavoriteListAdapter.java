package com.example.loginactivity;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class RoomFavoriteListAdapter extends RecyclerView.Adapter<RoomFavoriteListAdapter.Holder>{
    private ArrayList<Room> list;
    private Context context;
    private final String currentUserId;
    private final FirebaseFirestore db;
    private final String TAG = "RoomAdapter";

    public RoomFavoriteListAdapter(ArrayList<Room> list, Context context){
        this.list = list;
        this.context = context;
        this.db = FirebaseFirestore.getInstance();
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() :
                "unknown_user";
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.room_item, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Room currentItem = list.get(position);

        // 데이터 바인딩
        if (currentItem.getImageUrl() != null && !currentItem.getImageUrl().isEmpty()) {
            com.squareup.picasso.Picasso.get()
                    .load(currentItem.getImageUrl()) // URL 로드
                    .error(R.drawable.ic_image_error)
                    .fit()
                    .centerCrop()
                    .into(holder.photo); // ImageView에 넣기
        }
        else if (currentItem.getPhoto() != 0) {
            holder.photo.setImageResource(currentItem.getPhoto());
        }
        else {
            holder.photo.setImageResource(R.drawable.oneroom);
        }

        // 데이터 바인딩
        holder.structure.setText(currentItem.getStructure());
        holder.rent.setText(currentItem.getRent());
        holder.size.setText(currentItem.getSize());
        holder.floor.setText(currentItem.getFloor());
        holder.address.setText(currentItem.getAddress());
        holder.etcOptions.setText(currentItem.getEtcOptions());

        // 찜 버튼 상태
        if (currentItem.isFavorite()) {
            holder.favoriteBtn.setImageResource(R.drawable.ic_favorite_filled); // 하트
        } else {
            holder.favoriteBtn.setImageResource(R.drawable.ic_favorite); // 빈 하트
        }

        // 3. 중개 종료 표시/숨김
        if (currentItem.isFinished()) {
            holder.overlayDark.setVisibility(View.VISIBLE);
            holder.closedBadge.setVisibility(View.VISIBLE);
        } else {
            holder.overlayDark.setVisibility(View.GONE);
            holder.closedBadge.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class Holder extends RecyclerView.ViewHolder {
        ImageView photo;
        TextView structure;
        TextView rent;
        TextView size;
        TextView floor;
        TextView address;
        TextView etcOptions;
        ImageButton favoriteBtn;
        View overlayDark;
        TextView closedBadge;

        public Holder(View itemView) {
            super(itemView);
            // View 연결
            structure = itemView.findViewById(R.id.structure);
            photo = itemView.findViewById(R.id.room_photo);
            rent = itemView.findViewById(R.id.rent);
            size = itemView.findViewById(R.id.size);
            floor = itemView.findViewById(R.id.floor);
            address = itemView.findViewById(R.id.address);
            etcOptions = itemView.findViewById(R.id.etc_options);
            favoriteBtn = itemView.findViewById(R.id.btn_favorite);
            overlayDark = itemView.findViewById(R.id.overlay_dark);
            closedBadge = itemView.findViewById(R.id.closed_badge);

            // 찜 버튼 클릭 리스너 (찜 해제)
            favoriteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = getBindingAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    Room clickedRoom = list.get(pos);

                    if (clickedRoom.isFavorite()) {
                        list.remove(pos);
                        notifyItemRemoved(pos);
                        deleteFavoriteFromFirebase(clickedRoom.getRoomId());
                        Toast.makeText(v.getContext(), "찜 목록에서 삭제되었습니다.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            // 방 아이템 클릭 리스너
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        Room clickedRoom = list.get(pos);
                        Intent intent = new Intent(v.getContext(), ListingDetailActivity.class);
                        intent.putExtra("listingId", clickedRoom.getRoomId());
                        v.getContext().startActivity(intent);

                        Toast.makeText(v.getContext(), clickedRoom.getStructure() + " 상세 페이지로 이동", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    // Firebase에서 찜 삭제
    private void deleteFavoriteFromFirebase(String roomId) {
        if (currentUserId.equals("unknown_user")) {
            Log.e(TAG, "사용자 ID가 없습니다.");
            return;
        }

        db.collection("users").document(currentUserId)
                .collection("favorites").document(roomId)
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "찜 DB 삭제 완료: " + roomId))
                .addOnFailureListener(e -> Log.e(TAG, "찜 DB 삭제 실패", e));
    }}