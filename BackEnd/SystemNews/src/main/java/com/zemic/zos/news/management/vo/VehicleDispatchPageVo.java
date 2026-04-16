package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleDispatchPageVo {

    private String id;
    private Date vehicleUsageTime;
    /**
     * 出发地
     */
    private String departureLocation;
    private String destination;
    /**
     * 用车人
     */
    private String passenger = "";
    private String applyUser;
    private String applyUserName;
    private String contactPhone;
    private Integer departureStatus;
    private String departureStatusStr;

    private boolean showDeparture;

}
