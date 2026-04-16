package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum SubscriptionStatus implements BaseEnum{
    SubscriptionApply(0,"订阅申请"),
    Subscription(1,"已订阅"),
    UnSubscriptionApply(2,"退订申请"),
    UnSubscription(3,"已退订"),
    NotSubscription(4,"未订阅");

    private final int code;
    private final String desc;

    SubscriptionStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public int getCode() {
        return this.code;
    }

    @Override
    public String getDescription() {
        return this.desc;
    }

    public static String getDescriptionByCode(Integer code){
        if(code == null){
            return null;
        }
        return Arrays.stream(SubscriptionStatus.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }

}
