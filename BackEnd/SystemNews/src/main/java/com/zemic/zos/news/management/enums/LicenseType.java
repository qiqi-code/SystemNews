package com.zemic.zos.news.management.enums;

/**
 * 批次类型
 */
public enum LicenseType implements BaseEnum {

    A1(1, "大型载客汽车，即车身超过6米的，可以乘坐20人以上的大巴车"),
    A2(2, "转型"),
    A3(3, "转型"),
    B1(4, "转型"),
    B2(5, "转型"),
    C1(6, "大型载客汽车，即车身超过6米的，可以乘坐20人以上的大巴车"),
    C2(7, "转型"),
    C3(8, "转型"),
    C4(9, "转型"),
    C5(10, "转型"),
    D(11, "转型"),
    E(12, "转型"),
    F(13, "转型"),
    M(14, "转型"),
    N(15, "转型"),
    P(16, "转型");



    private final int code;
    private final String desc;

    LicenseType(int code, String desc) {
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
}
