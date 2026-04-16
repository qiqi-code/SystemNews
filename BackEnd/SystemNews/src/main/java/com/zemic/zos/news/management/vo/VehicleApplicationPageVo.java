package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;
@Data
public class VehicleApplicationPageVo {
    private String id;
    private String applyNo;
    private String applyUser;
    private String applyUserName;
    private String applyDepartment;
    private Date vehicleUsageTime;
    private Date applyTime;
    private Integer approvalStatus;
    private String approvalStatusStr;
    private String department;
    /**
     * 用车人
     */
    private String passenger = "";
    /**
     * 出发地
     */
    private String departureLocation;
    private String destination;
    private String reason;
    private Integer dispatchStatus;
    private String dispatchStatusStr;
    private Integer displayStatus;
    private String displayStatusStr;
    private Date dispatchTime;
}
