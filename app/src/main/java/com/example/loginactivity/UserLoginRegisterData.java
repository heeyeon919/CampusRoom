package com.example.loginactivity;

public class UserLoginRegisterData {
    public String email;
    public String id;
    //public String pw;
    public String nickname;

    public UserLoginRegisterData() {}

    public UserLoginRegisterData(String email, String id, String nickname) {
        this.email = email;
        this.id = id;
        //this.pw = pw; 파라미터도 제거함
        this.nickname = nickname;
    }
}
