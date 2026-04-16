package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import com.alibaba.druid.util.StringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
public class VehicleModel extends Entity{
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_VEHICLE";
    public static final String FIELD_ID = "ID";
    public static final String FIELD_CREATOR = "CREATOR"; //添加人
    public static final String FIELD_LICENSEPLATENUMBER = "LICENSEPLATENUMBER"; //车牌号
    public static final String FIELD_MILEAGE = "MILEAGE"; //里程
    public static final String FIELD_FUELTYPE = "FUELTYPE"; //燃料类型
    public static final String FIELD_FUELGRADE = "FUELGRADE"; //燃料标号
    public static final String FIELD_BRAND = "BRAND"; //车辆品牌
    public static final String FIELD_DEPARTMENT = "DEPARTMENT"; //所属部门
    public static final String FIELD_DRIVER = "DRIVER"; //绑定司机
    public static final String FIELD_REMARK = "REMARK"; //备注
    public static final String FIELD_FILES = "FILES"; //文件
    public static final String FIELD_VEHICLETYPE = "VEHICLETYPE"; //类型
    public static final String FIELD_PASSENGERCAPACITY = "PASSENGERCAPACITY"; //载客人数
    public static final String FIELD_ENABLED = "ENABLED";
    public static final String FIELD_VEHICLESOURCE = "VEHICLESOURCE";

    private String creator;
    private String licensePlateNumber;
    private String mileage;
    private String fuelType;
    private String fuelGrade;
    private String brand;
    private String department;
    private String driver;
    private String remark;
    private String files;
    private Integer vehicleType;
    private Integer passengerCapacity;
    private Boolean enabled;
    private Integer vehicleSource;

    public static BO getVehicleModelBO(VehicleModel vehicleModel){
        BO rowData = new BO();
        if (StringUtils.isEmpty(vehicleModel.getId())) {
            rowData.set(VehicleModel.FIELD_ID, UUIDGener.getUUID());
        } else {
            //文件关联的
            rowData.set(VehicleModel.FIELD_ID, vehicleModel.getId());
        }
        rowData.set(VehicleModel.FIELD_CREATOR, vehicleModel.getCreator());
        rowData.set(VehicleModel.FIELD_LICENSEPLATENUMBER, vehicleModel.getLicensePlateNumber());
        rowData.set(VehicleModel.FIELD_MILEAGE, vehicleModel.getMileage());
        rowData.set(VehicleModel.FIELD_FUELTYPE, vehicleModel.getFuelType());
        rowData.set(VehicleModel.FIELD_FUELGRADE, vehicleModel.getFuelGrade());
        rowData.set(VehicleModel.FIELD_DEPARTMENT, vehicleModel.getDepartment());
        rowData.set(VehicleModel.FIELD_DRIVER, vehicleModel.getDriver());
        rowData.set(VehicleModel.FIELD_REMARK, vehicleModel.getRemark());
        rowData.set(VehicleModel.FIELD_BRAND, vehicleModel.getBrand());
        rowData.set(VehicleModel.FIELD_FILES, vehicleModel.getFiles());
        rowData.set(VehicleModel.FIELD_VEHICLETYPE, vehicleModel.getVehicleType());
        rowData.set(VehicleModel.FIELD_PASSENGERCAPACITY, vehicleModel.getPassengerCapacity());
        rowData.set(VehicleModel.FIELD_ENABLED, vehicleModel.getEnabled());
        rowData.set(VehicleModel.FIELD_VEHICLESOURCE, vehicleModel.getVehicleSource());
        return rowData;
    }

}
