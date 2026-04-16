package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ExportDataVo {
    private String applyNo;
    private String applyUser;
    private Date applyTime;
    private String departureLocation;
    private String destination;
    private String internalPassenger;
    private String passengerInformation;
    private String licensePlateNumber;
    private Integer useVehicleType;
    private Date departureTime;
    private Date returnTime;
    private String millage;
    private Integer vehicleSource;
    private String driver;
    private String driverMobile;
}
