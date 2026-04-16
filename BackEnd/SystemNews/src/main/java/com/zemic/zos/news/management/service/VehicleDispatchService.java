package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.bpms.util.UtilDate;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alipay.remoting.util.StringUtils;
import com.zemic.zos.news.management.command.*;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.dao.*;
import com.zemic.zos.news.management.enums.*;
import com.zemic.zos.news.management.model.*;
import com.zemic.zos.news.management.vo.PageVo;
import com.zemic.zos.news.management.vo.VehicleApplicationDispatchVo;
import com.zemic.zos.news.management.vo.VehicleOutPageVo;
import com.zemic.zos.news.management.vo.VehicleOutStatisticsVo;
import jodd.jtx.meta.Transaction;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.sql.Connection;
import java.util.*;
import java.util.stream.Collectors;

public class VehicleDispatchService {
    private final ApprovalAuthorityDao approvalAuthorityDao;
    private final VehicleApplicationDao vehicleApplicationDao;
    private final VehicleDao vehicleDao;
    private final DriverDao driverDao;
    private final VehicleDispatchDao vehicleDispatchDao;
    private final SystemPermissionDao systemPermissionDao;
    private final UserContext userContext;

    public VehicleDispatchService(UserContext userContext) {
        this.approvalAuthorityDao = new ApprovalAuthorityDao();
        this.vehicleApplicationDao = new VehicleApplicationDao();
        this.vehicleDao = new VehicleDao();
        this.userContext = userContext;
        this.vehicleDispatchDao = new VehicleDispatchDao();
        this.driverDao = new DriverDao();
        this.systemPermissionDao = new SystemPermissionDao();
    }

