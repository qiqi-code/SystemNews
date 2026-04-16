package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum DispatchStatus implements BaseEnum{
    UnDispatch(0,"待调度"),
    CompleteDispatch(1,"调度完成"),
    CancelDispatch(2,"调度终止");

    private final int code;
    private final String desc;

    DispatchStatus(int code, String desc) {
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
        return Arrays.stream(DispatchStatus.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }
}
