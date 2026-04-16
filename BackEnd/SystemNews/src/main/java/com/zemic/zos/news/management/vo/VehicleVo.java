package com.zemic.zos.news.management.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = false)
@Data
public class VehicleVo {
    private String id;
    private String creator;
    private String creatorName;
    private String licensePlateNumber;
    private String mileage;
    private String fuelType;
    private String fuelTypeName;
    private String fuelGrade;
    private String fuelGradeName;
    private String brand;
    private String department;
    private String departmentName;
    private String driver;
    private String driverName;
    private String remark;
    private String boName;
    private List<FileVo> files = new ArrayList<>();
    private Integer vehicleType;
    private Integer passengerCapacity;
    private String vehicleTypeStr;
    private Integer vehicleSource;
    private String vehicleSourceStr;
    private Boolean enabled;
}
