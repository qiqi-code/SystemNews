package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class VehicleOutRecordVo {
    private String id;
    private Date vehicleUsageTime;
    /**
     * 出车时间
     */
    private Date departureTime;
    /**
     * 目的地
     */
    private String destination;
    private String departureLocation;
    private String internalPassenger;
    private String passengerInformation;
    private String passenger = "";
    private String applyUser;
    private String applyUserName;
    private String applyUserMobile;
    /**
     * 用车原因
     */
    private String reason;
    /**
     * 司机
     */
    private String driver;
    /**
     * 司机名字
     */
    private String driverName;
    /**
     * 驾照时间
     */
    private Date driverTime;
    /**
     * 司机单位部门
     */
    private String department;
    private Integer millage;
    private String files;
    private List<FileVo> fileVos;
}
