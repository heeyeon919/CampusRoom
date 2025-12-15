package com.example.loginactivity;

import java.io.Serializable;

public class FilterCriteria implements Serializable {
    private static final long serialVersionUID = 1L;
    // 거래유형: null 또는 "전체" 이면 필터 안 함
    public String contractType;

    // 금액 필터 (null 이면 제한 없음)
    public Integer minDeposit;
    public Integer maxDeposit;
    public Integer minMonthly;
    public Integer maxMonthly;

    // 옵션들 (true 면 그 옵션이 반드시 포함되어야 함)
    public boolean petOnly;
    public boolean elevatorOnly;
    public boolean rooftopOnly;
    public boolean duplexOnly;
    public boolean hasukOnly;
    public boolean above3FOnly;
}

