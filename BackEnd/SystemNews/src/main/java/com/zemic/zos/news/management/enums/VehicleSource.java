package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum VehicleSource implements BaseEnum{
    Inside(0,"公司车辆"),
    External(1,"外部租赁"),;

    private final int code;
    private final String desc;

    VehicleSource(int code, String desc) {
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
        return Arrays.stream(VehicleSource.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }
}
