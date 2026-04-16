package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bpmn.engine.model.run.delegate.EAITaskInstance;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alipay.remoting.util.StringUtils;
import com.zemic.zos.news.management.command.VehicleCommand;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.dao.DriverDao;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import com.zemic.zos.news.management.dao.VehicleApplicationDao;
import com.zemic.zos.news.management.dao.VehicleDao;
import com.zemic.zos.news.management.enums.*;
import com.zemic.zos.news.management.model.DriverModel;
import com.zemic.zos.news.management.model.VehicleApplicationModel;
import com.zemic.zos.news.management.model.VehicleDispatchModel;
import com.zemic.zos.news.management.model.VehicleModel;
import com.zemic.zos.news.management.vo.*;
import org.springframework.beans.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class VehicleService {
    private final VehicleDao vehicleDao;
    private final DriverDao driverDao;
    private final VehicleApplicationDao vehicleApplicationDao;
    private final UserContext userContext;
    private final SystemPermissionDao systemPermissionDao;

    public VehicleService(UserContext userContext) {
        this.userContext = userContext;
        this.vehicleDao = new VehicleDao();
        this.driverDao = new DriverDao();
        this.vehicleApplicationDao = new VehicleApplicationDao();
        this.systemPermissionDao = new SystemPermissionDao();
    }

    public void create(VehicleCommand vehicleCommand) {
        VehicleModel vehicleModel = new VehicleModel();
        if (String.valueOf(FuelType.PureElectric.getCode()).equals(vehicleCommand.getFuelType())) {
            vehicleCommand.setFuelGrade(null);
        }
        BeanUtils.copyProperties(vehicleCommand, vehicleModel);
        vehicleModel.setEnabled(true);
        List<FormFile> fileList = SDK.getBOAPI().getFiles(vehicleCommand.getId(), VehicleModel.FIELD_FILES);
        if (CollectionUtils.isEmpty(vehicleCommand.getFiles())) {
            vehicleModel.setFiles(null);
            SDK.getBOAPI().removeFiles(vehicleCommand.getId(), VehicleModel.DATABASE_ENTITY);
        } else {
            List<FormFile> deleteFile = fileList.stream().filter(old -> vehicleCommand.getFiles().stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            vehicleModel.setFiles(vehicleCommand.getFiles().stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(vehicleCommand, conn);
            SDK.getBOAPI().createDataBO(VehicleModel.DATABASE_ENTITY, VehicleModel.getVehicleModelBO(vehicleModel), userContext, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }


    public void update(VehicleCommand vehicleCommand) {
        VehicleModel vehicleModel = vehicleDao.queryById(vehicleCommand.getId());
        if (vehicleModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }

        if (String.valueOf(FuelType.PureElectric.getCode()).equals(vehicleCommand.getFuelType())) {
            vehicleCommand.setFuelGrade(null);
        }
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(vehicleCommand, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
        if (vehicleModel.getEnabled() == null) {
            vehicleModel.setEnabled(true);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        vehicleModel.setLicensePlateNumber(vehicleCommand.getLicensePlateNumber());
        vehicleModel.setDepartment(vehicleCommand.getDepartment());
        vehicleModel.setBrand(vehicleCommand.getBrand());
        vehicleModel.setFuelType(vehicleCommand.getFuelType());
        vehicleModel.setFuelGrade(vehicleCommand.getFuelGrade());
        vehicleModel.setMileage(vehicleCommand.getMileage());
        vehicleModel.setRemark(vehicleCommand.getRemark());
        vehicleModel.setDriver(vehicleCommand.getDriver());
        vehicleModel.setVehicleSource(vehicleCommand.getVehicleSource());
        vehicleModel.setUpdateDate(time);
        vehicleModel.setUpdateUser(userContext.getUID());
        vehicleModel.setVehicleType(vehicleCommand.getVehicleType());
        vehicleModel.setPassengerCapacity(vehicleCommand.getPassengerCapacity());
        List<FormFile> fileList = SDK.getBOAPI().getFiles(vehicleCommand.getId(), VehicleModel.FIELD_FILES);
        if (CollectionUtils.isEmpty(vehicleCommand.getFiles())) {
            vehicleModel.setFiles(null);
            SDK.getBOAPI().removeFiles(vehicleCommand.getId(), VehicleModel.DATABASE_ENTITY);
        } else {
            List<FormFile> deleteFile = fileList.stream().filter(old -> vehicleCommand.getFiles().stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            vehicleModel.setFiles(vehicleCommand.getFiles().stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }
        vehicleDao.update(vehicleModel);
    }

    public void enableVehicle(String id, Boolean enabled) {
        VehicleModel vehicleModel = vehicleDao.queryById(id);
        if (vehicleModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        if (vehicleModel.getEnabled() == enabled) {
            throw new AWSDataAccessException(enabled ? ErrorMessage.VehicleIsEnabled : ErrorMessage.VehicleIsDisEnabled);
        }
        vehicleModel.setUpdateDate(new Date());
        vehicleModel.setUpdateUser(userContext.getUID());
        vehicleModel.setEnabled(enabled);
        vehicleDao.update(vehicleModel);
    }

    public void deleteVehicle(String id) {
        VehicleModel vehicleModel = vehicleDao.queryById(id);
        if (vehicleModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        int vehicleApplicationModel = vehicleApplicationDao.queryVehicleCount(vehicleModel.getId());
        if (vehicleApplicationModel > 0) {
            throw new AWSDataAccessException(ErrorMessage.VehicleExistApplication);
        }
        SDK.getBOAPI().remove(VehicleModel.DATABASE_ENTITY, id);
    }

    public List<VehicleDropDownVo> queryVehicleDropdown(String type) {
        VehicleSource vehicleSource = type == null ? null
                : type.equals(String.valueOf(UseVehicleType.Internal.getCode())) ? VehicleSource.Inside
                : type.equals(String.valueOf(UseVehicleType.External.getCode())) ? VehicleSource.External : null;
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<VehicleModel> vehicleModels = vehicleDao.queryAll(authorizedOrganizations, vehicleSource);

        return vehicleModels.stream().map(x -> {
                    String driverName = null;
                    String driverPhone = null;
                    if (x.getDriver() != null) {
                        DriverModel driverModel = driverDao.queryById(x.getDriver());
                        if (driverModel != null) {
                            driverName = driverModel.getName();
                            driverPhone = driverModel.getContactPhone();
                        }
                    }
                    return new VehicleDropDownVo(x.getId(), x.getLicensePlateNumber(), x.getBrand(), x.getDriver(), driverName, driverPhone);
                }
        ).collect(Collectors.toList());
    }

    /**
     * 分页查询
     *
     * @param currentPage currentPage
     * @param pageSize    pageSize
     * @return VehiclePageVo
     */
    public PageVo<VehiclePageVo> queryVehicleByPage(String currentPage, String pageSize, String search) {
        List<VehiclePageVo> list = new ArrayList<>();
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int size = Integer.parseInt(pageSize);
        List<VehicleModel> vehicleModels = vehicleDao.queryByPage(startNum, size, authorizedOrganizations, search);
        for (VehicleModel vehicleModel : vehicleModels) {
            CommonService commonService = new CommonService();
            VehiclePageVo vehiclePageVo = new VehiclePageVo();
            BeanUtils.copyProperties(vehicleModel, vehiclePageVo);
            vehiclePageVo.setDepartment(commonService.getDepartmentName(vehicleModel.getDepartment()));
            if (!StringUtils.isEmpty(vehicleModel.getFiles())) {
                vehiclePageVo.setVehicleFileId(commonService.getFileName(vehiclePageVo.getId(), vehicleModel.getFiles().split(",")[0]));
            }
            vehiclePageVo.setCreator(commonService.getUserName(vehicleModel.getCreator()));
            DriverModel driverModel = driverDao.queryById(vehicleModel.getDriver());
            if (driverModel != null) {
                vehiclePageVo.setDriverName(driverModel.getName());
            }
            vehiclePageVo.setVehicleSourceStr(VehicleSource.getDescriptionByCode(vehicleModel.getVehicleSource()));
            list.add(vehiclePageVo);
        }

        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize),
                vehicleDao.queryVehicleCount(authorizedOrganizations, search), list);
    }


    public VehicleVo queryVehicleById(String id) {
        VehicleModel vehicleModel = vehicleDao.queryById(id);
        if (vehicleModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        if (userContext.getUID().equals("")) {
            EAITaskInstance baiduTask
                    = SDK.getTaskAPI().createEAITaskInstance(SystemNewsConstant.APP_Name,
                    id,
                    userContext.getUID(), userContext.getUID(), "用车申请详情",
                    "./w?sid=@sid&cmd=com.awspaas.user.apps.vehiclemanagement_home#/edit-apply/2329f58d-032a-414d-9b86-1fac7dfc4565",
                    1);
        }
        VehicleVo vehicleVo = new VehicleVo();
        BeanUtils.copyProperties(vehicleModel, vehicleVo);

        CommonService commonService = new CommonService();
        vehicleVo.setDepartmentName(commonService.getDepartmentName(vehicleVo.getDepartment()));
        vehicleVo.setCreatorName(commonService.getUserName(vehicleVo.getCreator()));
        vehicleVo.setFuelTypeName(FuelType.getDescriptionByCode(vehicleVo.getFuelType()));
        vehicleVo.setFuelGradeName(FuelGrade.getDescriptionByCode(vehicleVo.getFuelGrade()));
        vehicleVo.setVehicleTypeStr(VehicleType.getDescriptionByCode(vehicleVo.getVehicleType()));
        vehicleVo.setVehicleSourceStr(VehicleSource.getDescriptionByCode(vehicleVo.getVehicleSource()));
        vehicleVo.setEnabled(vehicleVo.getEnabled());
        vehicleVo.setBoName(VehicleModel.DATABASE_ENTITY);

        DriverModel driverModel = driverDao.queryById(vehicleVo.getDriver());
        if (driverModel != null) {
            vehicleVo.setDriverName(driverModel.getName());
        }
        vehicleVo.setFiles(commonService.getFileVo(vehicleModel.getFiles(), vehicleModel.getId(), VehicleModel.FIELD_FILES));
        return vehicleVo;
    }

    private void validate(VehicleCommand vehicleCommand, Connection connection) {
        if (StringUtils.isEmpty(vehicleCommand.getBrand())) {
            throw new AWSDataAccessException(ErrorMessage.VehicleBrandNotBeNull);
        }
        if (vehicleCommand.getBrand().length() > 30) {
            throw new AWSDataAccessException(ErrorMessage.VehicleBrandTooLong);
        }
        if (StringUtils.isEmpty(vehicleCommand.getLicensePlateNumber())) {
            throw new AWSDataAccessException(ErrorMessage.VehicleNumberNotBeNull);
        }
        if (StringUtils.isEmpty(vehicleCommand.getMileage())) {
            throw new AWSDataAccessException(ErrorMessage.VehicleMileageNotBeNull);
        }
        if (StringUtils.isEmpty(vehicleCommand.getFuelType())) {
            throw new AWSDataAccessException(ErrorMessage.VehicleFuelTypeNotBeNull);
        }
        if (vehicleCommand.getVehicleType() == null) {
            throw new AWSDataAccessException(ErrorMessage.VehicleTypeMustNotBeNull);
        }
        if (vehicleCommand.getVehicleSource() == null) {
            throw new AWSDataAccessException(ErrorMessage.VehicleSourceNotBeNull);
        }
        if (vehicleCommand.getPassengerCapacity() == null || vehicleCommand.getPassengerCapacity() < 1) {
            throw new AWSDataAccessException(ErrorMessage.PassengerCapacityMustNotNull);
        }
        List<Object> params = new ArrayList<>();
        StringBuilder whereClause = new StringBuilder();
        whereClause.append(VehicleModel.FIELD_LICENSEPLATENUMBER).append(" = ? ");
        params.add(vehicleCommand.getLicensePlateNumber());
        if (!StringUtils.isEmpty(vehicleCommand.getId())) {
            whereClause.append("AND ID <> ? ");
            params.add(vehicleCommand.getId());
        }
        List<String> drivers = vehicleDao.queryIdListBy(connection, whereClause.toString(), params.toArray());
        if (!CollectionUtils.isEmpty(drivers)) {
            throw new AWSDataAccessException(ErrorMessage.VehicleIsExist);
        }
    }


    public PageVo<VehicleOutRecordVo> vehicleOutRecord(String vehicleId, String driverId, String currentPage, String pageSize) {
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int pageSizeInt = Integer.parseInt(pageSize);
        CommonService commonService = new CommonService();
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        List<VehicleOutRecordVo> recordVos
                = vehicleApplicationDao.vehicleOutRecordByPage(authorizedOrganizations, vehicleId, driverId, startNum, pageSizeInt)
                .stream().map(x -> {
                    VehicleOutRecordVo vo = new VehicleOutRecordVo();
                    BeanUtils.copyProperties(x, vo);
                    DriverModel driverModel = driverDao.queryById(x.getDriver());
                    if (driverModel != null) {
                        vo.setDriver(driverModel.getId());
                        vo.setDriverName(driverModel.getName());
                        vo.setDriverTime(driverModel.getGetTime());
                        UserModel user = SDK.getORGAPI().getUser(driverModel.getCode());
                        if (user != null) {
                            vo.setDepartment(commonService.getDepartmentName(user.getDepartmentId()));
                        }
                    }
                    UserModel userModel = SDK.getORGAPI().getUserByUniqueId(x.getApplyUser());
                    if (userModel != null) {
                        vo.setApplyUserName(userModel.getUserName());
                        vo.setApplyUserMobile(userModel.getMobile());
                    }
                    vo.setPassenger(VehicleApplicationModel.getPassenger(x.getInternalPassenger(), x.getPassengerInformation()));
                    vo.setFileVos(commonService.getFileVo(x.getFiles(), x.getId(), VehicleDispatchModel.FIELD_FILES));
                    return vo;
                }).collect(Collectors.toList());
        int total = vehicleApplicationDao.vehicleOutRecordCount(authorizedOrganizations, vehicleId, driverId);
        return new PageVo<>(Integer.parseInt(currentPage), pageSizeInt, total, recordVos);
    }

}
