package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.org.model.CompanyModel;
import com.actionsoft.bpms.org.model.DepartmentModel;
import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.bpms.org.model.impl.UserModelImpl;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.bpms.util.UtilDate;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.command.*;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.dao.*;
import com.zemic.zos.news.management.enums.*;
import com.zemic.zos.news.management.model.*;
import com.zemic.zos.news.management.vo.*;
import jodd.jtx.meta.Transaction;
import org.springframework.beans.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class VehicleApplicationService {
    private final ApprovalAuthorityDao approvalAuthorityDao;
    private final VehicleApplicationDao vehicleApplicationDao;
    private final UserContext userContext;
    private final DriverDao driverDao;
    private final ApprovalRecordDao approvalRecordDao;
    private final SystemPermissionDao systemPermissionDao;
    private final VehicleDispatchDao vehicleDispatchDao;
    public static Constructor<?> constructor;
    public static Method method;

    static {
        try {
            Class<?> clazz = Class.forName(UserContext.class.getName());
            constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            method = clazz.getDeclaredMethod("setUserModel", UserModel.class);
            method.setAccessible(true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public VehicleApplicationService(UserContext userContext) {
        this.userContext = userContext;
        this.vehicleApplicationDao = new VehicleApplicationDao();
        this.driverDao = new DriverDao();
        this.approvalAuthorityDao = new ApprovalAuthorityDao();
        this.approvalRecordDao = new ApprovalRecordDao();
        this.systemPermissionDao = new SystemPermissionDao();
        this.vehicleDispatchDao = new VehicleDispatchDao();
    }

    public void create(VehicleApplicationCommand vehicleApplicationCommand) {
        VehicleApplicationModel vehicleApplicationModel = new VehicleApplicationModel();
        System.out.println("新增1" + JSON.toJSONString(vehicleApplicationCommand));
        BeanUtils.copyProperties(vehicleApplicationCommand, vehicleApplicationModel);
        System.out.println("新增2" + JSON.toJSONString(vehicleApplicationModel));
        Timestamp time = new Timestamp(new Date().getTime());
        vehicleApplicationModel.setApplyTime(time);
        vehicleApplicationModel.setApplyNo(getNextApplyNo());
        vehicleApplicationModel.setApprovalStatus(ApprovalStatus.UnApproval.getCode());
        vehicleApplicationModel.setDepartment(vehicleApplicationCommand.getApplyDepartment());
        if (vehicleApplicationCommand.getApplyDepartment() != null) {
            DepartmentModel department = SDK.getORGAPI().getDepartmentById(vehicleApplicationModel.getDepartment());
            if (department != null) {
                vehicleApplicationModel.setOrgId(department.getCompanyId());
            }
        }
        Integer nextLevel = getNextApprovalLevel(vehicleApplicationModel.getDepartment(), 0);
        vehicleApplicationModel.setApprovalLevel(nextLevel);
        vehicleApplicationModel.setApplyUser(userContext.getUniqueId());
        vehicleApplicationModel.setInternalPassenger(
                CollectionUtils.isEmpty(vehicleApplicationCommand.getInternalPassengers())
                        ? null : vehicleApplicationCommand.getInternalPassengers().stream().distinct().collect(Collectors.joining(",")));
        vehicleApplicationModel.setStatus(true);
        List<FormFile> fileList = SDK.getBOAPI().getFiles(vehicleApplicationCommand.getId(), VehicleApplicationModel.FIELD_FILES);
        if (CollectionUtils.isEmpty(vehicleApplicationCommand.getFiles())) {
            vehicleApplicationModel.setFiles(null);
            SDK.getBOAPI().removeFiles(vehicleApplicationCommand.getId(), VehicleApplicationModel.DATABASE_ENTITY);
        } else {
            List<FormFile> deleteFile = fileList.stream().filter(old -> vehicleApplicationCommand.getFiles().stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            vehicleApplicationModel.setFiles(vehicleApplicationCommand.getFiles().stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }
        vehicleApplicationModel.setIsComplete(false);
        vehicleApplicationModel.setMessageModelId(UUIDGener.getUUID());
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(vehicleApplicationModel, conn);
            vehicleApplicationModel.setCreateUser(userContext.getUID());
            vehicleApplicationModel.setCreateDate(time);
            vehicleApplicationModel.setIsEnd(0);
//            vehicleApplicationDao.insert(vehicleApplicationModel);
            BO bo = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            System.out.println("新增" + JSON.toJSONString(vehicleApplicationModel));
            SDK.getBOAPI().createDataBO(VehicleApplicationModel.DATABASE_ENTITY, bo, generateUserContextByDeparmtId(vehicleApplicationModel.getDepartment(), userContext), conn);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }

        //TODO:下发待审
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ApprovalAuthorityModel> userAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleApproval);
        userAuthority = userAuthority.stream().filter(x -> Objects.equals(x.getApprovalLevel(), vehicleApplicationModel.getApprovalLevel())
                && (Strings.isEmpty(x.getDepartment()) || x.getDepartment().contains(vehicleApplicationModel.getDepartment()))).collect(Collectors.toList());
        if (!vehicleApplicationModel.isOffCityVehicle()) {
            userAuthority = userAuthority.stream().filter(x -> x.getApprovalLevel() < 2).collect(Collectors.toList());
        }
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(userAuthority)) {
            sendTodoTask(vehicleApplicationModel, userAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
        }
        List<ApprovalAuthorityModel> dispatchUserAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleDispatch);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(dispatchUserAuthority)) {
            //发送待阅 调度
            sendDispatchReadTask(vehicleApplicationModel, dispatchUserAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
        }
    }

    public UserContext generateUserContextByDeparmtId(String department, UserContext userContext) {
        UserModelImpl userModel = (UserModelImpl) userContext.getUserModel();
        userModel.setDepartmentId(department);
        try {
            Object obj = constructor.newInstance();
            method.invoke(obj, userModel);
            return (UserContext) obj;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> getSendUsers() {
        List<String> userIds = new ArrayList<>();
        List<BO> configs = SDK.getBOAPI().query(SystemNewsConstant.DATABASE_ENTITY_BASICCONFIGURATION).list();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(configs)) {
            for (BO config : configs) {
                if (config.get("ITEMKEY").equals("user")) {
                    userIds.add(config.get("ITEMVALUE").toString());
                }
            }
        } else {
            userIds.add("feee0f72f2c448818bba7c7a1845f3c5");
            userIds.add("c9c58537f25e4ebe8c37fa1112cac28d");
        }
        return userIds;
    }

    private void validate(VehicleApplicationModel vehicleApplicationModel, Connection conn) {
        if (Strings.isEmpty(vehicleApplicationModel.getDepartureLocation())) {
            throw new AWSDataAccessException(ErrorMessage.DepartureLocationNotBeNULL);
        }
        if (vehicleApplicationModel.getDepartureLocation().length() > 100) {
            throw new AWSDataAccessException(ErrorMessage.DepartureLocationTooLong);
        }
        if (Strings.isEmpty(vehicleApplicationModel.getDestination())) {
            throw new AWSDataAccessException(ErrorMessage.DestinationNotBeNULL);
        }
        if (vehicleApplicationModel.getDestination().length() > 100) {
            throw new AWSDataAccessException(ErrorMessage.DestinationTooLong);
        }
        if (vehicleApplicationModel.getVehicleUsageTime() == null) {
            throw new AWSDataAccessException(ErrorMessage.VehicleUsageTimeNotBeNULL);
        }
        if (vehicleApplicationModel.getExpectedEndTime() == null) {
            throw new AWSDataAccessException(ErrorMessage.ExpectedEndTimeNotBeNull);
        }
//        if (vehicleApplicationModel.getVehicleNumber() == null || vehicleApplicationModel.getVehicleNumber() < 1) {
//            throw new AWSDataAccessException(ErrorMessage.UseVehicleNumberNotBeNull);
//        }
        if (vehicleApplicationModel.getPassengerNumber() == null || vehicleApplicationModel.getPassengerNumber() < 1) {
            throw new AWSDataAccessException(ErrorMessage.PassengerNumberNotBeNull);
        }
        if (StringUtils.isEmpty(vehicleApplicationModel.getContactPhone())) {
            throw new AWSDataAccessException(ErrorMessage.ContactPhoneNotBeNull);
        }
        if (vehicleApplicationModel.isExistFlight()) {
            if (vehicleApplicationModel.getFlightNumber() == null) {
                throw new AWSDataAccessException(ErrorMessage.FollowPhoneNotBeNull);
            }
            if (vehicleApplicationModel.getFlightArrivalTime() == null) {
                throw new AWSDataAccessException(ErrorMessage.FollowCarUserNotBeNull);
            }
        }
        if (vehicleApplicationModel.getRideType() == null) {
            throw new AWSDataAccessException(ErrorMessage.RideTypeNotBeNull);
        }
        if (vehicleApplicationModel.isFollowCar()) {
            if (vehicleApplicationModel.getFollowPhone() == null) {
                throw new AWSDataAccessException(ErrorMessage.FollowPhoneNotBeNull);
            }
            if (vehicleApplicationModel.getFollowCarUser() == null) {
                throw new AWSDataAccessException(ErrorMessage.FollowCarUserNotBeNull);
            }
        }
        if (vehicleApplicationModel.getExpectedEndTime().compareTo(vehicleApplicationModel.getVehicleUsageTime()) < 0) {
            throw new AWSDataAccessException(ErrorMessage.ReturnTimeNotLaterThanDepartureTime);
        }
        if (Strings.isEmpty(vehicleApplicationModel.getInternalPassenger()) && Strings.isEmpty(vehicleApplicationModel.getPassengerInformation())) {
            throw new AWSDataAccessException(ErrorMessage.PassengerNotBeNull);
        }

        if (Strings.isEmpty(vehicleApplicationModel.getUseVehicleReason())) {
            throw new AWSDataAccessException(ErrorMessage.ReasonNotBeNull);
        }
        if (vehicleApplicationModel.getReason() != null && vehicleApplicationModel.getReason().length() > 500) {
            throw new AWSDataAccessException(ErrorMessage.ReasonTooLong);
        }

    }

    /**
     * 取消申请
     *
     * @param id id
     */
    public void cancelApplication(String id) {
        VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(id);
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        int approvalLevel = vehicleApplicationModel.getApprovalLevel();
        if (vehicleApplicationModel.getApprovalStatus() != ApprovalStatus.UnApproval.getCode()) {
            throw new AWSDataAccessException(ErrorMessage.DataHasBeApproval);
        }
        vehicleApplicationModel.setApprovalLevel(null);
        vehicleApplicationModel.setApprovalStatus(ApprovalStatus.UnSubmit.getCode());
        vehicleApplicationModel.setUpdateDate(new Date());
        vehicleApplicationModel.setUpdateUser(userContext.getUID());
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(vehicleApplicationModel, conn);
            BO bo = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, bo, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }

        //删除待审
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ApprovalAuthorityModel> userAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleApproval);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(userAuthority)) {
            deleteTodoTask(vehicleApplicationModel.getMessageModelId(), userAuthority.stream().filter(x -> Objects.equals(x.getApprovalLevel(), approvalLevel)).map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()), 1);
        }
        List<ApprovalAuthorityModel> dispatchUserAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleDispatch);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(dispatchUserAuthority)) {
            //删除 调度的待阅
            deleteTodoTask(vehicleApplicationModel.getId(), dispatchUserAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()), 1);
        }
    }

    public void updateVehicleApplication(VehicleApplicationCommand command) {
        VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(command.getId());
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        if (vehicleApplicationModel.getApprovalStatus() != ApprovalStatus.UnSubmit.getCode()) {
            throw new AWSDataAccessException(ErrorMessage.ApplicationHasBeSubmit);
        }
        BeanUtils.copyProperties(command, vehicleApplicationModel);
        List<FormFile> fileList = SDK.getBOAPI().getFiles(command.getId(), VehicleApplicationModel.FIELD_FILES);
        if (CollectionUtils.isEmpty(command.getFiles())) {
            vehicleApplicationModel.setFiles(null);
            SDK.getBOAPI().removeFiles(command.getId(), VehicleApplicationModel.DATABASE_ENTITY);
        } else {
            List<FormFile> deleteFile = fileList.stream().filter(old -> command.getFiles().stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            vehicleApplicationModel.setFiles(command.getFiles().stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }
        vehicleApplicationModel.setInternalPassenger(
                CollectionUtils.isEmpty(command.getInternalPassengers())
                        ? null : command.getInternalPassengers().stream().distinct().collect(Collectors.joining(",")));
        Integer nextLevel = getNextApprovalLevel(vehicleApplicationModel.getDepartment(), 0);
        vehicleApplicationModel.setApprovalLevel(nextLevel);
        vehicleApplicationModel.setApprovalStatus(ApprovalStatus.UnApproval.getCode());
        vehicleApplicationModel.setUpdateDate(new Date());
        vehicleApplicationModel.setUpdateUser(userContext.getUID());
        vehicleApplicationModel.setMessageModelId(UUIDGener.getUUID());
        vehicleApplicationModel.setDepartment(command.getApplyDepartment());
        if (command.getApplyDepartment() != null) {
            DepartmentModel department = SDK.getORGAPI().getDepartmentById(vehicleApplicationModel.getDepartment());
            if (department != null) {
                vehicleApplicationModel.setOrgId(department.getCompanyId());
            }
        }
        Connection conn = null;
        try {
            conn = DBSql.open();
            Timestamp time = new Timestamp(new Date().getTime());
            validate(vehicleApplicationModel, conn);
            vehicleApplicationModel.setUpdateUser(userContext.getUID());
            vehicleApplicationModel.setUpdateDate(time);
//            vehicleApplicationDao.update(vehicleApplicationModel);
            BO bo = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, bo, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }

        //下发待审
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ApprovalAuthorityModel> userAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleApproval);
        userAuthority = userAuthority.stream().filter(x -> Objects.equals(x.getApprovalLevel(), vehicleApplicationModel.getApprovalLevel())
                && (Strings.isEmpty(x.getDepartment()) || x.getDepartment().contains(vehicleApplicationModel.getDepartment()))).collect(Collectors.toList());
        if (!vehicleApplicationModel.isOffCityVehicle()) {
            userAuthority = userAuthority.stream().filter(x -> x.getApprovalLevel() < 2).collect(Collectors.toList());
        }
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(userAuthority)) {
            sendTodoTask(vehicleApplicationModel, userAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
        }
        List<ApprovalAuthorityModel> dispatchUserAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleDispatch);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(dispatchUserAuthority)) {
            //发送调度的待阅
            sendDispatchReadTask(vehicleApplicationModel, dispatchUserAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
        }
    }

    public VehicleApplicationApprovalVo queryApprovalInfoById(String id) {
        VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(id);
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        VehicleApplicationApprovalVo approvalVo = new VehicleApplicationApprovalVo();
        BeanUtils.copyProperties(vehicleApplicationModel, approvalVo);
        approvalVo.setFollowCar(vehicleApplicationModel.isFollowCar() ? 1 : 0);
        approvalVo.setOffCityVehicle(vehicleApplicationModel.isOffCityVehicle() ? 1 : 0);
        CommonService commonService = new CommonService();
        approvalVo.setFollowCarUserName(commonService.getUserName(vehicleApplicationModel.getFollowCarUser()));
        approvalVo.setDepartmentName(commonService.getDepartmentName(approvalVo.getDepartment()));
        approvalVo.setApplyUserName(commonService.getUserName(approvalVo.getApplyUser()));
        approvalVo.setDispatchUserName(commonService.getUserName(approvalVo.getDispatchUser()));
        approvalVo.setRideTypeStr(RideType.getDescriptionByCode(vehicleApplicationModel.getRideType()));
        approvalVo.setApprovalStatusStr(ApprovalStatus.getDescriptionByCode(vehicleApplicationModel.getApprovalStatus()));
        approvalVo.setFiles(commonService.getFileVo(vehicleApplicationModel.getFiles(), vehicleApplicationModel.getId(), VehicleApplicationModel.FIELD_FILES));
        if (!StringUtils.isEmpty(approvalVo.getInternalPassenger())) {
            approvalVo.setInternalPassengerStr(
                    Arrays.stream(approvalVo.getInternalPassenger().split(",")).distinct()
                            .map(commonService::getUserName).collect(Collectors.joining("、")));
        }
        approvalVo.setInternalPassengerNumber(Strings.isEmpty(vehicleApplicationModel.getInternalPassenger()) ? 0 : (int) Arrays.stream(vehicleApplicationModel.getInternalPassenger().split(",")).distinct().count());
        approvalVo.setDispatchStatusStr(DispatchStatus.getDescriptionByCode(vehicleApplicationModel.getDispatchStatus()));
        List<ApprovalRecordModel> approvalRecords = approvalRecordDao.queryByApplicationId(vehicleApplicationModel.getId());
        if (!CollectionUtils.isEmpty(approvalRecords)) {
            List<ApprovalRecordVo> approvalRecordVos = approvalRecords.stream().map(x -> {
                ApprovalRecordVo approvalRecordVo = new ApprovalRecordVo();
                BeanUtils.copyProperties(x, approvalRecordVo);
                approvalRecordVo.setApprovalUserName(commonService.getUserName(x.getApprovalUser()));
                return approvalRecordVo;
            }).collect(Collectors.toList());
            approvalVo.setApprovalRecordVoList(approvalRecordVos);
        }
        approvalVo.setDispatchUser(commonService.getUserName(approvalVo.getDispatchUser()));
        List<VehicleDispatchModel> vehicleDispatchModels = vehicleDispatchDao.queryVehicleDispatch(vehicleApplicationModel.getId());
        approvalVo.setDispatchRecordVoList(vehicleDispatchModels.stream().map(x -> {
            DispatchRecordVo dispatchRecordVo = new DispatchRecordVo();
            BeanUtils.copyProperties(x, dispatchRecordVo);
            if (x.getUseVehicleType() == UseVehicleType.Internal.getCode() || x.getUseVehicleType() == UseVehicleType.External.getCode()) {
                DriverModel driverModel = new DriverDao().queryById(x.getDriver());
                if (driverModel != null) {
                    dispatchRecordVo.setDriverName(driverModel.getName());
                } else {
                    dispatchRecordVo.setDriverName(x.getDriver());
                }
                List<FormFile> files = SDK.getBOAPI().getFiles(dispatchRecordVo.getVehicle(), VehicleModel.FIELD_FILES);
                if (!CollectionUtils.isEmpty(files)) {
                    dispatchRecordVo.setVehicleFileName(files.get(0).getFileName());
                }
            } else if (x.getUseVehicleType() == UseVehicleType.Other.getCode()) {
                dispatchRecordVo.setDriverName(x.getDriver());
            }
            dispatchRecordVo.setUseVehicleTypeStr(UseVehicleType.getDescriptionByCode(x.getUseVehicleType()));
            dispatchRecordVo.setDepartureStatusStr(DepartureStatus.getDescriptionByCode(x.getDepartureStatus()));
            return dispatchRecordVo;
        }).collect(Collectors.toList()));
        approvalVo.setVehicleTypeStr(VehicleType.getDescriptionByCode(approvalVo.getVehicleType()));
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.UnApproval.getCode() || vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.InApproval.getCode()) {
            List<NextApprovalUserVo> unApproval = new ArrayList<>();
            DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(vehicleApplicationModel.getDepartment());
            CompanyModel company = SDK.getORGAPI().getCompanyById(departmentModel.getCompanyId());
            List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(company.getId(), userContext);
            List<ApprovalAuthorityModel> users = approvalAuthorityDao.queryAll(authorizedOrganizations);
            //过滤部门权限
            users = users.stream().filter(x -> Strings.isEmpty(x.getDepartment()) || x.getDepartment().contains(vehicleApplicationModel.getDepartment())).collect(Collectors.toList());
            if (!vehicleApplicationModel.isOffCityVehicle()) {
                users = users.stream().filter(x -> x.getApprovalLevel() < 2).collect(Collectors.toList());
            }
            for (Map.Entry<Integer, List<ApprovalAuthorityModel>> integerListEntry : users.stream().collect(Collectors.groupingBy(ApprovalAuthorityModel::getApprovalLevel)).entrySet()) {
                if (integerListEntry.getKey() < vehicleApplicationModel.getApprovalLevel()) {
                    continue;
                }
                List<String> userNames = integerListEntry.getValue().stream().map(x -> commonService.getUserNameByUid(x.getApprovalUser())).collect(Collectors.toList());
                unApproval.add(new NextApprovalUserVo(integerListEntry.getKey(), userNames));
            }
            approvalVo.setUnApprovalUsers(unApproval);
        }
        return approvalVo;
    }

    /**
     * 分页查询申请数据
     *
     * @param currentPage currentPage
     * @param pageSize    pageSize
     * @param isApproval  是否是我的申请
     * @param startTime   startTime
     * @param endTime     endTime
     * @return PageVo
     */
    public PageVo<VehicleApplicationPageVo> queryVehicleApplicationByPage(String currentPage, String pageSize, boolean isApproval, String startTime, String endTime) {
        CommonService commonService = new CommonService();
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        Date startDate = StringUtils.isEmpty(startTime) ? null : UtilDate.parseTsFromDate(startTime);
        Date endDate = StringUtils.isEmpty(endTime) ? null : UtilDate.getNextDay(UtilDate.parseTsFromDate(endTime));
        List<VehicleApplicationModel> vehicleApplicationModels
                = vehicleApplicationDao.queryByPage(startNum, endNum, isApproval, userContext.getUniqueId(), userContext.getCompanyModel().getId(), startDate, endDate);
        int count = vehicleApplicationDao.queryCount(isApproval, userContext.getUniqueId(), userContext.getCompanyModel().getId(), startDate, endDate);
        List<VehicleApplicationPageVo> results = vehicleApplicationModels.stream().map(x -> {
            VehicleApplicationPageVo applicationPageVo = new VehicleApplicationPageVo();
            BeanUtils.copyProperties(x, applicationPageVo);
            AllStatus allStatus = VehicleApplicationModel.getAllStatus(x);
            applicationPageVo.setDisplayStatus(allStatus.getCode());
            applicationPageVo.setDisplayStatusStr(AllStatus.getDescriptionByCode(allStatus.getCode()));
            applicationPageVo.setApplyDepartment(commonService.getDepartmentName(x.getDepartment()));
            applicationPageVo.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            applicationPageVo.setApprovalStatusStr(ApprovalStatus.getDescriptionByCode(x.getApprovalStatus()));
            applicationPageVo.setDispatchStatusStr(DispatchStatus.getDescriptionByCode(x.getDispatchStatus()));
            applicationPageVo.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            //重写用车事由
            applicationPageVo.setReason(x.getUseVehicleReason());
            return applicationPageVo;
        }).collect(Collectors.toList());
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), count, results);
    }


    /**
     * 分页查询待审批数据
     *
     * @param currentPage currentPage
     * @param pageSize    pageSize
     * @return VehicleApplicationPageVo
     */
    public PageVo<VehicleApplicationPageVo> queryUnApprovalApplicationByPage(String currentPage, String pageSize) {
        PageVo<VehicleApplicationPageVo> result = new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), 0, new ArrayList<>());
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ApprovalAuthorityModel> userAuthority
                = approvalAuthorityDao.queryByUser(authorizedOrganizations, userContext.getUID(), SystemNewsConstant.VehicleApproval);
        if (CollectionUtils.isEmpty(userAuthority)) {
            return result;
        }
        List<VehicleApplicationModel> vehicleApplicationModels
                = vehicleApplicationDao.queryAllNotApproval(authorizedOrganizations,
                userAuthority,
                startNum, endNum);
        CommonService commonService = new CommonService();
        List<VehicleApplicationPageVo> results = vehicleApplicationModels.stream().map(x -> {
            VehicleApplicationPageVo applicationPageVo = new VehicleApplicationPageVo();
            BeanUtils.copyProperties(x, applicationPageVo);
            AllStatus allStatus = VehicleApplicationModel.getAllStatus(x);
            applicationPageVo.setDisplayStatus(allStatus.getCode());
            applicationPageVo.setDisplayStatusStr(AllStatus.getDescriptionByCode(allStatus.getCode()));
            applicationPageVo.setApplyDepartment(commonService.getDepartmentName(x.getDepartment()));
            applicationPageVo.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            applicationPageVo.setDispatchStatusStr(DispatchStatus.getDescriptionByCode(x.getDispatchStatus()));
            applicationPageVo.setApprovalStatusStr(ApprovalStatus.getDescriptionByCode(x.getApprovalStatus()));
            applicationPageVo.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            applicationPageVo.setReason(x.getUseVehicleReason());
            return applicationPageVo;
        }).collect(Collectors.toList());
        result.setTotal(vehicleApplicationDao.queryUnApprovalCount(authorizedOrganizations, userAuthority));
        result.setList(results);
        return new PageVo<>(result.getCurrentPage(), result.getPageSize(), result.getTotal(), results);
    }


    /**
     * 分页查询已审批数据
     *
     * @param currentPage
     * @param pageSize
     * @return
     */
    public PageVo<VehicleApplicationPageVo> queryApprovalApplicationByPage(String currentPage, String pageSize, String startTime, String endTime) {
        PageVo<VehicleApplicationPageVo> result = new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), 0, new ArrayList<>());
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        Date startDate = StringUtils.isEmpty(startTime) ? null : UtilDate.parseTsFromDate(startTime);
        Date endDate = StringUtils.isEmpty(endTime) ? null : UtilDate.getNextDay(UtilDate.parseTsFromDate(endTime));
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<VehicleApplicationModel> vehicleApplicationModels
                = vehicleApplicationDao.queryApproval(authorizedOrganizations, userContext.getUniqueId(), startNum, endNum, startDate, endDate);
        CommonService commonService = new CommonService();
        List<VehicleApplicationPageVo> results = vehicleApplicationModels.stream().map(x -> {
            VehicleApplicationPageVo applicationPageVo = new VehicleApplicationPageVo();
            BeanUtils.copyProperties(x, applicationPageVo);
            AllStatus allStatus = VehicleApplicationModel.getAllStatus(x);
            applicationPageVo.setDisplayStatus(allStatus.getCode());
            applicationPageVo.setDisplayStatusStr(AllStatus.getDescriptionByCode(allStatus.getCode()));
            applicationPageVo.setApplyDepartment(commonService.getDepartmentName(x.getDepartment()));
            applicationPageVo.setDispatchStatusStr(DispatchStatus.getDescriptionByCode(x.getDispatchStatus()));
            applicationPageVo.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            applicationPageVo.setApprovalStatusStr(ApprovalStatus.getDescriptionByCode(x.getApprovalStatus()));
            applicationPageVo.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            applicationPageVo.setReason(x.getUseVehicleReason());
            return applicationPageVo;
        }).collect(Collectors.toList());
        result.setTotal(vehicleApplicationDao.queryApprovalCount(authorizedOrganizations, userContext.getUniqueId(), startDate, endDate));
        result.setList(results);
        return new PageVo<>(result.getCurrentPage(), result.getPageSize(), result.getTotal(), results);
    }

    @Transaction
    public void approval(ApprovalCommand approvalCommand) {
        if (StringUtils.isEmpty(approvalCommand.getId())) {
            throw new AWSDataAccessException(ErrorMessage.ApplyIdNotBeNull);
        }
        if (approvalCommand.getApprovalResult() == null) {
            throw new AWSDataAccessException(ErrorMessage.ApprovalResultNotBeNull);
        }
        if (approvalCommand.getApprovalLevel() == null) {
            throw new AWSDataAccessException(ErrorMessage.ApprovalLevelNotBeNull);
        }
        if (approvalCommand.getApprovalRemark() != null && approvalCommand.getApprovalRemark().length() > 500) {
            throw new AWSDataAccessException(ErrorMessage.ApprovalRemarkTooLong);
        }
        Connection conn = null;
        VehicleApplicationModel vehicleApplicationModel;
        String approvalMessageModelId = null;
        try {
            conn = DBSql.open();
            vehicleApplicationModel = vehicleApplicationDao.queryById(approvalCommand.getId());
            if (vehicleApplicationModel == null) {
                throw new AWSDataAccessException(ErrorMessage.DataNotExist);
            }
            approvalMessageModelId = vehicleApplicationModel.getMessageModelId();
            vehicleApplicationModel.setMessageModelId(UUIDGener.getUUID());
            if (!Objects.equals(vehicleApplicationModel.getApprovalLevel(), approvalCommand.getApprovalLevel())) {
                throw new AWSDataAccessException(ErrorMessage.DataHasBeApproval);
            }

            Integer nextLevel = getNextApprovalLevel(vehicleApplicationModel.getDepartment(), vehicleApplicationModel.getApprovalLevel());
            ApprovalStatus approvalStatus = ApprovalStatus.InApproval;
            if (approvalCommand.getApprovalResult() == 0) {
                approvalStatus = ApprovalStatus.ApprovalReject;
                vehicleApplicationModel.setIsComplete(true);
            } else if (approvalCommand.getApprovalResult() == 1 && !vehicleApplicationModel.isOffCityVehicle()) {
                // 室内用车 审批通过
                approvalStatus = ApprovalStatus.ApprovalPass;
            } else if (approvalCommand.getApprovalResult() == 1) {
                //审批中
                if (nextLevel == null && vehicleApplicationModel.getApprovalLevel() == 1) {
                    //当前是一级  并且没有下一级
                    throw new AWSDataAccessException(ErrorMessage.OffCityApprovalLevelNotBeNull);
                }
                if (nextLevel == null) {
                    approvalStatus = ApprovalStatus.ApprovalPass;
                }
                vehicleApplicationModel.setApprovalLevel(nextLevel);
            }
            Timestamp time = new Timestamp(new Date().getTime());
            //更新
            if (approvalStatus == ApprovalStatus.ApprovalPass) {
                vehicleApplicationModel.setDispatchStatus(DispatchStatus.UnDispatch.getCode());
            }
            vehicleApplicationModel.setApprovalStatus(approvalStatus.getCode());
            BO newApply = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
            newApply.setUpdateDate(time);
            newApply.setUpdateUser(userContext.getUID());
            ApprovalRecordModel approvalRecordModel = new ApprovalRecordModel();
            approvalRecordModel.setApprovalLevel(approvalCommand.getApprovalLevel());
            approvalRecordModel.setApplicationId(vehicleApplicationModel.getId());
            approvalRecordModel.setApprovalRemark(approvalCommand.getApprovalRemark());
            approvalRecordModel.setApprovalResult(approvalCommand.getApprovalResult());
            approvalRecordModel.setApprovalUser(userContext.getUniqueId());
            approvalRecordModel.setApprovalTime(new Date());
            BO approvalModel = getApprovalRecordBO(approvalRecordModel);
            SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, newApply, conn);
            SDK.getBOAPI().createDataBO(ApprovalRecordModel.DATABASE_ENTITY, approvalModel, generateUserContextByDeparmtId(vehicleApplicationModel.getDepartment(), userContext), conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }

        //TODO：处理 下发待办操作
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ApprovalAuthorityModel> userAuthority
                = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleApproval);
        List<ApprovalAuthorityModel> addSignatures
                = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleApprovalAddSignature);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(addSignatures) && vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.ApprovalPass.getCode()) {
            //TODO：加签 下发待阅
            sendToReadTask(vehicleApplicationModel, addSignatures.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
        }
        //设为已办
        setTodoDone(approvalMessageModelId, Collections.singletonList(userContext.getUserModel().getUserNo()), 2);
        List<ApprovalAuthorityModel> deleteUserAuthority = userAuthority.stream().filter(x -> Objects.equals(x.getApprovalLevel(), approvalCommand.getApprovalLevel())).collect(Collectors.toList());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(deleteUserAuthority)) {
            //删除当前级别的待办
            deleteTodoTask(approvalMessageModelId, deleteUserAuthority.stream().filter(x -> !x.getApprovalUser().equals(userContext.getUID())).map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()), 2);
        }
        if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.InApproval.getCode()) {
            //审批完成， 下发调度信息待办
            List<ApprovalAuthorityModel> nextUserAuthority = userAuthority.stream().filter(x -> Objects.equals(x.getApprovalLevel(), vehicleApplicationModel.getApprovalLevel())).collect(Collectors.toList());
            nextUserAuthority = userAuthority.stream().filter(x -> Objects.equals(x.getApprovalLevel(), vehicleApplicationModel.getApprovalLevel())
                    && (Strings.isEmpty(x.getDepartment()) || x.getDepartment().contains(vehicleApplicationModel.getDepartment()))).collect(Collectors.toList());
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(nextUserAuthority)) {
                //下发下级待办
                sendTodoTask(vehicleApplicationModel, nextUserAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
            }
        } else if (vehicleApplicationModel.getApprovalStatus() == ApprovalStatus.ApprovalPass.getCode()) {
            DepartmentModel department = SDK.getORGAPI().getDepartmentById(vehicleApplicationModel.getDepartment());
            if(department != null){
                if(!authorizedOrganizations.contains(department.getCompanyId())){
                    return;
                }
            }
            List<ApprovalAuthorityModel> nextUserAuthority = approvalAuthorityDao.queryByUser(authorizedOrganizations, null, SystemNewsConstant.VehicleDispatch);
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(nextUserAuthority)) {
                //下发下级调度待办
                sendDispatchTodo(vehicleApplicationModel, nextUserAuthority.stream().map(ApprovalAuthorityModel::getApprovalUserCode).collect(Collectors.toList()));
            }
        }
    }

    private BO getApprovalRecordBO(ApprovalRecordModel approvalRecordModel) {
        BO rowData = new BO();
        if (approvalRecordModel.getId() == null) {
            rowData.set(ApprovalRecordModel.FIELD_ID, UUIDGener.getUUID());
        } else {
            rowData.set(ApprovalRecordModel.FIELD_ID, approvalRecordModel.getId());
        }
        rowData.set(ApprovalRecordModel.FIELD_APPLICATIONID, approvalRecordModel.getApplicationId());
        rowData.set(ApprovalRecordModel.FIELD_APPROVALRESULT, approvalRecordModel.getApprovalResult());
        rowData.set(ApprovalRecordModel.FIELD_APPROVALUSER, approvalRecordModel.getApprovalUser());
        rowData.set(ApprovalRecordModel.FIELD_APPROVALTIME, approvalRecordModel.getApprovalTime());
        rowData.set(ApprovalRecordModel.FIELD_APPROVALLEVEL, approvalRecordModel.getApprovalLevel());
        rowData.set(ApprovalRecordModel.FIELD_APPROVALREMARK, approvalRecordModel.getApprovalRemark());
        return rowData;
    }

    public void deleteVehicleApplication(String id) {
        VehicleApplicationModel vehicleApplicationModel;
        vehicleApplicationModel = vehicleApplicationDao.queryById(id);
        if (vehicleApplicationModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        if (vehicleApplicationModel.getApprovalStatus() != ApprovalStatus.UnSubmit.getCode()
                && vehicleApplicationModel.getApprovalStatus() != ApprovalStatus.UnApproval.getCode()) {
            throw new AWSDataAccessException(ErrorMessage.ApplyHasBeApproval);
        }
        vehicleApplicationModel.setStatus(false);
        vehicleApplicationModel.setUpdateDate(new Date());
        vehicleApplicationModel.setUpdateUser(userContext.getUID());
        SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel));
    }

    /**
     * 分页查询调度数据
     *
     * @param currentPage currentPage
     * @param pageSize    pageSize
     * @return VehicleApplicationPageVo
     */
    public PageVo<VehicleApplicationPageVo> queryDispatchByPage(String currentPage, String pageSize) {
        PageVo<VehicleApplicationPageVo> result = new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), 0, new ArrayList<>());
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int size = Integer.parseInt(pageSize);
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ApprovalAuthorityModel> users
                = approvalAuthorityDao.queryByUser(authorizedOrganizations, userContext.getUID(), SystemNewsConstant.VehicleDispatch);
        if (CollectionUtils.isEmpty(users) || users.stream().noneMatch(x -> x.getApprovalUser().contains(userContext.getUID()))) {
            return result;
        }
        List<VehicleApplicationModel> vehicleApplicationModels
                = vehicleApplicationDao.queryDispatchByPage(authorizedOrganizations, startNum, size, null, null, false, null, null);
        CommonService commonService = new CommonService();
        List<VehicleApplicationPageVo> results = vehicleApplicationModels.stream().map(x -> {
            VehicleApplicationPageVo applicationPageVo = new VehicleApplicationPageVo();
            BeanUtils.copyProperties(x, applicationPageVo);
            AllStatus allStatus = VehicleApplicationModel.getAllStatus(x);
            applicationPageVo.setDisplayStatus(allStatus.getCode());
            applicationPageVo.setDisplayStatusStr(AllStatus.getDescriptionByCode(allStatus.getCode()));
            applicationPageVo.setApplyDepartment(commonService.getDepartmentName(x.getDepartment()));
            applicationPageVo.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            applicationPageVo.setApprovalStatusStr(ApprovalStatus.getDescriptionByCode(x.getApprovalStatus()));
            applicationPageVo.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            applicationPageVo.setDispatchStatusStr(DispatchStatus.getDescriptionByCode(x.getDispatchStatus()));
            applicationPageVo.setReason(x.getUseVehicleReason());
            return applicationPageVo;
        }).collect(Collectors.toList());
        result.setTotal(vehicleApplicationDao.queryDispatchCount(authorizedOrganizations, null, null, false, null, null));
        result.setList(results);
        return new PageVo<>(result.getCurrentPage(), result.getPageSize(), result.getTotal(), results);
    }


    public PageVo<VehicleApplicationPageVo> queryMyDispatchByPage(String currentPage, String pageSize, String startTime, String endTime, String search) {
        Date startDate = StringUtils.isEmpty(startTime) ? null : UtilDate.parseTsFromDate(startTime);
        Date endDate = StringUtils.isEmpty(endTime) ? null : UtilDate.getNextDay(UtilDate.parseTsFromDate(endTime));
        PageVo<VehicleApplicationPageVo> result = new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), 0, new ArrayList<>());
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int size = Integer.parseInt(pageSize);
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<VehicleApplicationModel> vehicleApplicationModels
                = vehicleApplicationDao.queryDispatchByPage(
                authorizedOrganizations, startNum, size, startDate, endDate,
                true, userContext.getUniqueId(), search);
        CommonService commonService = new CommonService();
        List<VehicleApplicationPageVo> results = vehicleApplicationModels.stream().map(x -> {
            VehicleApplicationPageVo applicationPageVo = new VehicleApplicationPageVo();
            BeanUtils.copyProperties(x, applicationPageVo);
            AllStatus allStatus = VehicleApplicationModel.getAllStatus(x);
            applicationPageVo.setDisplayStatus(allStatus.getCode());
            applicationPageVo.setDisplayStatusStr(AllStatus.getDescriptionByCode(allStatus.getCode()));
            applicationPageVo.setApplyDepartment(commonService.getDepartmentName(x.getDepartment()));
            applicationPageVo.setApplyUserName(commonService.getUserName(x.getApplyUser()));
            applicationPageVo.setApprovalStatusStr(ApprovalStatus.getDescriptionByCode(x.getApprovalStatus()));
            applicationPageVo.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            applicationPageVo.setDispatchStatusStr(DispatchStatus.getDescriptionByCode(x.getDispatchStatus()));
            applicationPageVo.setReason(x.getUseVehicleReason());
            return applicationPageVo;
        }).collect(Collectors.toList());
        result.setTotal(vehicleApplicationDao.queryDispatchCount(authorizedOrganizations, startDate, endDate,
                true, userContext.getUniqueId(), search));
        result.setList(results);
        return new PageVo<>(result.getCurrentPage(), result.getPageSize(), result.getTotal(), results);
    }

    /**
     * 获取出行日历
     *
     * @param date 当前年月
     * @return 当月有出车的日期
     */
    public List<String> departureCalendar(String date) {
        Date dateTime = UtilDate.parseTsFromDate(date);
        Date firstDay = UtilDate.getFirstDayOfMonth(dateTime);
        Date endDay = UtilDate.getFirstDayOfNextMonth(dateTime);
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        return vehicleApplicationDao.departureCalendar(authorizedOrganizations, firstDay, endDay);
    }


    public PageVo<DepartureCalendarVo> departureCalendarList(String date, String currentPage, String pageSize) {
        Date firstDay = UtilDate.parse(date);
        Date endDay = UtilDate.getNextDay(firstDay);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int size = Integer.parseInt(pageSize);
        CommonService commonService = new CommonService();
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<DepartureCalendarVo> vehicleApplicationModels = vehicleApplicationDao.departureCalendarList(authorizedOrganizations, firstDay, endDay, startNum, size);
        int count = vehicleApplicationDao.departureCalendarCount(authorizedOrganizations, firstDay, endDay);
        List<DepartureCalendarVo> departureCalendarVos = vehicleApplicationModels.stream().map(x -> {
            UserModel userModel = SDK.getORGAPI().getUserByUniqueId(x.getApplyUser());
            if (userModel != null) {
                x.setApplyUserName(userModel.getUserName());
                x.setContactPhone(userModel.getMobile());
            }
            x.setDepartureStatusStr(DepartureStatus.getDescriptionByCode(x.getDepartureStatus()));
            x.setDisplayStatus(AllStatus.CompleteDeparture.getCode());
            x.setDisplayStatusStr(AllStatus.CompleteDeparture.getDescription());
            x.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
            x.setUseVehicleTypeStr(UseVehicleType.getDescriptionByCode(x.getUseVehicleType()));
            x.setFileVos(commonService.getFileVo(x.getFiles(), x.getId(), VehicleDispatchModel.FIELD_FILES));
            return x;
        }).collect(Collectors.toList());
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), count, departureCalendarVos);
    }

    private String getNextApplyNo() {
        int number = 1;
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd");
        String currentDate = "YC" + dayFormat.format(new Date());
        String maxApplyNo = vehicleApplicationDao.queryMaxApplyNo();
        if (StringUtils.isEmpty(maxApplyNo) || !maxApplyNo.contains(currentDate)) {
            return currentDate + String.format("%04d", number);
        }
        number = Integer.parseInt(maxApplyNo.replace(currentDate, "")) + 1;
        return currentDate + String.format("%04d", number);
    }

    private Integer getNextApprovalLevel(String departmentId, Integer currentLevel) {
        DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(departmentId);
        CompanyModel company = SDK.getORGAPI().getCompanyById(departmentModel.getCompanyId());
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(company.getId(), userContext);
        List<ApprovalAuthorityModel> users = approvalAuthorityDao.queryAll(authorizedOrganizations);
        users = users.stream().filter(x -> Strings.isEmpty(x.getDepartment()) || x.getDepartment().contains(departmentId)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(users)) {
            throw new AWSDataAccessException(ErrorMessage.VehicleApprovalNotHasPerson);
        }
        users.sort(Comparator.comparing(ApprovalAuthorityModel::getApprovalLevel));
        List<ApprovalAuthorityModel> nextUsers = users.stream().filter(x -> x.getApprovalLevel() > currentLevel).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(nextUsers)) {
            return null;
        }
        return nextUsers.get(0).getApprovalLevel();
    }

    //下发待办
    private void sendTodoTask(VehicleApplicationModel vehicleApplicationModel, List<String> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        Map<String, String> urlMap = new HashMap<>();
        urlMap.put("cmd", SystemNewsConstant.HomeUrl);
        urlMap.put("type", "use-vehicle-approval");
        urlMap.put("id", vehicleApplicationModel.getId());
        String link = SystemNewsConstant.routeUrl(urlMap);
        SendTodoCommand command = new SendTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleApproval);
        command.setModelId(vehicleApplicationModel.getMessageModelId());
        command.setSubject("请及时处理" + userContext.getUserName() + "提交的用车申请");
        command.setLink(link);
        command.setType("1");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        command.setLevel("3");
        command.setDocCreator(JSONArray.toJSONString(Collections.singleton(new TargetCommand(userContext.getUserModel().getUserNo()))));
        command.setCreateTime(UtilDate.datetimeFormat(new Date()));
        SDK.getLogAPI().consoleInfo("发送待审批todo:" + JSON.toJSONString(command));
        MessageService.sendTodo(command);
    }

    //下发待阅
    private void sendDispatchReadTask(VehicleApplicationModel vehicleApplicationModel, List<String> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        userIds = userIds.stream().distinct().collect(Collectors.toList());
        String applyUser = new CommonService().getUserName(vehicleApplicationModel.getApplyUser());
        Map<String, String> urlMap = new HashMap<>();
        urlMap.put("cmd", SystemNewsConstant.HomeUrl);
        urlMap.put("type", "dispatch-detail");
        urlMap.put("id", vehicleApplicationModel.getId());
        String link = SystemNewsConstant.routeUrl(urlMap);
        SendTodoCommand command = new SendTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleDispatch);
        command.setModelId(vehicleApplicationModel.getId());
        command.setSubject(applyUser + "提交的用车申请单" + vehicleApplicationModel.getApplyNo() + "，请及时查阅");
        command.setLink(link);
        command.setType("2");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        command.setLevel("3");
        command.setDocCreator(JSONArray.toJSONString(Collections.singleton(new TargetCommand(userContext.getUserModel().getUserNo()))));
        command.setCreateTime(UtilDate.datetimeFormat(new Date()));
        SDK.getLogAPI().consoleInfo("发送todo:" + JSON.toJSONString(command));
        MessageService.sendTodo(command);
    }

    //下发待阅
    private void sendToReadTask(VehicleApplicationModel vehicleApplicationModel, List<String> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        String applyUser = new CommonService().getUserName(vehicleApplicationModel.getApplyUser());
        Map<String, String> urlMap = new HashMap<>();
        urlMap.put("cmd", SystemNewsConstant.HomeUrl);
        urlMap.put("type", "use-vehicle-approval");
        urlMap.put("id", vehicleApplicationModel.getId());
        String link = SystemNewsConstant.routeUrl(urlMap);
        SendTodoCommand command = new SendTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleApproval);
        command.setModelId(vehicleApplicationModel.getMessageModelId());
        command.setSubject(applyUser + "提交的用车申请单" + vehicleApplicationModel.getApplyNo() + "被审批通过， 请查阅");
        command.setLink(link);
        command.setType("2");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        command.setLevel("3");
        command.setDocCreator(JSONArray.toJSONString(Collections.singleton(new TargetCommand(userContext.getUserModel().getUserNo()))));
        command.setCreateTime(UtilDate.datetimeFormat(new Date()));
        SDK.getLogAPI().consoleInfo("发送todo:" + JSON.toJSONString(command));
        MessageService.sendTodo(command);
    }

    //删除待办
    private void deleteTodoTask(String approvalMessageModelId, List<String> userIds, int type) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        DeleteTodoCommand command = new DeleteTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleApproval);
        command.setModelId(approvalMessageModelId);
        command.setOptType(type);
