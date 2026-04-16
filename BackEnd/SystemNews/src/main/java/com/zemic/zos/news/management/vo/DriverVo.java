package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;
@Data
public class DriverVo {
    private String id;
    private String creator;
    private String creatorName;
    private String name;
    private String code;
    private String no;
    private String department;
    private String departmentName;
    private String licenseType;
    private Date getTime;
    private String remark;
    private String contactPhone;
}
