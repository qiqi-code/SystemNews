package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class VehicleDropDownVo {
    private String value;
    private String label;
    private String brand;

    private String driver;
    private String driverName;
    private String driverPhone;

    public VehicleDropDownVo(String value, String label, String brand, String driver, String driverName, String driverPhone) {
        this.value = value;
        this.label = label;
        this.brand = brand;
        this.driver = driver;
        this.driverName = driverName;
        this.driverPhone = driverPhone;
    }
}