//        command.setType("1");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("删除todo:" + JSON.toJSONString(command));
        MessageService.deleteTodo(command);
    }

    //设为已办
    private void setTodoDone(String approvalMessageModelId, List<String> userIds, int optType) {
//        String link = SystemNewsConstant.routeUrl("use-vehicle-approval", vehicleApplicationModel.getId());
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        SetTodoDoneCommand command = new SetTodoDoneCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleApproval);
        command.setModelId(approvalMessageModelId);
        command.setOptType(optType);
//        command.setType("2");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        SDK.getLogAPI().consoleInfo("完成审批todo:" + JSON.toJSONString(command));
        MessageService.setTodoDone(command);
    }

    /**
     * 发送调度待办
     *
     * @param vehicleApplicationModel vehicleApplicationModel
     * @param userIds                 userIds
     */
    private void sendDispatchTodo(VehicleApplicationModel vehicleApplicationModel, List<String> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        Map<String, String> urlMap = new HashMap<>();
        urlMap.put("cmd", SystemNewsConstant.HomeUrl);
        urlMap.put("type", "dispatch-detail");
        urlMap.put("id", vehicleApplicationModel.getId());
        String link = SystemNewsConstant.routeUrl(urlMap);
        SendTodoCommand command = new SendTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        command.setModelName(SystemNewsConstant.APP_Name + "->" + SystemNewsConstant.VehicleDispatch);
        command.setModelId(vehicleApplicationModel.getMessageModelId());
        command.setSubject("请及时调度" + userContext.getUserName() + "提交的用车申请");
        command.setLink(link);
        command.setType("1");
        command.setTargets(JSONArray.toJSONString(userIds.stream().map(TargetCommand::new).collect(Collectors.toList())));
        command.setLevel("3");
        command.setCreateTime(UtilDate.datetimeFormat(new Date()));
        command.setDocCreator(JSONArray.toJSONString(Collections.singleton(new TargetCommand(userContext.getUserModel().getUserNo()))));
        SDK.getLogAPI().consoleInfo("发送调度待办:" + JSON.toJSONString(command));
        MessageService.sendTodo(command);
    }

    public List<Map<Integer, String>> queryDownloadData(String startTime, String endTime, Integer vehicleSource) {
        List<Map<Integer, String>> results = new ArrayList<>();
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        Date startDate = StringUtils.isEmpty(startTime) ? null : UtilDate.parseTsFromDate(startTime);
        Date endDate = StringUtils.isEmpty(endTime) ? null : UtilDate.getNextDay(UtilDate.parseTsFromDate(endTime));
        List<ExportDataVo> data = this.vehicleApplicationDao.queryDownloadData(authorizedOrganizations, startDate, endDate, vehicleSource);

        CommonService commonService = new CommonService();
        List<String> headers = new ArrayList<>(Arrays.asList("申请单号", "申请人", "申请部门", "申请人电话", "申请时间", "出发地点",
                "目的地", "乘车人", "车牌号", "车辆来源", "发车时间", "还车时间", "用车里程", "司机", "司机电话"));
        HashMap<Integer, String> headerMap = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            headerMap.putIfAbsent(i, headers.get(i));
        }
        results.add(headerMap);

        for (ExportDataVo exportDataVo : data) {
            HashMap<Integer, String> dataMap = new HashMap<>();
            for (int i = 0; i < headers.size(); i++) {
                if (i == 0) {
                    dataMap.putIfAbsent(i, exportDataVo.getApplyNo());
                }
                if (i == 1) {
                    dataMap.putIfAbsent(i, commonService.getUserName(exportDataVo.getApplyUser()));
                }
                if (i == 2) {
                    dataMap.putIfAbsent(i, commonService.getDepartmentNameByUserId(exportDataVo.getApplyUser()));
                }
                if (i == 3) {
                    dataMap.putIfAbsent(i, commonService.getUserMobile(exportDataVo.getApplyUser()));
                }
                if (i == 4) {
                    dataMap.putIfAbsent(i, UtilDate.datetimeFormat(exportDataVo.getApplyTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                if (i == 5) {
                    dataMap.putIfAbsent(i, exportDataVo.getDepartureLocation());
                }
                if (i == 6) {
                    dataMap.putIfAbsent(i, exportDataVo.getDestination());
                }
                if (i == 7) {
                    dataMap.putIfAbsent(i, VehicleApplicationModel.getPassenger(exportDataVo.getInternalPassenger(), exportDataVo.getPassengerInformation()));
                }
                if (i == 8) {
                    dataMap.putIfAbsent(i, exportDataVo.getLicensePlateNumber());
                }
                if (i == 9) {
                    dataMap.putIfAbsent(i, UseVehicleType.getDescriptionByCode(exportDataVo.getUseVehicleType()));
                }
                if (i == 10) {
                    dataMap.putIfAbsent(i, UtilDate.datetimeFormat(exportDataVo.getDepartureTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                if (i == 11) {
                    dataMap.putIfAbsent(i, UtilDate.datetimeFormat(exportDataVo.getReturnTime(), "yyyy-MM-dd HH:mm:ss"));
                }
                if (i == 12) {
                    dataMap.putIfAbsent(i, exportDataVo.getMillage());
                }
                if (i == 13) {
                    if ((exportDataVo.getUseVehicleType() == UseVehicleType.Internal.getCode()
                            || exportDataVo.getUseVehicleType() == UseVehicleType.External.getCode())) {
                        DriverModel driverModel = this.driverDao.queryById(exportDataVo.getDriver());
                        if (driverModel != null) {
                            dataMap.putIfAbsent(i, driverModel.getName());
                        }else{
                            dataMap.putIfAbsent(i, exportDataVo.getDriver());
                        }
                    } else {
                        dataMap.putIfAbsent(i, exportDataVo.getDriver());
                    }
                }
                if (i == 14) {
                    dataMap.putIfAbsent(i, exportDataVo.getDriverMobile());
                }
            }
            results.add(dataMap);
        }
        return results;
    }
}