package com.example.loginactivity;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class PhotoThumbAdapter extends RecyclerView.Adapter<PhotoThumbAdapter.VH> {

    public interface OnThumbClick {
        void onClick(int position, String uri);
    }

    private final List<String> items;
    private final OnThumbClick onThumbClick;

    public PhotoThumbAdapter(List<String> items, OnThumbClick onThumbClick) {
        this.items = items;
        this.onThumbClick = onThumbClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_photo_thumb, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String uri = items.get(position);

        Glide.with(h.itemView)
                .load(uri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(h.ivThumb);

        // 대표 사진 표시: 첫 번째
        h.tvCover.setVisibility(position == 0 ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            String u = items.get(pos); //
            if (onThumbClick != null && !TextUtils.isEmpty(u)) {
                onThumbClick.onClick(pos, u);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvCover;
        VH(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvCover = itemView.findViewById(R.id.tvCover);
        }
    }
}
