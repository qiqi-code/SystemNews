package com.zemic.zos.news.management.enums;

import java.util.Arrays;
import java.util.Optional;

public enum VehicleServiceType implements BaseEnum {
    Repair(0, "维修"),
    Maintenance(1, "保养"),
    Fuel(2, "加油"),
    Other(3, "其他");

    private final int code;
    private final String desc;

    VehicleServiceType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getDescription() {
        return desc;
    }

    public static String getDescriptionByCode(Integer code){
        if(code == null ){
            return null;
        }
        Optional<VehicleServiceType> optional = Arrays.stream(VehicleServiceType.values()).filter(x -> code == x.getCode()).findFirst();
        return optional.map(VehicleServiceType::getDescription).orElse(null);
    }
}
