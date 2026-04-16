package com.zemic.zos.news.management.enums;

import com.alibaba.druid.util.StringUtils;

import java.util.Arrays;

/**
 * 批次类型
 */
public enum FuelGrade implements BaseEnum {

    Gasoline92(0, "92号汽油"),
    Gasoline95(1, "95号汽油"),
    Gasoline98(2, "98号汽油"),
    Gasoline90(3, "90号汽油"),
    Gasoline93(4, "93号汽油"),
    Gasoline97(5, "97号汽油"),
    Gasoline89(6, "89号汽油"),
    Gasoline10(100, "10号柴油"),
    Gasoline5(101, "5号柴油"),
    Gasoline0(102, "0号柴油"),
    GasolineNegative10(103, "-10号柴油"),
    GasolineNegative20(104, "-20号柴油"),
    GasolineNegative35(105, "-35号柴油"),
    GasolineNegative50(106, "-50号柴油");

    private final int code;
    private final String desc;

    FuelGrade(int code, String desc) {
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
        return Arrays.stream(FuelGrade.values()).filter(x -> code.equals(String.valueOf(x.getCode()))).map(FuelGrade::getDescription).findFirst().orElse(null);
    }
    public static String getDescriptionByCode(Integer code){
        if(code == null){
            return null;
        }
        return Arrays.stream(FuelGrade.values()).filter(x -> code == x.getCode()).map(FuelGrade::getDescription).findFirst().orElse(null);
    }
}
