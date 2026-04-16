package com.zemic.zos.news.management.enums;

import java.util.Arrays;
import java.util.Optional;

public enum RideType implements BaseEnum {
//轿车、SUV、MPV、跑车、货车、越野汽车、自卸汽车、牵引汽车
    Gasoline(0, "送到即可"),
    Diesel(1, "全程保障");


    private final int code;
    private final String desc;

    RideType(int code, String desc) {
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
        Optional<RideType> optional = Arrays.stream(RideType.values()).filter(x -> code == x.getCode()).findFirst();
        return optional.map(RideType::getDescription).orElse(null);
    }
}
