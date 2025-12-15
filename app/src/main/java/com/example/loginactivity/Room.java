package com.example.loginactivity;

import java.util.Date;
import java.util.UUID;

public class Room {
    private int photo;
    private String imageUrl; // [추가] 서버 이미지 URL 저장용
    private String structure;
    private String rent;
    private String size;
    private String floor;
    private String address;
    private String etcOptions;
    private boolean isfinished; //중개 종료 여부(임시)
    private String roomId;
    private boolean isFavorite;
    private Date createDate;

    public Room(){}

    public Room(int photo, String structure, String rent, String size, String floor, String address, String etc_options, boolean isfinished){
        this.photo = photo;
        this.structure = structure;
        this.rent = rent;
        this.size = size;
        this.floor = floor;
        this.address = address;
        this.etcOptions = etc_options;
        this.isfinished = isfinished;
        this.roomId = UUID.randomUUID().toString(); // 새 방 생성 시 임시 id 부여
        this.isFavorite = true; // 기본값: true
    }


    public int getPhoto() {
        return photo;
    }
    public void setPhoto(int photo){
        this.photo = photo;
    }

    public String getStructure() {
        return structure;
    }
    public void setStructure(String structure){
        this.structure = structure;
    }

    public String getRent() {
        return rent;
    }

    public void setRent(String rent){
        this.rent = rent;
    }

    public String getSize() {
        return size;
    }
    public void setSize(String size){
        this.size = size;
    }

    public String getFloor() {
        return floor;
    }
    public void setFloor(String floor){
        this.floor = floor;
    }

    public String getAddress() {
        return address;
    }
    public void setAddress(String address){
        this.address = address;
    }

    public String getEtcOptions() {
        return etcOptions;
    }

    public void setEtcOptions(String etcOptions){
        this.etcOptions = etcOptions;
    }

    public String getRoomId() {
        return roomId;
    }
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public boolean isFavorite(){
        return isFavorite;
    }
    public void setFavorite(boolean favorite){
        isFavorite = favorite;
    }

    // 중개 종료 여부(임시)
    public boolean isFinished() {
        return isfinished;
    }
    public void setFinished(boolean finished) {
        isfinished = finished;
    }

    public Date getCreateDate(){
        return createDate;
    }
    public void setCreateDate(Date createDate){
        this.createDate = createDate;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

}
