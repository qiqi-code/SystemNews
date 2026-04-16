package com.zemic.zos.news.management.vo;

import com.sun.org.apache.xpath.internal.operations.Bool;
import lombok.Data;

import java.util.Date;

@Data
public class VehiclePageVo {
    private String id;
    private String creator;
    private String licensePlateNumber;
    private String mileage;
    private String fuelType;
    private String fuelGrade;
    private String brand;
    private String department;
    private String driver;
    private String driverName;
    private Date createDate;
    private String remark;
    private String files;
    private String vehicleFileId;
    private Boolean enabled;
    private Integer vehicleSource;
    private String vehicleSourceStr;
}
