package com.zemic.zos.news.management.command;


import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverCommand implements Serializable {

    @JSONField(name = "id")
    private String id;

    @JsonProperty("creator")
    private String creator;

    @JsonProperty("name")
    private String name;

    @JsonProperty("code")
    private String code;

    @JsonProperty("department")
    private String department;

    @JsonProperty("licenseType")
    private String licenseType;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @JsonProperty("getTime")
    private Date getTime;

    @JsonProperty("remark")
    private String remark;

    private String contactPhone;

}
