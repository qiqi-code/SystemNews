package com.zemic.zos.news.management.command;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class VehicleServiceCommand {
    private String id;
    private String vehicle;
    private Integer vehicleServiceType;
    private String licensePlateNumber;
    private String addUser;
    private List<String> files;
    private String remark;

    private String repairProject;
    private Date repairDate;
    private String repairLocation;
    private BigDecimal repairCost;

    private Integer maintenanceMileage;
    private Date maintenanceStartDate;
    private Date maintenanceEndDate;
    private BigDecimal maintenanceCost;

    private Integer fuelForm;
    private Integer fuelNumber;
    private Date fuelDate;
    private BigDecimal fuelCost;

    private String costProject;
    private Date costDate;
    private BigDecimal costAmount;
}
