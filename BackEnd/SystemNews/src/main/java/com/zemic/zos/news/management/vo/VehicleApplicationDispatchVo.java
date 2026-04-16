package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleApplicationDispatchVo {

    private String id;
    private String orgId;
    private String bindId;
    private Date createDate;
    private String createUser;
    private Date updateDate;
    private String updateUser;
    private Integer isSend;
    private String application;
    private Integer useVehicleType;
    private String licensePlateNumber;
    private String vehicle;
    private String driver;
    private Date departureTime;
    private Date returnTime;
    private String contactPhone;
    private Integer departureStatus;
    private Boolean status;

    private Date applyDepartureTime;
    private Date applyReturnTime;
}
