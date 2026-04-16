package com.zemic.zos.news.management.service;

public class ErrorMessage {
    public static final String VehicleApprovalNotHasPerson = "用车审批流程中不存在审批人，请联系管理员！";
    public static final String DropDownNotExist = "暂未配置该属性！";
    public static final String DataNotExist = "数据异常，请返回刷新重试！";
    public static final String DriverExistApplication = "该司机存在用车申请，无法删除！";
    public static final String DriverExistVehicle = "该司机被绑定车辆，无法删除！";
    public static final String VehicleExistApplication = "该车辆存在用车申请，无法删除！";
    public static final String DriverNameNotBeNULL = "司机姓名不能为空！";
    public static final String DriverIsExist = "该司机已存在！";
    public static final String DriverDepartmentNotBeNull = "所属部门不能为空！";
    public static final String DriverLicenseTypeNotBeNull = "驾照类型不能为空！";
    public static final String DriverGetTimeNotBeNull = "驾照取得时间不能为空！";
    public static final String DriverPhoneNotBeNull = "联系电话不能为空！";

    public static final String VehicleBrandTooLong = "车辆品牌不能多余30字！";
    public static final String VehicleBrandNotBeNull = "车辆品牌不能为空！";
    public static final String VehicleFuelTypeNotBeNull = "燃料形式不能为空！";
    public static final String PassengerCapacityMustNotNull = "载客人数必须大于0！";
    public static final String VehicleTypeMustNotBeNull = "车辆类型不能为空！";
    public static final String VehicleSourceNotBeNull = "车辆来源不能为空！";
    public static final String VehicleMileageNotBeNull = "车牌里程不能为空！";
    public static final String VehicleNumberNotBeNull = "车牌号不能为空！";
    public static final String VehicleIsExist = "该车牌号已存在！";
    public static final String VehicleIsEnabled = "该车辆已启用！";
    public static final String VehicleIsDisEnabled = "该车辆已停用！";
    public static final String VehicleNotBeNull = "使用车辆不能为空！";
    public static final String VehicleUsageTimeNotBeNULL = "用车时间不能为空！";
    public static final String ReasonNotBeNull = "用车原因不能为空！";
    public static final String ReasonTooLong = "补充信息不能多余500字！";
    public static final String ContactPhoneNotBeNull = "联系电话不能为空！";
    public static final String PassengerNumberNotBeNull = "乘车人数至少为一人！";
    public static final String ReturnTimeNotLaterThanDepartureTime = "出车时间不能晚于预计还车时间！";
    public static final String PassengerNotBeNull = "乘车人至少填写一个！";
    public static final String UseVehicleNumberNotBeNull = "用车数量至少为一辆！";
    public static final String VehicleUsageTimeNotBeNull = "用车时间不能为空！";
    public static final String ExpectedEndTimeNotBeNull = "预计还车时间不能为空！";
    public static final String RideTypeNotBeNull = "乘车类型不能为空！";

    public static final String FollowPhoneNotBeNull = "跟车电话不能为空";
    public static final String FollowCarUserNotBeNull = "跟车人不能为空";
    public static final String DepartureLocationNotBeNULL = "出发地不能为空！";
    public static final String DepartureLocationTooLong = "出发地不能多余100字！";
    public static final String DestinationNotBeNULL = "目的地不能为空！";
    public static final String DestinationTooLong = "目的地不能多余100字！";
    public static final String ApplyIdNotBeNull = "申请ID不能为空！";
    public static final String DataHasBeApproval = "当前数据已被审批，请返回刷新重试！";
    public static final String ApprovalResultNotBeNull = "审批结果不能为空！";
    public static final String ApprovalLevelNotBeNull = "审批级不能为空！";
    public static final String OffCityApprovalLevelNotBeNull = "未配置市外用车二级审批！";
    public static final String ApprovalRemarkTooLong = "审批意见不能超过500字！";
    public static final String ApplyHasBeApproval = "当前数据已被审批,不可删除！";

    public static final String CanNotEarlyThanOutVehicleTime = "不能早于用车时间，请到达用车时间后再出车！";
    public static final String HasOutVehicle = "已出车，请刷新页面！";
    public static final String HasReturnVehicle = "已还车，请刷新页面！";
    public static final String ReturnMillageNotBeNull = "还车里程不能为空！";

