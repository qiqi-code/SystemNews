package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleOutPageVo {
    /**
     * 调度Id
     */
    private String id;
    private String applyId;
    private String applyUser;
    private String applyUserName;
    private Date vehicleUsageTime;
    private String departureLocation;
    private String destination;
    /**
     * 用车人
     */
    private String internalPassenger;
    private String passengerInformation;
    private String passenger = "";
    private Integer departureStatus;
    private String departureStatusStr;

    private String contactPhone;
    private String driver;
    private Integer useVehicleType;
    private boolean existFlight;
    private String flightNumber;
    private Date flightArrivalTime;

    private boolean showDeparture;
    private Integer displayStatus;
    private String displayStatusStr;
}
