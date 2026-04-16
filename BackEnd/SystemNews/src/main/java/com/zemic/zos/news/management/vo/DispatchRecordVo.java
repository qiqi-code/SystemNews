package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class DispatchRecordVo {
    private String id;
    private Integer useVehicleType;
    private String useVehicleTypeStr;
    private String licensePlateNumber;
    private String vehicle;
    private String vehicleFileName;
    private String driver;
    private String driverName;
    private Date departureTime;
    private Date returnTime;
    private String contactPhone;
    private Integer departureStatus;;
    private String departureStatusStr;
}
