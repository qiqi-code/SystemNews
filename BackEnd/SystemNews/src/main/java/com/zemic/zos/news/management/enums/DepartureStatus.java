package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum DepartureStatus implements BaseEnum{
    UnDeparture(0,"待出车"),
    InDeparture(1,"出车中"),
    CompleteDeparture(2,"出车完成");

    private final int code;
    private final String desc;

    DepartureStatus(int code, String desc) {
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
        return Arrays.stream(DepartureStatus.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }
}
