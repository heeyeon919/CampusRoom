package com.example.loginactivity;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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

public class ListingAdapter extends RecyclerView.Adapter<ListingAdapter.VH> {

    private final List<Listing> list;
    private final Context context;

    public ListingAdapter(List<Listing> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_listing, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Listing item = list.get(position);

        holder.tvPrice.setText(Listing.formatPrice(item));

        // 관리비 줄 (있을 때만 노출)
        if (!TextUtils.isEmpty(item.mgmtFee)) {
            holder.tvMgmt.setVisibility(View.VISIBLE);
            holder.tvMgmt.setText("관리비 " + item.mgmtFee + "만원");
        } else {
            holder.tvMgmt.setVisibility(View.GONE);
        }

        // 주소 + 상세주소 (짧게)
        String addr = safe(item.address);
        if (!TextUtils.isEmpty(item.addressDetail)) {
            addr += " " + item.addressDetail;
        }
        holder.tvAddress.setText(addr);

        // 우편번호 표시(있으면 보이기)
        if (!TextUtils.isEmpty(item.zipNo)) {
            holder.tvZipNo.setVisibility(View.VISIBLE);
            holder.tvZipNo.setText("우편번호 " + item.zipNo);
        } else {
            holder.tvZipNo.setVisibility(View.GONE);
        }

        // 한 줄 소개
        holder.tvOneLine.setText(safe(item.oneLine));

        // 썸네일: 네트워크 URL/스토리지 URL은 setImageURI로 안 뜰 수 있음 → Glide 사용
        String thumbUrl = null;
        if (item.photos != null && !item.photos.isEmpty()) {
            String first = item.photos.get(0);
            if (!TextUtils.isEmpty(first)) thumbUrl = first;
        }

        if (item.photos != null && !item.photos.isEmpty()) {
            Glide.with(holder.ivThumb)
                    .load(item.photos.get(0))
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(holder.ivThumb);
        } else {
            holder.ivThumb.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // 아이템 클릭 → 상세 화면
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ListingDetailActivity.class);
            intent.putExtra("listing", item);  // Listing 은 Serializable

            if (item.id != null) {
                intent.putExtra("listingId", item.id); // 추가
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvPrice, tvMgmt, tvAddress, tvZipNo, tvOneLine;
        ImageView ivThumb;
        TextView tvBadge;

        VH(@NonNull View itemView) {
            super(itemView);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvMgmt = itemView.findViewById(R.id.tvMgmt);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvZipNo = itemView.findViewById(R.id.tvZipNo);
            tvOneLine = itemView.findViewById(R.id.tvOneLine);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvBadge = itemView.findViewById(R.id.tvBadge);
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
