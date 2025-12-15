package com.example.loginactivity;

import java.util.Date;

public class Message {

    private String senderUid;
    private String text;
    private Date timestamp;
    private String imgUrl;
    private String messageType;

    public Message() { }

    // 텍스트 메시지 생성자
    public Message(String senderUid, String text, Date timestamp) {
        this.senderUid = senderUid;
        this.text = text;
        this.timestamp = timestamp;
        this.messageType = "text";
    }

    // 이미지 메시지 생성자
    public Message(String senderUid, String imgUrl, Date timestamp, String messageType) {
        this.senderUid = senderUid;
        this.imgUrl = imgUrl;
        this.timestamp = timestamp;
        this.messageType = messageType;
    }

    public String getSenderUid() {
        return senderUid;
    }

    public String getText() {
        return text;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
}