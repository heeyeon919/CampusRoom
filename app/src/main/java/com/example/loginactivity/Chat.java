package com.example.loginactivity;

import java.util.Date;

public class Chat {
    private int profile;
    private String nickname;
    private Date timestamp;
    private String last_message;
    private String chatroomID;
    private boolean isRead;
    private String roomId;
    private String roomPrice;
    private String roomAddress;
    private String roomImageUrl;

    public Chat() { }

    public Chat(int profile, String nickname, Date timestamp, String last_message, String chatroomID, boolean isRead, String roomId, String roomPrice, String roomAddress){
        this.profile = profile;
        this.nickname = nickname;
        this.timestamp = timestamp;
        this.last_message = last_message;
        this.chatroomID = chatroomID;
        this.isRead = isRead;
        this.roomId = roomId;
        this.roomPrice = roomPrice;
        this.roomAddress = roomAddress;
    }

    public int getProfile(){ return profile; }
    public String getNickname(){ return nickname; }
    public Date getTimestamp(){ return timestamp; }
    public String getLast_message(){ return last_message; }
    public String getChatroomID() { return chatroomID; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getRoomId() { return roomId; }
    public String getRoomPrice() { return roomPrice; }
    public String getRoomAddress() { return roomAddress; }
    public String getRoomImageUrl() { return roomImageUrl; }
    public void setRoomImageUrl(String roomImageUrl) { this.roomImageUrl = roomImageUrl; }
}