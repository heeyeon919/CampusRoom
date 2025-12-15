package com.example.loginactivity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.google.firebase.firestore.Exclude;

public class Listing implements Serializable {

    public String id; // Firestore 문서ID (DB에는 저장 안 함)
    public String ownerUid;
    public String ownerType;
    public String address;
    public String addressDetail;
    public String zipNo;

    public String roomSizeUnit;
    public String roomSize;

    public String contractType;
    public String deposit;
    public String monthly;
    public String mgmtFee;

    public String moveInType;
    public String moveInDate;

    public String oneLine;
    public boolean depositAdjustable;

    public String campus;
    public String campusDistance;

    public String roomType;
    public String roomStructure;

    public List<String> extraOptions = new ArrayList<>();
    public List<String> photos = new ArrayList<>();
    public String intro;
    public long createdAt; //최신순 정렬용
    public Listing() {}
    public static String formatPrice(Listing item) {
        String contract = item.contractType == null ? "" : item.contractType.trim();
        String deposit = item.deposit == null ? "" : item.deposit.trim();
        String monthly = item.monthly == null ? "" : item.monthly.trim();

        if (deposit.isEmpty()) deposit = "0";
        if (monthly.isEmpty()) monthly = "0";
        if (contract.isEmpty()) contract = "월세";

        if ("전세".equals(contract)) {
            return "전세 " + deposit;
        } else {
            return contract + " " + deposit + "/" + monthly;
        }
    }

    public static Listing fromDraft(WriteFragment.ListingDraft draft) {
        Listing l = new Listing();
        l.ownerType = draft.ownerType;
        l.address = draft.address;
        l.addressDetail = draft.addressDetail;
        l.zipNo = draft.zipNo;
        l.roomSizeUnit = draft.roomSizeUnit;
        l.roomSize = draft.roomSize;
        l.contractType = draft.contractType;
        l.deposit = draft.deposit;
        l.monthly = draft.monthly;
        l.mgmtFee = draft.mgmtFee;
        l.moveInType = draft.moveInType;
        l.moveInDate = draft.moveInDate;
        l.oneLine = draft.oneLine;
        l.depositAdjustable = draft.depositAdjustable;
        l.campus = draft.campus;
        l.campusDistance = draft.campusDistance;
        l.roomType = draft.roomType;
        l.roomStructure = draft.roomStructure;
        l.extraOptions = new ArrayList<>(draft.extraOptions);
        l.photos = new ArrayList<>();
        l.intro = draft.intro;
        l.createdAt = System.currentTimeMillis();
        return l;
    }
}
