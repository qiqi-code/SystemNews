package com.zemic.zos.news.management.command;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleApplicationCommand implements Serializable {

    private String id;
    /**
     * 申请人
     */
    private String applyUser;

    private String applyDepartment;
    /**
     * 出发地
     */
    private String departureLocation;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm")
    private Date vehicleUsageTime;

    /**
     * 预计结束时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm")
    private Date expectedEndTime;

    /**
     * 目的地
     */
    private String destination;

    private String vehicle;

    private String reason;

    private List<String> files = new ArrayList<>();

    private String contactPhone;
    private Integer passengerNumber;
    private String passengerInformation;
    private Integer rideType;
    /**
     * 用车数量
     */
//    private Integer vehicleNumber;
    /**
     * 内部乘车人
     */
    private String internalPassenger;
    /**
     * 内部乘车人
     */
    private List<String> internalPassengers = new ArrayList<>();

    /**
     * 车型
     */
    private Integer vehicleType;
    /**
     * 存在航班
     */
    private Boolean existFlight;
    /**
     * 班次号
     */
    private String flightNumber;
    /**
     * 到达时间
     */
    private Date flightArrivalTime;
    /**
     * 是否跟车
     */
    private Boolean followCar;
    /**
     * 跟车电话
     */
    private String followPhone;
    private String followCarUser;
    /**
     * 用车原因
     */
    private String useVehicleReason;
    /**
     * 是否市外用车
     */
    private boolean offCityVehicle;
}