    public PageVo<VehicleOutPageVo> queryVehicleOutByPage(String currentPage, String pageSize) {
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        DriverModel driverModel = driverDao.queryByUid(userContext.getUID());
        List<VehicleOutPageVo> vehicleApplicationModels
                = vehicleDispatchDao.queryAllOutVehicle(startNum, endNum, driverModel == null ? null : driverModel.getId(), userContext.getUniqueId());
        int count = vehicleDispatchDao.queryAllOutVehicleCount(userContext.getCompanyModel().getId(), userContext.getUniqueId());

        CommonService commonService = new CommonService();
        List<VehicleOutPageVo> vos = vehicleApplicationModels.stream().map(x -> {
            x.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            x.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            x.setDepartureStatusStr(DepartureStatus.getDescriptionByCode(x.getDepartureStatus()));
            x.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            x.setShowDeparture((x.getUseVehicleType() == UseVehicleType.Internal.getCode() || x.getUseVehicleType() == UseVehicleType.External.getCode())
                    && x.getDriver().equals(driverModel == null ? null : driverModel.getId()));
            AllStatus allStatus = AllStatus.UnDeparture;
            if (x.getDepartureStatus() == DepartureStatus.InDeparture.getCode()) {
                allStatus = AllStatus.InDeparture;
            }
            x.setDisplayStatus(allStatus.getCode());
            x.setDisplayStatusStr(AllStatus.getDescriptionByCode(allStatus.getCode()));
            return x;
        }).collect(Collectors.toList());
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), count, vos);
    }

    @Transaction
    public void dispatch(List<DispatchCommand> dispatchCommands) {
        List<VehicleDispatchModel> vehicleDispatchModels = new ArrayList<>();
        for (DispatchCommand dispatchCommand : dispatchCommands) {
            validate(dispatchCommand);
            VehicleDispatchModel vehicleDispatchModel = new VehicleDispatchModel();
            BeanUtils.copyProperties(dispatchCommand, vehicleDispatchModel);
            vehicleDispatchModel.setStatus(true);
            vehicleDispatchModel.setDepartureStatus(DepartureStatus.UnDeparture.getCode());
            if (vehicleDispatchModel.getUseVehicleType() == UseVehicleType.Internal.getCode() || vehicleDispatchModel.getUseVehicleType() == UseVehicleType.External.getCode()) {
                vehicleDispatchModel.setVehicle(dispatchCommand.getLicensePlateNumber());
                VehicleModel vehicleModel = vehicleDao.queryById(dispatchCommand.getLicensePlateNumber());
                if (vehicleModel != null) {
                    vehicleDispatchModel.setLicensePlateNumber(vehicleModel.getLicensePlateNumber());
                }
            } else {
                vehicleDispatchModel.setVehicle(null);
            }
            vehicleDispatchModel.setMessageModelId(UUIDGener.getUUID());
            vehicleDispatchModels.add(vehicleDispatchModel);
        }
        VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(dispatchCommands.get(0).getApplication());
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationNotExist);
        }
        if(vehicleApplicationModel.getDispatchStatus() != DispatchStatus.UnDispatch.getCode()){
            throw new AWSDataAccessException(ErrorMessage.ApplicationHasDispatch);
        }
        //更换申请信息
        vehicleApplicationModel.setDispatchStatus(DispatchStatus.CompleteDispatch.getCode());
        vehicleApplicationModel.setDispatchUser(userContext.getUniqueId());
        vehicleApplicationModel.setDispatchTime(new Date());
        Connection conn = null;
        try {
            conn = DBSql.open();
            List<BO> bo = VehicleDispatchModel.getVehicleDispatchModelBO(vehicleDispatchModels);
            SDK.getBOAPI().createDataBO(VehicleDispatchModel.DATABASE_ENTITY, bo, userContext, conn);
            vehicleApplicationModel.setDepartureStatus(DepartureStatus.UnDeparture.getCode());
            BO newApply = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, newApply, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
        setTodoDoneDispatch(vehicleApplicationModel.getMessageModelId(), Collections.singletonList(userContext.getUserModel().getUserNo()), 2);
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        List<ApprovalAuthorityModel> userAuthority
                = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleDispatch);
        if (CollectionUtils.isNotEmpty(userAuthority)) {
            //删除当前级别的待办
            deleteTodoDoneDispatch(vehicleApplicationModel.getMessageModelId(),
                    userAuthority.stream().filter(x -> !x.getApprovalUser().contains(userContext.getUID())).map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()), 2);
        }

        if (CollectionUtils.isNotEmpty(vehicleDispatchModels)) {
            for (VehicleDispatchModel vehicleDispatchModel : vehicleDispatchModels) {
                DriverModel driverModel = driverDao.queryById(vehicleDispatchModel.getDriver());
                if (driverModel == null) {
                    continue;
                }
                UserModel userModel = SDK.getORGAPI().getUser(driverModel.getCode());
                if (userModel == null) {
                    continue;
                }
                //下发下级待办
                sendTodoTaskToDriver(vehicleDispatchModel, Collections.singletonList(driverModel.getCode()));
            }
        }
    }

    @Transaction
    public void updateDispatch(List<DispatchCommand> dispatchCommands) {
        if (CollectionUtils.isEmpty(dispatchCommands)) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationNotExist);
        }
        VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(dispatchCommands.get(0).getApplication());
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationNotExist);
        }
        if (vehicleApplicationModel.getDispatchStatus() != DispatchStatus.CompleteDispatch.getCode()) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationHasNotCompleteDispatch);
        }
        List<VehicleDispatchModel> vehicleDispatchModels = vehicleDispatchDao.queryVehicleDispatch(dispatchCommands.get(0).getApplication());
        List<VehicleDispatchModel> newDispatchModels = new ArrayList<>();
        for (DispatchCommand dispatchCommand : dispatchCommands) {
            validate(dispatchCommand);
            Optional<VehicleDispatchModel> vehicleDispatchModelOp = vehicleDispatchModels.stream().filter(x -> x.getId().equals(dispatchCommand.getId())).findFirst();
            if (!vehicleDispatchModelOp.isPresent()) {
                throw new AWSDataAccessException(ErrorMessage.DataNotExist);
            }
            VehicleDispatchModel vehicleDispatchModel = vehicleDispatchModelOp.get();
            //删除出车代办
            DriverModel driverModel = driverDao.queryById(vehicleDispatchModel.getDriver());
            if (driverModel != null) {
                deleteTodoDoneVehicleOut(vehicleDispatchModel.getMessageModelId(), Collections.singletonList(driverModel.getCode()),2);
            }
            BeanUtils.copyProperties(dispatchCommand, vehicleDispatchModel);
            vehicleDispatchModel.setDepartureStatus(DepartureStatus.UnDeparture.getCode());
            if (vehicleDispatchModel.getUseVehicleType() == UseVehicleType.Internal.getCode() || vehicleDispatchModel.getUseVehicleType() == UseVehicleType.External.getCode()) {
                vehicleDispatchModel.setVehicle(dispatchCommand.getLicensePlateNumber());
                VehicleModel vehicleModel = vehicleDao.queryById(dispatchCommand.getLicensePlateNumber());
                if (vehicleModel != null) {
                    vehicleDispatchModel.setLicensePlateNumber(vehicleModel.getLicensePlateNumber());
                }
            }
            vehicleDispatchModel.setMessageModelId(UUIDGener.getUUID());
            newDispatchModels.add(vehicleDispatchModel);
        }
        List<VehicleDispatchModel> unDispatchModels = vehicleDispatchModels.stream().filter(x -> dispatchCommands.stream().noneMatch(y -> x.getId().equals(y.getId()))).map(x -> {
            x.setStatus(false);
            return x;
        }).collect(Collectors.toList());
        //更换申请信息
        vehicleApplicationModel.setDispatchStatus(DispatchStatus.CompleteDispatch.getCode());
        vehicleApplicationModel.setDispatchUser(userContext.getUniqueId());
        vehicleApplicationModel.setDispatchTime(new Date());
        Connection conn = null;
        try {
            conn = DBSql.open();
            List<BO> bos = VehicleDispatchModel.getVehicleDispatchModelBO(newDispatchModels);
            bos.addAll(VehicleDispatchModel.getVehicleDispatchModelBO(unDispatchModels));
            for (BO bo : bos) {
                SDK.getBOAPI().update(VehicleDispatchModel.DATABASE_ENTITY, bo, conn);
            }
            vehicleApplicationModel.setDepartureStatus(DepartureStatus.UnDeparture.getCode());
            BO newApply = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, newApply, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }

        if (CollectionUtils.isNotEmpty(vehicleDispatchModels)) {
            for (VehicleDispatchModel vehicleDispatchModel : vehicleDispatchModels) {
                DriverModel driverModel = driverDao.queryById(vehicleDispatchModel.getDriver());
                if (driverModel == null) {
                    continue;
                }
                UserModel userModel = SDK.getORGAPI().getUser(driverModel.getCode());
                if (userModel == null) {
                    continue;
                }
                //下发下级待办
                sendTodoTaskToDriver(vehicleDispatchModel, Collections.singletonList(driverModel.getCode()));
            }
        }
    }


    /**
     * 取消调度
     *
     * @param application 申请Id
     */
    @Transaction
    public void cancelDispatch(String application) {
        VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(application);
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationNotExist);
        }
        List<VehicleDispatchModel> vehicleDispatchModels = vehicleDispatchDao.queryVehicleDispatch(application);
        if (vehicleDispatchModels.stream().anyMatch(x -> x.getDepartureStatus() == DepartureStatus.InDeparture.getCode()
                || x.getDepartureStatus() == DepartureStatus.CompleteDeparture.getCode())) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationHasDeparture);
        }
        //更换申请信息
        vehicleApplicationModel.setDispatchStatus(DispatchStatus.CancelDispatch.getCode());
        vehicleApplicationModel.setDispatchUser(userContext.getUniqueId());
        vehicleApplicationModel.setIsComplete(true);
        Connection conn = null;
        try {
            conn = DBSql.open();
            BO newApply = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, newApply, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
        //置为已办
        setTodoDoneDispatch(vehicleApplicationModel.getMessageModelId(), Collections.singletonList(userContext.getUserModel().getUserNo()), 2);
        //删除待办，待阅
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        List<ApprovalAuthorityModel> userAuthority
                = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleDispatch);
        if (CollectionUtils.isNotEmpty(userAuthority)) {
            //删除当前级别的待办
            deleteTodoDoneDispatch(vehicleApplicationModel.getMessageModelId(),
                    userAuthority.stream().filter(x -> !x.getApprovalUser().contains(userContext.getUID())).map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()), 2);
            deleteToReadTask(vehicleApplicationModel.getId(), userAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()), 1);
        }
        for (VehicleDispatchModel vehicleDispatchModel : vehicleDispatchModels) {
            DriverModel driverModel = driverDao.queryById(vehicleDispatchModel.getDriver());
            if (driverModel == null) {
                continue;
            }
            deleteTodoDoneVehicleOut(vehicleDispatchModel.getMessageModelId(), Collections.singletonList(driverModel.getCode()),2);
        }
    }
    //设为已办
    private void setTodoDone(String approvalMessageModelId, List<String> userIds, int optType) {
//        String link = SystemNewsConstant.routeUrl("use-vehicle-approval", vehicleApplicationModel.getId());
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        SetTodoDoneCommand command = new SetTodoDoneCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleDispatch);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
//        command.setType("2");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("完成调度todo:" + JSON.toJSONString(command));
        MessageService.setTodoDone(command);
    }

    //下发司机待出车
    private void sendTodoTaskToDriver(VehicleDispatchModel vehicleDispatchModel, List<String> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        Map<String, String> urlMap = new HashMap<>();
        urlMap.put("cmd", SystemNewsConstant.HomeUrl);
        urlMap.put("type", "home");
        urlMap.put("key", "VehicleOut");
        String link = SystemNewsConstant.routeUrl(urlMap);
        SendTodoCommand command = new SendTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleOut);
        command.setModelId(vehicleDispatchModel.getMessageModelId());
        command.setSubject("请及时处理" + userContext.getUserName() + "派发的用车单");
        command.setLink(link);
        command.setType("1");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        command.setLevel("3");
        command.setDocCreator(JSONArray.toJSONString(Collections.singleton(new TargetCommand(userContext.getUserModel().getUserNo()))));
        command.setCreateTime(UtilDate.datetimeFormat(new Date()));
        SDK.getLogAPI().consoleInfo("发送待出车todo:" + JSON.toJSONString(command));
        MessageService.sendTodo(command);
    }


    /**
     * 出车还车
     *
     * @param executeCommand executeCommand
     */
    @Transaction
    public void updateVehicleApplication(ApplicationExecuteCommand executeCommand) {
        Connection conn = null;
//        Logger logger = LogAPI.getLogger("actionsoft.vmlog");
        try {
            conn = DBSql.open();
            VehicleDispatchModel vehicleDispatchModel = vehicleDispatchDao.queryById(conn, executeCommand.getDispatchId());
            if (vehicleDispatchModel == null) {
                throw new AWSDataAccessException(ErrorMessage.DataNotExist);
            }
            List<VehicleApplicationDispatchVo> applyAllDispatchModels = vehicleDispatchDao.queryUnCompleteDispatch(vehicleDispatchModel.getApplication());
            VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(vehicleDispatchModel.getApplication());
            if (vehicleApplicationModel == null) {
                throw new AWSDataAccessException(ErrorMessage.DataNotExist);
            }
            if ("return".equals(executeCommand.getType())) {
                //还车操作
                if (vehicleDispatchModel.getReturnTime() != null) {
                    throw new AWSDataAccessException(ErrorMessage.HasReturnVehicle);
                }
                if (vehicleDispatchModel.getMillage() != null) {
                    throw new AWSDataAccessException(ErrorMessage.ReturnMillageNotBeNull);
                }

                List<FormFile> fileList = SDK.getBOAPI().getFiles(executeCommand.getDispatchId(), VehicleDispatchModel.FIELD_FILES);
                if (CollectionUtils.isEmpty(executeCommand.getFiles())) {
                    vehicleDispatchModel.setFiles(null);
                    SDK.getBOAPI().removeFiles(executeCommand.getDispatchId(), VehicleApplicationModel.DATABASE_ENTITY);
                } else {
                    List<FormFile> deleteFile = fileList.stream().filter(old -> executeCommand.getFiles().stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
                    for (FormFile formFile : deleteFile) {
                        SDK.getBOAPI().removeFile(formFile.getId());
                    }
                    vehicleDispatchModel.setFiles(executeCommand.getFiles().stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
                }
                vehicleDispatchModel.setReturnTime(new Date());
                vehicleDispatchModel.setMillage(executeCommand.getMillage());
                vehicleDispatchModel.setDepartureStatus(DepartureStatus.CompleteDeparture.getCode());
                List<VehicleDispatchModel> vehicleDispatchModels = vehicleDispatchDao.queryVehicleDispatch(vehicleApplicationModel.getId());
                if (vehicleDispatchModels.stream().filter(x -> !x.getId().equals(executeCommand.getDispatchId())).allMatch(x -> x.getDepartureStatus() == DepartureStatus.CompleteDeparture.getCode())) {
                    //所有调度单 完成出车  该申请完成出车
                    vehicleApplicationModel.setDepartureStatus(DepartureStatus.CompleteDeparture.getCode());
                }
            } else {
                //出车操作
                if (vehicleDispatchModel.getDepartureTime() != null) {
                    throw new AWSDataAccessException(ErrorMessage.HasOutVehicle);
                }
                if (vehicleDispatchModel.getDepartureStatus() == DepartureStatus.UnDeparture.getCode()) {
                    //至少一个调度单出车中  该申请出车中
                    vehicleApplicationModel.setDepartureStatus(DepartureStatus.InDeparture.getCode());
                }
                vehicleDispatchModel.setDepartureTime(new Date());
                vehicleDispatchModel.setDepartureStatus(DepartureStatus.InDeparture.getCode());
                //置为已办
                setTodoDoneToDriver(vehicleDispatchModel.getId(), Collections.singletonList(userContext.getUserModel().getUserNo()), 2);
            }
            if (vehicleDispatchModel.getDepartureStatus() == DepartureStatus.CompleteDeparture.getCode()
                    && applyAllDispatchModels.stream()
                    .filter(x -> !x.getId().equals(executeCommand.getDispatchId()))
                    .allMatch(x -> x.getDepartureStatus() == DepartureStatus.CompleteDeparture.getCode())) {
                vehicleApplicationModel.setIsComplete(true);
            }
            BO newApply = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            List<BO> newVehicleDispatchModel = VehicleDispatchModel.getVehicleDispatchModelBO(Collections.singletonList(vehicleDispatchModel));

            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, newApply, conn);
            SDK.getBOAPI().update(VehicleDispatchModel.DATABASE_ENTITY, newVehicleDispatchModel.get(0), conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    private void validate(DispatchCommand dispatchCommand) {
        if (dispatchCommand.getUseVehicleType() == null) {
            throw new AWSDataAccessException(ErrorMessage.VehicleTypeNotBeNull);
        }
        if (StringUtils.isEmpty(dispatchCommand.getLicensePlateNumber())) {
            throw new AWSDataAccessException(ErrorMessage.UseVehicleNotBeNull);
        }
        if (StringUtils.isEmpty(dispatchCommand.getDriver())) {
            throw new AWSDataAccessException(ErrorMessage.DriveNotBeNull);
        }
    }


    /**
     * setTodoDone 完成调度待办
     *
     * @param approvalMessageModelId approvalMessageModelId
     * @param userIds                userIds
     */
    private void setTodoDoneDispatch(String approvalMessageModelId, List<String> userIds, int optType) {
//        String link = SystemNewsConstant.routeUrl("use-vehicle-approval", vehicleApplicationModel.getId());
        SetTodoDoneCommand command = new SetTodoDoneCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleDispatch);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("完成调度待办todo:" + JSON.toJSONString(command));
        MessageService.setTodoDone(command);
    }
    //删除待阅
    private void deleteToReadTask(String approvalMessageModelId, List<String> userIds, int optType) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        DeleteTodoCommand command = new DeleteTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleDispatch);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("删除调度待阅:" + JSON.toJSONString(command));
        MessageService.deleteTodo(command);
    }
    /**
     * setTodoDone 删除调度待办
     *
     * @param approvalMessageModelId vehicleApplicationModel
     * @param userIds                userIds
     */
    private void deleteTodoDoneDispatch(String approvalMessageModelId, List<String> userIds, int optType) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        DeleteTodoCommand command = new DeleteTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleDispatch);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("删除调度待办todo:" + JSON.toJSONString(command));
        MessageService.deleteTodo(command);
    }

    private void deleteTodoDoneVehicleOut(String approvalMessageModelId, List<String> userIds, int optType) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        DeleteTodoCommand command = new DeleteTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleOut);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("删除出车待办todo:" + JSON.toJSONString(command));
        MessageService.deleteTodo(command);
    }

    private void setTodoDoneToDriver(String approvalMessageModelId, List<String> userIds, int optType) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        };
        SetTodoDoneCommand command = new SetTodoDoneCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleOut);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("完成出车todo:" + JSON.toJSONString(command));
        MessageService.setTodoDone(command);
    }


    public PageVo<VehicleOutStatisticsVo> queryVehicleOutStatisticsByPage(String currentPage, String pageSize,
                                                                          Integer vehicleSource, String startTime, String endTime) {
        Date startDate = StringUtils.isEmpty(startTime) ? null : UtilDate.parseTsFromDate(startTime);
        Date endDate = StringUtils.isEmpty(endTime) ? null : UtilDate.getNextDay(UtilDate.parseTsFromDate(endTime));
        PageVo<VehicleOutStatisticsVo> result = new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), 0, new ArrayList<>());
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        if (CollectionUtils.isEmpty(authorizedOrganizations)) {
            return result;
        }
        List<VehicleOutStatisticsVo> vehicleOutStatisticsVos
                = vehicleDispatchDao.queryVehicleOutStatisticsByPage(authorizedOrganizations, startNum, endNum, startDate, endDate, vehicleSource);
        int count = vehicleDispatchDao.queryVehicleOutStatisticsCount(authorizedOrganizations, startDate, endDate, vehicleSource);

        CommonService commonService = new CommonService();
        List<VehicleOutStatisticsVo> vos = vehicleOutStatisticsVos.stream().peek(x -> {
            x.setDriverName(x.getDriver());
            if (x.getUseVehicleType() == UseVehicleType.Internal.getCode() || x.getUseVehicleType() == UseVehicleType.External.getCode()) {
                DriverModel driverModel = new DriverDao().queryById(x.getDriver());
                if (driverModel != null) {
                    x.setDriverName(driverModel.getName());
                }
            }
            x.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            x.setApplyDepartmentName(commonService.getDepartmentName(x.getDepartment()));
            x.setVehicleSourceStr((x.getUseVehicleType() == UseVehicleType.Internal.getCode() || x.getUseVehicleType() == UseVehicleType.External.getCode() )
                    ? VehicleSource.getDescriptionByCode(x.getVehicleSource())
                    : "外派车辆");
            List<FormFile> files = SDK.getBOAPI().getFiles(x.getVehicle(), VehicleModel.FIELD_FILES);
            if (CollectionUtils.isNotEmpty(files)) {
                x.setVehicleFileName(files.get(0).getFileName());
            }
            x.setUseVehicleTypeStr(UseVehicleType.getDescriptionByCode(x.getUseVehicleType()));
        }).collect(Collectors.toList());
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), count, vos);
    }

    public Map<String, Integer> queryVehicleOutStatisticsCount(String startTime, String endTime) {
        Map<String, Integer> results = new HashMap<>();
        results.put("total", 0);
        results.put("inside", 0);
        results.put("external", 0);
        results.put("internet", 0);
        Date startDate = StringUtils.isEmpty(startTime) ? null : UtilDate.parseTsFromDate(startTime);
        Date endDate = StringUtils.isEmpty(endTime) ? null : UtilDate.getNextDay(UtilDate.parseTsFromDate(endTime));
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        if (CollectionUtils.isEmpty(authorizedOrganizations)) {
            return results;
        }
        int totalCount = vehicleDispatchDao.queryVehicleOutStatisticsCount(authorizedOrganizations, startDate, endDate, null);
        int insideCount = vehicleDispatchDao.queryVehicleOutStatisticsCount(authorizedOrganizations, startDate, endDate, VehicleSource.Inside.getCode());
        int externalCount = vehicleDispatchDao.queryVehicleOutStatisticsCount(authorizedOrganizations, startDate, endDate, VehicleSource.External.getCode());
        int internetCount = vehicleDispatchDao.queryVehicleOutStatisticsCount(authorizedOrganizations, startDate, endDate, 2);
        results.put("total", totalCount);
        results.put("inside", insideCount);
        results.put("external", externalCount);
        results.put("internet", internetCount);
        return results;
    }
}
