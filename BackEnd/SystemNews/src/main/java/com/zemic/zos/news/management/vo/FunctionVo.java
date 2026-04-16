package com.zemic.zos.news.management.vo;

import lombok.Data;

@Data
public class FunctionVo {
    private String key;
    private String name;
    private Integer order;

    public FunctionVo(String key, String name, Integer order) {
        this.key = key;
        this.name = name;
        this.order = order;
    }
}
