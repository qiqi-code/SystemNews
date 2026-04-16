package com.zemic.zos.news.management.enums;

/**
 * 数据状态
 */
public enum Status {
    Active(0),
    Delete(1);

    /**
     * statusName
     */
    private final Integer code;

    Status(Integer code) {
        this.code = code;
    }

    /**
     * code
     */
    public Integer getCode() {
        return code;
    }
}
