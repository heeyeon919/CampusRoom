package com.example.loginactivity;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MyListingsAdapter extends RecyclerView.Adapter<MyListingsAdapter.VH> {

    public static class Row {
        public final String listingId;
        public final Listing listing;

        public Row(String listingId, Listing listing) {
            this.listingId = listingId;
            this.listing = listing;
        }
    }

    public interface OnRowClick {
        void onClick(Row row);
    }

    public interface OnMoreClick {
        void onClick(Row row, View anchor);
    }

    private final ArrayList<Row> rows;
    private final OnRowClick onRowClick;
    private final OnMoreClick onMoreClick;

    public MyListingsAdapter(ArrayList<Row> rows, OnRowClick onRowClick, OnMoreClick onMoreClick) {
        this.rows = rows;
        this.onRowClick = onRowClick;
        this.onMoreClick = onMoreClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_listing, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Row row = rows.get(position);
        Listing l = row.listing;

        // 표시할 값 매핑
        h.tvTitle.setText(l.oneLine != null ? l.oneLine : "(제목 없음)");
        String addr = (l.address != null ? l.address : "");
        if (l.addressDetail != null && !l.addressDetail.isEmpty()) addr += " " + l.addressDetail;
        h.tvAddress.setText(addr);
        h.tvPrice.setText(Listing.formatPrice(l));
        if (h.tvMgmtFee != null) {
            String mg = (l.mgmtFee != null && !l.mgmtFee.isEmpty())
                    ? ("관리비 " + l.mgmtFee + "만원")
                    : "관리비 없음";
            h.tvMgmtFee.setText(mg);
        }

        // 아이템 클릭 → 상세
        h.itemView.setOnClickListener(v -> {
            if (onRowClick != null) onRowClick.onClick(row);
        });

        // 점3개 클릭 → 수정/삭제 메뉴
        h.btnMore.setOnClickListener(v -> {
            if (onMoreClick != null) onMoreClick.onClick(row, v);
        });
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAddress, tvPrice, tvMgmtFee;
        ImageButton btnMore;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnMore = itemView.findViewById(R.id.btnMore);
            tvMgmtFee = itemView.findViewById(R.id.tvMgmtFee);
        }
    }
}
