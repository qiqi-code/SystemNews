package com.zemic.zos.news.management.vo;

import lombok.Data;

@Data
public class UserDropDown {
    private String id;
    private String code;
    private String name;
    private String no;
    private String mobile;

    public UserDropDown(String id, String code, String name, String no, String mobile) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.no = no;
        this.mobile = mobile;
    }
}
