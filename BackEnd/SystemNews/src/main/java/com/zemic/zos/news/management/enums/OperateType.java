package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum OperateType implements BaseEnum {
    Add(0, "新增"),
    Edit(1, "编辑"),
    Delete(2, "删除");

    private Integer code;
    private String desc;

    OperateType(Integer code, String desc) {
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
