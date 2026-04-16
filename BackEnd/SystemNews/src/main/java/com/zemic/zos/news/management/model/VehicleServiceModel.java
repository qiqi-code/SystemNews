package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import com.alibaba.druid.util.StringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class VehicleServiceModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_VM_VEHICLESERVICE";
    public static final String FIELD_VEHICLE = "VEHICLE";
    public static final String FIELD_LICENSEPLATENUMBER = "LICENSEPLATENUMBER";
    public static final String FIELD_VEHICLESERVICETYPE = "VEHICLESERVICETYPE";
    public static final String FIELD_ADDUSER = "ADDUSER";
    public static final String FIELD_FILES = "FILES";
    public static final String FIELD_REMARK = "REMARK";
    public static final String FIELD_REGISTRATIONTIME = "REGISTRATIONTIME";
    public static final String FIELD_REPAIRPROJECT = "REPAIRPROJECT";
    public static final String FIELD_REPAIRDATE = "REPAIRDATE";
    public static final String FIELD_REPAIRLOCATION = "REPAIRLOCATION";
    public static final String FIELD_REPAIRCOST = "REPAIRCOST";
    public static final String FIELD_MAINTENANCEMILEAGE = "MAINTENANCEMILEAGE";
    public static final String FIELD_MAINTENANCESTARTDATE = "MAINTENANCESTARTDATE";
    public static final String FIELD_MAINTENANCEENDDATE = "MAINTENANCEENDDATE";
    public static final String FIELD_MAINTENANCECOST = "MAINTENANCECOST";
    public static final String FIELD_FUELFORM = "FUELFORM";
    public static final String FIELD_FUELNUMBER = "FUELNUMBER";
    public static final String FIELD_FUELDATE = "FUELDATE";
    public static final String FIELD_FUELCOST = "FUELCOST";
    public static final String FIELD_COSTPROJECT = "COSTPROJECT";
    public static final String FIELD_COSTDATE = "COSTDATE";
    public static final String FIELD_COSTAMOUNT = "COSTAMOUNT";
    public static final String FIELD_STATUS = "STATUS";

    private String vehicle;
    private Integer vehicleServiceType;
    private String licensePlateNumber;
    private String addUser;
    private String files;
    private String remark;
    private Date registrationTime;
    private String repairProject;
    private Date repairDate;
    private String repairLocation;
    private BigDecimal repairCost;
    private Integer maintenanceMileage;
    private Date maintenanceStartDate;
    private Date maintenanceEndDate;
    private BigDecimal maintenanceCost;
    private Integer fuelForm;
    private Integer fuelNumber;
    private Date fuelDate;
    private BigDecimal fuelCost;
    private String costProject;
    private Date costDate;
    private BigDecimal costAmount;
    private Boolean status;


    public static BO getVehicleServiceModelBO(VehicleServiceModel vehicleServiceModel){
        BO rowData = new BO();
        if (StringUtils.isEmpty(vehicleServiceModel.getId())) {
            rowData.set(FIELD_ID, UUIDGener.getUUID());
        } else {
            //文件关联的
            rowData.set(FIELD_ID, vehicleServiceModel.getId());
        }
        rowData.set(VehicleServiceModel.FIELD_ADDUSER, vehicleServiceModel.getAddUser());
        rowData.set(VehicleServiceModel.FIELD_REGISTRATIONTIME, vehicleServiceModel.getRegistrationTime());
        rowData.set(VehicleServiceModel.FIELD_VEHICLESERVICETYPE, vehicleServiceModel.getVehicleServiceType());
        rowData.set(VehicleServiceModel.FIELD_VEHICLE, vehicleServiceModel.getVehicle());
        rowData.set(VehicleServiceModel.FIELD_LICENSEPLATENUMBER, vehicleServiceModel.getLicensePlateNumber());
        rowData.set(VehicleServiceModel.FIELD_STATUS, vehicleServiceModel.getStatus());
        rowData.set(VehicleServiceModel.FIELD_FILES, vehicleServiceModel.getFiles());
        rowData.set(VehicleServiceModel.FIELD_REMARK, vehicleServiceModel.getRemark());

        rowData.set(VehicleServiceModel.FIELD_REPAIRPROJECT, vehicleServiceModel.getRepairProject());
        rowData.set(VehicleServiceModel.FIELD_REPAIRLOCATION, vehicleServiceModel.getRepairLocation());
        rowData.set(VehicleServiceModel.FIELD_REPAIRDATE, vehicleServiceModel.getRepairDate());
        rowData.set(VehicleServiceModel.FIELD_REPAIRCOST, vehicleServiceModel.getRepairCost());

        rowData.set(VehicleServiceModel.FIELD_MAINTENANCEMILEAGE, vehicleServiceModel.getMaintenanceMileage());
        rowData.set(VehicleServiceModel.FIELD_MAINTENANCESTARTDATE, vehicleServiceModel.getMaintenanceStartDate());
        rowData.set(VehicleServiceModel.FIELD_MAINTENANCEENDDATE, vehicleServiceModel.getMaintenanceEndDate());
        rowData.set(VehicleServiceModel.FIELD_MAINTENANCECOST, vehicleServiceModel.getMaintenanceCost());

        rowData.set(VehicleServiceModel.FIELD_FUELFORM, vehicleServiceModel.getFuelForm());
        rowData.set(VehicleServiceModel.FIELD_FUELNUMBER, vehicleServiceModel.getFuelNumber());
        rowData.set(VehicleServiceModel.FIELD_FUELDATE, vehicleServiceModel.getFuelDate());
        rowData.set(VehicleServiceModel.FIELD_FUELCOST, vehicleServiceModel.getFuelCost());

        rowData.set(VehicleServiceModel.FIELD_COSTPROJECT, vehicleServiceModel.getCostProject());
        rowData.set(VehicleServiceModel.FIELD_COSTDATE, vehicleServiceModel.getCostDate());
        rowData.set(VehicleServiceModel.FIELD_COSTAMOUNT, vehicleServiceModel.getCostAmount());
        return rowData;
    }
}
