package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class DriverDropDownVo {
    private String value;
    private String label;
    private Date driveTime;
    private String mobile;

    public DriverDropDownVo(String value, String label, Date driveTime, String mobile) {
        this.value = value;
        this.label = label;
        this.driveTime = driveTime;
        this.mobile = mobile;
    }
}
