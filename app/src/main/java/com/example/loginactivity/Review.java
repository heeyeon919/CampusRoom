package com.example.loginactivity;

import java.util.Date;

public class Review {
    public Review() {}

    // 리뷰 고유 ID (Firestore 문서 ID)
    private String reviewId;

    // 누가 작성했는지 (작성자 정보)
    private String writerUid;
    private String writerNickname;
    private String writerProfileUrl;

    // 누구에게 리뷰를 남겼는지 (수신자 정보)
    private String targetUid;
    private String targetNickname;

    // 방 Id(어떤 방에 대한 리뷰인지 식별)
    private String roomId;

    // 리뷰 내용
    private String content;

    // 별점
    private float rating;

    // 작성일
    private Date timestamp;

    // 생성자
    public Review(String reviewId, String writerUid, String writerNickname, String writerProfileUrl,
                  String targetUid, String targetNickname, String content, float rating, Date timestamp, String roomId) {
        this.reviewId = reviewId;
        this.writerUid = writerUid;
        this.writerNickname = writerNickname;
        this.writerProfileUrl = writerProfileUrl;
        this.targetUid = targetUid;
        this.targetNickname = targetNickname;
        this.content = content;
        this.rating = rating;
        this.timestamp = timestamp;
        this.roomId = roomId;
    }

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public String getWriterUid() { return writerUid; }
    public void setWriterUid(String writerUid) { this.writerUid = writerUid; }
    public String getWriterNickname() { return writerNickname; }
    public void setWriterNickname(String writerNickname) { this.writerNickname = writerNickname; }
    public String getWriterProfileUrl() { return writerProfileUrl; }
    public void setWriterProfileUrl(String writerProfileUrl){
        this.writerProfileUrl = writerProfileUrl;
    }
    public String getTargetUid() { return targetUid; }
    public void setTargetUid(String targetUid){
        this.targetUid = targetUid;
    }
    public String getTargetNickname() { return targetNickname; }
    public void setTargetNickname(String targetNickname){
        this.targetNickname = targetNickname;
    }
    public String getContent() { return content; }
    public void setContent(String content){
        this.content = content;
    }
    public float getRating() { return rating; }
    public void setRating(float rating){
        this.rating = rating;
    }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp){
        this.timestamp = timestamp;
    }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId){
        this.roomId = roomId;
    }


}
