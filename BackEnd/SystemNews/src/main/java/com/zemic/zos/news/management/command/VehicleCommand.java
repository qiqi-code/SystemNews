package com.zemic.zos.news.management.command;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleCommand implements Serializable {

    private String id;

    private String creator;

    private String licensePlateNumber;

    private String mileage;

    private String fuelType;

    private String fuelGrade;

    private String brand;

    private String department;

    private String driver;

    private String remark;

    private List<String> files;
    private Integer vehicleType;
    private Integer passengerCapacity;
    private Integer vehicleSource;
}