    //region dispatch
    public static final String VehicleTypeNotBeNull = "车辆类型不能为空！";
    public static final String UseVehicleNotBeNull = "车辆不能为空！";
    public static final String DriveNotBeNull = "司机不能为空！";
    public static final String ApplicationHasBeSubmit = "申请已提交，无法编辑！";
    public static final String ApplicationNotExist = "该申请不存在，请返回刷新重试！";
    public static final String DispatchCommandNotBeNull = "调度参数不能为空！";
    public static final String ApplicationHasDeparture = "该申请已出车，无法取消调度！";
    public static final String ApplicationHasDispatch = "该申请已完成调度，请返回刷新重试！";
    public static final String ApplicationHasNotDispatch = "该申请还未调度，无法终止调度！";
    public static final String ApplicationHasNotCompleteDispatch = "该申请还未完成调度，无法编辑调度！";
    //endregion

    //region 车务

    public static final String VehicleServiceVehicleNotBeNull = "车辆不能为空！";
    public static final String VehicleServiceTypeNotBeNull = "车务类型不能为空！";
    public static final String RepairProjectNotBeNull = "维修项目不能为空！";
    public static final String RepairProjectTooLong = "维修项目不能超过100字！";
    public static final String RepairDateNotBeNull = "维修日期不能为空！";
    public static final String RepairLocationNotBeNull = "维修地点不能为空！";
    public static final String RepairLocationTooLong = "维修地点不能超过100字！";
    public static final String RepairCostNotBeNull = "维修地点不能为空！";

    public static final String MaintenanceMileageNotBeNull = "保养里程不能为空！";
    public static final String MaintenanceStartDateNotBeNull = "保养开始日期不能为空！";
    public static final String MaintenanceEndDateNotBeNull = "保养结束日期不能为空！";
    public static final String MaintenanceCostNotBeNull = "保养费用不能为空！";

    public static final String FuelFormNotBeNull = "燃料形式不能为空！";
    public static final String FuelFormTooLong = "燃料形式不能超过100字！";
    public static final String FuelNumberNotBeNull = "燃料标号不能为空！";
    public static final String FuelNumberTooLong = "燃料标号不能超过100字！";
    public static final String FuelDateNotBeNull = "加油日期不能为空！";
    public static final String FuelCostNotBeNull = "加油费用不能为空！";
    public static final String CostAmountNotBeNull = "费用金额不能为空！";
    public static final String CostDateNotBeNull = "费用日期不能为空！";
    public static final String CostProjectNotBeNull = "费用项目不能为空！";
    public static final String CostProjectTooLong = "费用项目不能超过100字！";
    public static final String FileNotBeNull = "附件信息不能为空！";
    public static final String RemarkTooLong = "备注不能超过1000字！";

    //订阅号
    public static final String SubscriptionAccountNameNotBeNULL = "订阅号标题不能为空！";
    public static final String SubscriptionAccountDetailNotBeNULL = "订阅号描述不能为空！";
    public static final String SubscriptionAccountIsExist = "该订阅号已存在！";

    //订阅申请
    public static final String SubscriptionAccountIdNotBeNULL = "订阅号不能为空！";
    public static final String SubscriptionUseridNotBeNULL = "订阅人不能为空！";
    public static final String SubscriptionIsExist = "该订阅号已订阅！";
    public static final String UnSubscriptionApply = "该订阅号退订申请中！";


    //订阅分组
    public static final String SubscriptionGroupNameNotBeNULL = "分组名称不能为空！";
    public static final String SubscriptionGroupSubscribersNotBeNULL = "至少选择一位订阅人！";
    public static final String SubscriptionGroupAccountsNotBeNULL = "至少选择一个订阅号！";
    public static final String SubscriptionGroupIsExist = "该订阅分组已存在！";


    //endregion


    //region 体系快讯
    public static final String PublishDepNotBeNull = "发布部门不能为空！";
    public static final String PublisherNotBeNull = "发布人不能为空！";
    public static final String SubscriptionNotBeNull = "订阅号不能为空！";
    public static final String ForcePushNotBeNull = "强制推送不能为空！";
    public static final String NewsTitleNotBeNull = "快讯标题不能为空！";
    public static final String IntroductionNotBeNull = "快讯导语不能为空！";
    public static final String ContentNotBeNull = "正文不能为空！";



    //endregion
}
