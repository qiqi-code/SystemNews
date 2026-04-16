package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.enums.AllStatus;
import com.zemic.zos.news.management.enums.ApprovalStatus;
import com.zemic.zos.news.management.enums.DepartureStatus;
import com.zemic.zos.news.management.enums.DispatchStatus;
import com.zemic.zos.news.management.service.CommonService;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
public class VehicleApplicationModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_VEHICLEAPPLICATION";
    public static final String FIELD_APPLYNO = "APPLYNO"; //申请单号
    public static final String FIELD_APPLYUSER = "APPLYUSER"; //申请人
    public static final String FIELD_VEHICLEUSAGETIME = "VEHICLEUSAGETIME"; //用车时间
    public static final String FIELD_DESTINATION = "DESTINATION"; //目的地
    public static final String FIELD_VEHICLE = "VEHICLE"; //使用车辆
    public static final String FIELD_REASON = "REASON"; //用车原因
    public static final String FIELD_APPROVALSTATUS = "APPROVALSTATUS"; //审批状态
    public static final String FIELD_APPLYTIME = "APPLYTIME"; //申请时间
    public static final String FIELD_DEPARTMENT = "DEPARTMENT"; //审批状态
    public static final String FIELD_APPROVALLEVEL = "APPROVALLEVEL"; //审批状态
    public static final String FIELD_FILES = "FILES"; //文件
    public static final String FIELD_DEPARTURETIME = "DEPARTURETIME"; //出车时间
    public static final String FIELD_RETURNTIME = "RETURNTIME"; //还车时间
    public static final String FIELD_CONTACTPHONE = "CONTACTPHONE";//联系电话
    public static final String FIELD_PASSENGERNUMBER = "PASSENGERNUMBER";//乘车人数
    public static final String FIELD_PASSENGERINFORMATION = "PASSENGERINFORMATION";//乘车人信息
    public static final String FIELD_RIDETYPE = "RIDETYPE";//乘车类型
    public static final String FIELD_DEPARTURELOCATION = "DEPARTURELOCATION"; //出发地
    public static final String FIELD_DISPATCHSTATUS = "DISPATCHSTATUS";//调度状态
    public static final String FIELD_VEHICLENUMBER = "VEHICLENUMBER";//用车数量
    public static final String FIELD_INTERNALPASSENGER = "INTERNALPASSENGER";//内部乘车人
    public static final String FIELD_EXPECTEDENDTIME = "EXPECTEDENDTIME";//内部乘车人
    public static final String FIELD_STATUS = "STATUS";//内部乘车人
    public static final String FIELD_DEPARTURESTATUS = "DEPARTURESTATUS";//出车状态
    public static final String FIELD_DISPATCHUSER = "DISPATCHUSER";//出车状态
    public static final String FIELD_DISPATCHTIME = "DISPATCHTIME";//出车状态
    public static final String FIELD_ISCOMPLETE = "ISCOMPLETE";//完成状态
    public static final String FIELD_MESSAGEMODELID = "MESSAGEMODELID"; //待办的ModelId

    public static final String FIELD_VEHICLETYPE = "VEHICLETYPE";//车型
    public static final String FIELD_FLIGHTNUMBER = "FLIGHTNUMBER"; //航班号
    public static final String FIELD_FLIGHTARRIVALTIME = "FLIGHTARRIVALTIME";//到达时间
    public static final String FIELD_EXISTFLIGHT = "EXISTFLIGHT"; //是否存在航班
    public static final String FIELD_FOLLOWCAR = "FOLLOWCAR";//是否跟车
    public static final String FIELD_FOLLOWPHONE = "FOLLOWPHONE"; //跟车人电话
    public static final String FIELD_FOLLOWCARUSER = "FOLLOWCARUSER"; //跟车人
    public static final String FIELD_USEVEHICLEREASON = "USEVEHICLEREASON";//用车事由
    public static final String FIELD_OFFCITYVEHICLE = "OFFCITYVEHICLE";//是否室外

    private String applyNo;
    private String applyUser;
    private Date vehicleUsageTime;
    private String destination;
    private String vehicle;
    private String reason;
    private Integer approvalStatus;
    private Date applyTime;
    /**
     * 申请部门
     */
    private String department;
    /**
     * 默认为1
     */
    private Integer approvalLevel;
    /**
     * 文件
     */
    private String files;
    /**
     * 出车时间
     */
    private Date departureTime;
    /**
     * 还车时间
     */
    private Date returnTime;
    private String contactPhone;
    /**
     * 乘车人数量
     */
    private Integer passengerNumber;
    /**
     * 外部乘车人
     */
    private String passengerInformation;
    /**
     * 乘车类型
     */
    private Integer rideType;
    /**
     * 出发地点
     */
    private String departureLocation;
    /**
     * 调度状态
     */
    private Integer dispatchStatus;
    /**
     * 出车状态：有一个出车中就是出车中，所有完成即可完成
     */
    private Integer departureStatus;
    /**
     * 用车数量
     */
    private Integer vehicleNumber;
    /**
     * 内部乘车人
     */
    private String internalPassenger;

    /**
     * 预计结束时间
     */
    private Date expectedEndTime;
    /**
     * 预计结束时间
     */
    private Boolean status;
    /**
     * 调度人
     */
    private String dispatchUser;
    /**
     * 调度时间
     */
    private Date dispatchTime;
    private Boolean isComplete;
    private String messageModelId;

    /**
     * 车型
     */
    private Integer vehicleType;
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
    private boolean followCar;
    private String followCarUser;
    /**
     * 跟车电话
     */
    private String followPhone;
    /**
     * 用车事由
     */
    private String useVehicleReason;
    /**
     * 是否市外用车
     */
    private boolean offCityVehicle;


    public static BO getVehicleApplicationModelBO(VehicleApplicationModel vehicleApplicationModel) {
        BO rowData = new BO();
        if (vehicleApplicationModel.getId() == null) {
            rowData.set(FIELD_ID, UUIDGener.getUUID());
        } else {
            rowData.set(FIELD_ID, vehicleApplicationModel.getId());
        }
        rowData.set(FIELD_ORGID, vehicleApplicationModel.getOrgId());
        rowData.set(FIELD_ISEND, vehicleApplicationModel.getIsEnd() == null ? 0 : vehicleApplicationModel.getIsEnd());
        rowData.set(FIELD_CREATEDATE, vehicleApplicationModel.getCreateDate());
        rowData.set(FIELD_CREATEUSER, vehicleApplicationModel.getCreateUser());
        rowData.set(FIELD_UPDATEDATE, vehicleApplicationModel.getUpdateDate());
        rowData.set(FIELD_UPDATEUSER, vehicleApplicationModel.getUpdateUser());
        rowData.set(VehicleApplicationModel.FIELD_APPLYNO, vehicleApplicationModel.getApplyNo());
        rowData.set(VehicleApplicationModel.FIELD_VEHICLE, vehicleApplicationModel.getVehicle());
        rowData.set(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME, vehicleApplicationModel.getVehicleUsageTime());
        rowData.set(VehicleApplicationModel.FIELD_DESTINATION, vehicleApplicationModel.getDestination());
        rowData.set(VehicleApplicationModel.FIELD_APPLYUSER, vehicleApplicationModel.getApplyUser());
        rowData.set(VehicleApplicationModel.FIELD_REASON, vehicleApplicationModel.getReason());
        rowData.set(VehicleApplicationModel.FIELD_APPLYTIME, vehicleApplicationModel.getApplyTime());
        rowData.set(VehicleApplicationModel.FIELD_APPROVALSTATUS, vehicleApplicationModel.getApprovalStatus());
        rowData.set(VehicleApplicationModel.FIELD_DEPARTMENT, vehicleApplicationModel.getDepartment());
        rowData.set(VehicleApplicationModel.FIELD_APPROVALLEVEL, vehicleApplicationModel.getApprovalLevel());
        rowData.set(VehicleApplicationModel.FIELD_FILES, vehicleApplicationModel.getFiles());
        rowData.set(VehicleApplicationModel.FIELD_DEPARTURETIME, vehicleApplicationModel.getDepartureTime());
        rowData.set(VehicleApplicationModel.FIELD_RETURNTIME, vehicleApplicationModel.getReturnTime());
        rowData.set(VehicleApplicationModel.FIELD_CONTACTPHONE, vehicleApplicationModel.getContactPhone());
        rowData.set(VehicleApplicationModel.FIELD_PASSENGERNUMBER, vehicleApplicationModel.getPassengerNumber());
        rowData.set(VehicleApplicationModel.FIELD_PASSENGERINFORMATION, vehicleApplicationModel.getPassengerInformation());
        rowData.set(VehicleApplicationModel.FIELD_RIDETYPE, vehicleApplicationModel.getRideType());
        rowData.set(VehicleApplicationModel.FIELD_DEPARTURELOCATION, vehicleApplicationModel.getDepartureLocation());
        rowData.set(VehicleApplicationModel.FIELD_DISPATCHSTATUS, vehicleApplicationModel.getDispatchStatus());
        rowData.set(VehicleApplicationModel.FIELD_VEHICLENUMBER, vehicleApplicationModel.getVehicleNumber());
        rowData.set(VehicleApplicationModel.FIELD_INTERNALPASSENGER, vehicleApplicationModel.getInternalPassenger());
        rowData.set(VehicleApplicationModel.FIELD_EXPECTEDENDTIME, vehicleApplicationModel.getExpectedEndTime());
        rowData.set(VehicleApplicationModel.FIELD_STATUS, vehicleApplicationModel.getStatus());
        rowData.set(VehicleApplicationModel.FIELD_DEPARTURESTATUS, vehicleApplicationModel.getDepartureStatus());
        rowData.set(VehicleApplicationModel.FIELD_DISPATCHUSER, vehicleApplicationModel.getDispatchUser());
        rowData.set(VehicleApplicationModel.FIELD_DISPATCHTIME, vehicleApplicationModel.getDispatchTime());
        rowData.set(VehicleApplicationModel.FIELD_ISCOMPLETE, vehicleApplicationModel.getIsComplete());
        if (vehicleApplicationModel.getMessageModelId() == null) {
            rowData.set(VehicleApplicationModel.FIELD_MESSAGEMODELID, UUIDGener.getUUID());
        } else {
            rowData.set(VehicleApplicationModel.FIELD_MESSAGEMODELID, vehicleApplicationModel.getMessageModelId());
        }

        rowData.set(VehicleApplicationModel.FIELD_VEHICLETYPE, vehicleApplicationModel.getVehicleType());
        rowData.set(VehicleApplicationModel.FIELD_FLIGHTNUMBER, vehicleApplicationModel.getFlightNumber());
        rowData.set(VehicleApplicationModel.FIELD_EXISTFLIGHT, vehicleApplicationModel.existFlight);
        rowData.set(VehicleApplicationModel.FIELD_FLIGHTARRIVALTIME, vehicleApplicationModel.getFlightArrivalTime());
        rowData.set(VehicleApplicationModel.FIELD_FOLLOWCAR, vehicleApplicationModel.isFollowCar());
        rowData.set(VehicleApplicationModel.FIELD_FOLLOWCARUSER, vehicleApplicationModel.getFollowCarUser());
        rowData.set(VehicleApplicationModel.FIELD_FOLLOWPHONE, vehicleApplicationModel.getFollowPhone());
        rowData.set(VehicleApplicationModel.FIELD_USEVEHICLEREASON, vehicleApplicationModel.getUseVehicleReason());
        rowData.set(VehicleApplicationModel.FIELD_OFFCITYVEHICLE, vehicleApplicationModel.isOffCityVehicle());
        return rowData;
    }


    public static String getPassenger(String internalPassenger, String passengerInformation) {
        CommonService commonService = new CommonService();
        String result = "";
        if (!StringUtils.isEmpty(internalPassenger)) {
            List<String> users = Arrays.stream(internalPassenger.split(",")).collect(Collectors.toList());
            result = users.stream().distinct().map(commonService::getUserName).collect(Collectors.joining("、"));
        }
        if (!StringUtils.isEmpty(passengerInformation)) {
            result = StringUtils.isEmpty(result) ? passengerInformation : (result + "、" + passengerInformation);
        }
        return result;
    }


    public static AllStatus getAllStatus(VehicleApplicationModel vehicleApplicationModel) {
        //不可打乱顺序
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.UnSubmit.getCode()) {
            return AllStatus.UnSubmit;
        }
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.UnApproval.getCode()) {
            return AllStatus.UnApproval;
        }
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.InApproval.getCode()) {
            return AllStatus.InApproval;
        }
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.ApprovalReject.getCode()) {
            return AllStatus.ApprovalReject;
        }
        if (vehicleApplicationModel.getDispatchStatus() == DispatchStatus.CancelDispatch.getCode()) {
            return AllStatus.CancelDispatch;
        }
        if (vehicleApplicationModel.getDepartureStatus() == DepartureStatus.CompleteDeparture.getCode()) {
            return AllStatus.CompleteDeparture;
        }
        if (vehicleApplicationModel.getDepartureStatus() == DepartureStatus.InDeparture.getCode()) {
            return AllStatus.InDeparture;
        }
        if (vehicleApplicationModel.getDispatchStatus() == DispatchStatus.UnDispatch.getCode()) {
            return AllStatus.UnDispatch;
        }
        if (vehicleApplicationModel.getDepartureStatus() == DepartureStatus.UnDeparture.getCode()) {
            return AllStatus.UnDeparture;
        }
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.ApprovalPass.getCode()) {
            return AllStatus.ApprovalPass;
        }
        throw new AWSDataAccessException("申请异常");
    }

}
