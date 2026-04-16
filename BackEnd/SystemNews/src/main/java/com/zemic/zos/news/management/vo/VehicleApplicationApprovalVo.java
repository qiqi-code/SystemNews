package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class VehicleApplicationApprovalVo {

    private String id;
    private Integer approvalStatus;
    private String approvalStatusStr;
    private String applyUser;
    private String applyUserName;
    /**
     * 出发地
     */
    private String departureLocation;
    /**
     * 目的地
     */
    private String destination;
    /**
     * 用车时间
     */
    private Date vehicleUsageTime;
    private Date expectedEndTime;
    private String vehicle;
    /**
     * 用车数量
     */
    private Integer vehicleNumber;
    /**
     * 乘车人数
     */
    private Integer passengerNumber;
    /**
     * 内部乘车人
     */
    private String internalPassenger;
    /**
     * 内部乘车人
     */
    private String internalPassengerStr;
    /**
     * 内部乘车人
     */
    private Integer internalPassengerNumber;
    /**
     * 外部乘车人
     */
    private String passengerInformation;
    private String reason;
    private Date applyTime;
    private String department;
    private String departmentName;
    private Integer approvalLevel;
    private List<ApprovalRecordVo> approvalRecordVoList = new ArrayList<>();
    private List<FileVo> files = new ArrayList<>();

    private String contactPhone;
    //乘车类型
    private Integer rideType;
    //乘车类型
    private String rideTypeStr;
    //调度状态
    private Integer dispatchStatus;
    //调度状态
    private String dispatchStatusStr;

    /**
     * 调度记录
     */
    private List<DispatchRecordVo> dispatchRecordVoList = new ArrayList<>();
    /**
     * 调度人
     */
    private String dispatchUser;
    private String dispatchUserName;
    /**
     * 调度时间
     */
    private Date dispatchTime;
    /**
     * 调度时间
     */
    private Integer departureStatus;


    /**
     * 车型
     */
    private Integer vehicleType;
    private String vehicleTypeStr;
    /**
     * 存在航班
     */
    private boolean existFlight;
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
    private int followCar;
    private String followCarUser;
    private String followCarUserName;
    /**
     * 跟车电话
     */
    private String followPhone;
    /**
     * 用车事由
     */
    private String useVehicleReason;
    private int offCityVehicle;

    private List<NextApprovalUserVo> unApprovalUsers = new ArrayList<>();

}
