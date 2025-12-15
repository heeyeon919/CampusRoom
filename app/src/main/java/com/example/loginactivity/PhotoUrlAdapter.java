package com.example.loginactivity;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PhotoUrlAdapter extends RecyclerView.Adapter<PhotoUrlAdapter.VH> {

    public interface OnPhotoClick {
        void onClick(String url);
    }

    private final ArrayList<String> urls;
    private final Context context;
    private final OnPhotoClick onClick;

    public PhotoUrlAdapter(ArrayList<String> urls, Context context, OnPhotoClick onClick) {
        this.urls = urls;
        this.context = context;
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ImageView iv = new ImageView(context);
        int size = (int) (90 * context.getResources().getDisplayMetrics().density);
        RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(size, size);
        lp.setMargins(16, 16, 16, 16);
        iv.setLayoutParams(lp);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        return new VH(iv);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        String url = urls.get(position);

        holder.iv.setOnClickListener(v -> {
            if (onClick != null) onClick.onClick(url);
        });
    }

    @Override
    public int getItemCount() {
        return urls == null ? 0 : urls.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        public VH(@NonNull View itemView) {
            super(itemView);
            iv = (ImageView) itemView;
        }
    }
}
