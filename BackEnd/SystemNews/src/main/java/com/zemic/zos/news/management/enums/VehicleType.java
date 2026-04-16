package com.zemic.zos.news.management.enums;

import java.util.Arrays;
import java.util.Optional;

public enum VehicleType implements BaseEnum {
//轿车、SUV、MPV、跑车、货车、越野汽车、自卸汽车、牵引汽车
    Gasoline(0, "轿车"),
    Diesel(1, "商务车"),
    OilElectricHybridPower(2, "大巴"),
    PlugInHybrid(3, "考斯特");


    private final int code;
    private final String desc;

    VehicleType(int code, String desc) {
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
        Optional<VehicleType> optional = Arrays.stream(VehicleType.values()).filter(x -> code == x.getCode()).findFirst();
        return optional.map(VehicleType::getDescription).orElse(null);
    }
}
