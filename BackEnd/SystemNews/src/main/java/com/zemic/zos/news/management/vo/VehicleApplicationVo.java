package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class VehicleApplicationVo {

    private String id;
    private String applyUser;
    private String applyUserName;
    private Date vehicleUsageTime;
    private String destination;
    private String vehicle;
    private String brand;
    private String licensePlateNumber;
    private String reason;
    private Integer approvalStatus;
    private String approvalStatusStr;
    private Date applyTime;
    private String department;
    private String departmentName;
    private Integer approvalLevel;
    private List<FileVo> files = new ArrayList<>();
    private String contactPhone;
    //乘车人数
    private Integer passengerNumber;
    //乘车人信息
    private String passengerInformation;
    //乘车类型
    private Integer rideType;
    //乘车类型
    private String rideTypeStr;
    /**
     * 预计结束时间
     */
    private Date expectedEndTime;

    /**
     * 出发地点
     */
    private String departureLocation;
    /**
     * 用车数量
     */
    private Integer vehicleNumber;
    /**
     * 内部乘车人
     */
    private String internalPassenger;
    private Integer internalPassengerNumber;

}
