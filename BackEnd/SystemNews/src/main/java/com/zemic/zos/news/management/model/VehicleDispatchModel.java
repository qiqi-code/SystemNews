package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class VehicleDispatchModel extends Entity  {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_VM_VEHICLEDISPATCH";
    public static final String FIELD_APPLICATION = "APPLICATION"; //申请
    public static final String FIELD_USEVEHICLETYPE = "USEVEHICLETYPE"; //用车类型
    public static final String FIELD_LICENSEPLATENUMBER = "LICENSEPLATENUMBER"; //车牌号
    public static final String FIELD_VEHICLE = "VEHICLE"; //使用车辆
    public static final String FIELD_DRIVER = "DRIVER"; //司机信息
    public static final String FIELD_DEPARTURETIME = "DEPARTURETIME"; //使用车辆
    public static final String FIELD_RETURNTIME = "RETURNTIME"; //司机信息
    public static final String FIELD_CONTACTPHONE = "CONTACTPHONE"; //司机信息
    public static final String FIELD_DEPARTURESTATUS = "DEPARTURESTATUS"; //出车状态
    public static final String FIELD_STATUS = "STATUS"; //出车状态
    public static final String FIELD_MILLAGE = "MILLAGE"; //里程
    public static final String FIELD_FILES = "FILES"; //文件
    public static final String FIELD_MESSAGEMODELID = "MESSAGEMODELID"; //待办的ModelId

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
    private Integer millage;
    private String files;
    private String messageModelId;


    public static List<BO> getVehicleDispatchModelBO(List<VehicleDispatchModel> vehicleDispatchModels){
        List<BO> results = new ArrayList<>(vehicleDispatchModels.size());
        for (VehicleDispatchModel vehicleDispatchModel : vehicleDispatchModels) {
            BO rowData = new BO();
            if (vehicleDispatchModel.getId() == null) {
                rowData.set(VehicleApplicationModel.FIELD_ID, UUIDGener.getUUID());
            } else {
                rowData.set(VehicleApplicationModel.FIELD_ID, vehicleDispatchModel.getId());
            }
            rowData.set(VehicleDispatchModel.FIELD_APPLICATION, vehicleDispatchModel.getApplication());
            rowData.set(VehicleDispatchModel.FIELD_USEVEHICLETYPE, vehicleDispatchModel.getUseVehicleType());
            rowData.set(VehicleDispatchModel.FIELD_LICENSEPLATENUMBER, vehicleDispatchModel.getLicensePlateNumber());
            rowData.set(VehicleDispatchModel.FIELD_VEHICLE, vehicleDispatchModel.getVehicle());
            rowData.set(VehicleDispatchModel.FIELD_DRIVER, vehicleDispatchModel.getDriver());
            rowData.set(VehicleDispatchModel.FIELD_DEPARTURETIME, vehicleDispatchModel.getDepartureTime());
            rowData.set(VehicleDispatchModel.FIELD_RETURNTIME, vehicleDispatchModel.getReturnTime());
            rowData.set(VehicleDispatchModel.FIELD_CONTACTPHONE, vehicleDispatchModel.getContactPhone());
            rowData.set(VehicleDispatchModel.FIELD_DEPARTURESTATUS, vehicleDispatchModel.getDepartureStatus());
            rowData.set(VehicleDispatchModel.FIELD_STATUS, vehicleDispatchModel.getStatus());
            rowData.set(VehicleDispatchModel.FIELD_MILLAGE, vehicleDispatchModel.getMillage());
            rowData.set(VehicleDispatchModel.FIELD_FILES, vehicleDispatchModel.getFiles());
            rowData.set(VehicleDispatchModel.FIELD_MESSAGEMODELID, vehicleDispatchModel.getMessageModelId());
            results.add(rowData);
        }
        return results;
    }
}
