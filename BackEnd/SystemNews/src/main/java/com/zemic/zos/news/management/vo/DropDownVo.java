package com.zemic.zos.news.management.vo;

import lombok.Data;

@Data
public class DropDownVo {
    private String value;
    private String label;

    public DropDownVo(String value, String label) {
        this.value = value;
        this.label = label;
    }
}
