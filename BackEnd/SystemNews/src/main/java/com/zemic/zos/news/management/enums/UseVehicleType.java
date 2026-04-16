package com.zemic.zos.news.management.enums;

import java.util.Arrays;
import java.util.Optional;

public enum UseVehicleType implements BaseEnum{

    Internal(0, "公司车辆"),

    External(2, "外部租赁"),
    Other(1, "外派车辆");

    private final int code;
    private final String desc;
    @Override
    public int getCode() {
        return this.code;
    }

    @Override
    public String getDescription() {
        return this.desc;
    }

    UseVehicleType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String getDescriptionByCode(Integer code){
        if(code == null ){
            return null;
        }
        Optional<UseVehicleType> optional = Arrays.stream(UseVehicleType.values()).filter(x -> code == x.getCode()).findFirst();
        return optional.map(UseVehicleType::getDescription).orElse(null);
    }
}
