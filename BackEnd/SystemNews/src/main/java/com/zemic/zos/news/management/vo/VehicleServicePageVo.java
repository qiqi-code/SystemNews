package com.zemic.zos.news.management.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = false)
@Data
public class VehicleServicePageVo{
    private String id;
    private String vehicle;
    private Integer vehicleServiceType;
    private String vehicleServiceTypeStr;
    private String licensePlateNumber;
    private String addUser;
    private String addUserName;
    private List<FileVo> files = new ArrayList<>();
    private String remark;
    private Date registrationTime;
    private String repairProject;
    private Date repairDate;
    private String repairLocation;
    private BigDecimal repairCost;
    private Integer maintenanceMileage;
    private Date maintenanceStartDate;
    private Date maintenanceEndDate;
    private BigDecimal maintenanceCost;
    private Integer fuelForm;
    private String fuelFormStr;
    private Integer fuelNumber;
    private String fuelNumberStr;
    private Date fuelDate;
    private BigDecimal fuelCost;
    private String costProject;
    private Date costDate;
    private BigDecimal costAmount;
}
