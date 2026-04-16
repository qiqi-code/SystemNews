package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleOutStatisticsVo {
    private String id;

    private String licensePlateNumber;
    private Date departureTime;
    private Date returnTime;
    private Integer useVehicleType;
    private String useVehicleTypeStr;
    private String driver;
    private String driverName;
    private String departureLocation;
    private String destination;
    private String applyUser;
    private String applyUserName;
    private String department;
    private String applyDepartmentName;
    private Integer vehicleSource;
    private String vehicle;
    private String vehicleSourceStr;
    private String vehicleFileName;

}
