package com.zemic.zos.news.management.enums;

import com.alibaba.druid.util.StringUtils;

import java.util.Arrays;

/**
 * 批次类型
 */
public enum FuelType implements BaseEnum {

    Gasoline(0, "汽油"),
    Diesel(1, "柴油"),
    OilElectricHybridPower(2, "油电混合动力"),
    PlugInHybrid(3, "插电式混合动力"),
    AddProgram(4, "增程式"),
    PureElectric(5, "纯电动");



    private final int code;
    private final String desc;

    FuelType(int code, String desc) {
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

    public static String getDescriptionByCode(String code){
        if(StringUtils.isEmpty(code)){
            return null;
        }
        return Arrays.stream(FuelType.values()).filter(x -> code.equals(String.valueOf(x.getCode()))).map(FuelType::getDescription).findFirst().orElse(null);
    }
    public static String getDescriptionByCode(Integer code){
        if(code == null){
            return null;
        }
        return Arrays.stream(FuelType.values()).filter(x -> code == x.getCode()).map(FuelType::getDescription).findFirst().orElse(null);
    }
}
