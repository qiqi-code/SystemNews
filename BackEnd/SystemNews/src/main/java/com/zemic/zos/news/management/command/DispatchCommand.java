package com.zemic.zos.news.management.command;

import lombok.Data;

@Data
public class DispatchCommand {
    private String id;
    private String application;
    private Integer useVehicleType;
    private String vehicle;
    private String licensePlateNumber;
    private String driver;
    private String contactPhone;
}
