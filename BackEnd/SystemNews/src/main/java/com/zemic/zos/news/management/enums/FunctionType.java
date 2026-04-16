package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum FunctionType implements BaseEnum {
    AdminSet(0, "管理员设置"),
    SubscribeGroup(1, "订阅分组"),
    SubscribeApproval(2, "订阅审批"),
    AddSubscribe(3, "新增订阅号"),
    AddNews(4, "新增快讯"),
    ApplySubscribe(5, "订阅申请"),
    CancelSubscribe(6, "取消订阅");

    private Integer code;
    private String desc;

    FunctionType(Integer code, String desc) {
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

    public static String getDescriptionByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(SubscriptionStatus.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }
}
