package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class DepartureCalendarVo {

    /**
     * 调度Id
     */
    private String id;

    private String applyId;
    private String applyNo;
    private String applyUser;
    private String applyUserName;
    private Date applyTime;
    private String contactPhone;
    private Date vehicleUsageTime;
    private String departureLocation;
    private String destination;
    /**
     * 用车人
     */
    private String internalPassenger;
    private String passengerInformation;
    private String passenger = "";

    /**
     * 司机信息
     */
    private String driver;
    private String driverContactPhone;
    private Integer useVehicleType;
    private String useVehicleTypeStr;
    private Integer departureStatus;
    private String departureStatusStr;
    private Integer displayStatus;
    private String displayStatusStr;


    /**
     * 车辆信息
     */
    private String vehicle;
    private String licensePlateNumber;
    /**
     * 用车原因
     */
    private String reason;

    private Integer millage;
    private String files;
    private List<FileVo> fileVos;

}
