package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.command.VehicleServiceCommand;
import com.zemic.zos.news.management.dao.DriverDao;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import com.zemic.zos.news.management.dao.VehicleServiceDao;
import com.zemic.zos.news.management.enums.FuelGrade;
import com.zemic.zos.news.management.enums.FuelType;
import com.zemic.zos.news.management.enums.VehicleServiceType;
import com.zemic.zos.news.management.model.DriverModel;
import com.zemic.zos.news.management.model.VehicleModel;
import com.zemic.zos.news.management.model.VehicleServiceModel;
import com.zemic.zos.news.management.vo.PageVo;
import com.zemic.zos.news.management.vo.VehicleServicePageVo;
import org.springframework.beans.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class VehicleServiceService {

    private final UserContext userContext;
    private VehicleServiceDao vehicleServiceDao;
    private SystemPermissionDao systemPermissionDao;
    private final DriverDao driverDao;

    public VehicleServiceService(UserContext userContext) {
        this.userContext = userContext;
        this.vehicleServiceDao = new VehicleServiceDao();
        this.systemPermissionDao = new SystemPermissionDao();
        this.driverDao = new DriverDao();
    }

    public void create(VehicleServiceCommand command) {
        VehicleServiceModel vehicleServiceModel = new VehicleServiceModel();
        BeanUtils.copyProperties(command, vehicleServiceModel);
        vehicleServiceModel.setAddUser(userContext.getUniqueId());
        vehicleServiceModel.setRegistrationTime(new Date());
        vehicleServiceModel.setStatus(true);
        List<FormFile> fileList = SDK.getBOAPI().getFiles(command.getId(), VehicleModel.FIELD_FILES);
        if (CollectionUtils.isEmpty(command.getFiles())) {
            vehicleServiceModel.setFiles(null);
            SDK.getBOAPI().removeFiles(command.getId(), VehicleModel.DATABASE_ENTITY);
        } else {
            List<FormFile> deleteFile = fileList.stream().filter(old -> command.getFiles().stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            vehicleServiceModel.setFiles(
                    command.getFiles().stream().filter(x ->
                            fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(vehicleServiceModel, conn);
//            vehicleServiceDao.insert(vehicleServiceModel);
            SDK.getBOAPI().createDataBO(VehicleServiceModel.DATABASE_ENTITY, VehicleServiceModel.getVehicleServiceModelBO(vehicleServiceModel), userContext, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    public PageVo<VehicleServicePageVo> queryVehicleServiceByPage(String currentPage, String pageSize, String driver, String vehicle) {
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int size = Integer.parseInt(pageSize);
        CommonService commonService = new CommonService();
        String userId = null;
        if (!Strings.isBlank(driver)) {
            DriverModel driverModel = driverDao.queryById(driver);
            if (driverModel != null) {
                UserModel userModel = SDK.getORGAPI().getUser(driverModel.getCode());
                userId = userModel == null ? null : userModel.getUniqueId();
            }
        }
        List<VehicleServiceModel> list = vehicleServiceDao.queryVehicleServiceByPage(startNum, size, userId, vehicle, authorizedOrganizations);
        if (CollectionUtils.isEmpty(list)) {
            return new PageVo<>(1, Integer.parseInt(pageSize), 0, new ArrayList<>());
        }
        List<VehicleServicePageVo> resultList = list.stream().map(x -> {
            VehicleServicePageVo pageVo = new VehicleServicePageVo();
            BeanUtils.copyProperties(x, pageVo);
            pageVo.setFuelFormStr(FuelType.getDescriptionByCode(x.getFuelForm()));
            pageVo.setFuelNumberStr(FuelGrade.getDescriptionByCode(x.getFuelForm()));
            pageVo.setFiles(commonService.getFileVo(x.getFiles(), x.getId(), VehicleServiceModel.FIELD_FILES));
            pageVo.setAddUserName(commonService.getUserName(x.getAddUser()));
            return pageVo;
        }).collect(Collectors.toList());
        Integer total = vehicleServiceDao.queryVehicleServiceCount(userId, vehicle, authorizedOrganizations);
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), total, resultList);
    }


    private void validate(VehicleServiceModel vehicleServiceModel, Connection conn) {
        if (Strings.isBlank(vehicleServiceModel.getVehicle())) {
            throw new AWSDataAccessException(ErrorMessage.VehicleServiceVehicleNotBeNull);
        }
        if (vehicleServiceModel.getVehicleServiceType() == null) {
            throw new AWSDataAccessException(ErrorMessage.VehicleServiceTypeNotBeNull);
        }
        if (vehicleServiceModel.getVehicleServiceType() == VehicleServiceType.Repair.getCode()) {
            if (Strings.isBlank(vehicleServiceModel.getRepairProject())) {
                throw new AWSDataAccessException(ErrorMessage.RepairProjectNotBeNull);
            }
            if (vehicleServiceModel.getRepairProject().length() > 100) {
                throw new AWSDataAccessException(ErrorMessage.RepairProjectTooLong);
            }
            if (vehicleServiceModel.getRepairDate() == null) {
                throw new AWSDataAccessException(ErrorMessage.RepairDateNotBeNull);
            }
            if (Strings.isBlank(vehicleServiceModel.getRepairLocation())) {
                throw new AWSDataAccessException(ErrorMessage.RepairLocationNotBeNull);
            }
            if (vehicleServiceModel.getRepairLocation().length() > 100) {
                throw new AWSDataAccessException(ErrorMessage.RepairLocationTooLong);
            }
            if (vehicleServiceModel.getRepairCost() == null) {
                throw new AWSDataAccessException(ErrorMessage.RepairCostNotBeNull);
            }
        } else if (vehicleServiceModel.getVehicleServiceType() == VehicleServiceType.Maintenance.getCode()) {
            if (vehicleServiceModel.getMaintenanceMileage() == null) {
                throw new AWSDataAccessException(ErrorMessage.MaintenanceMileageNotBeNull);
            }
            if (vehicleServiceModel.getMaintenanceStartDate() == null) {
                throw new AWSDataAccessException(ErrorMessage.MaintenanceStartDateNotBeNull);
            }
            if (vehicleServiceModel.getMaintenanceEndDate() == null) {
                throw new AWSDataAccessException(ErrorMessage.MaintenanceEndDateNotBeNull);
            }
            if (vehicleServiceModel.getMaintenanceCost() == null) {
                throw new AWSDataAccessException(ErrorMessage.MaintenanceCostNotBeNull);
            }
        } else if (vehicleServiceModel.getVehicleServiceType() == VehicleServiceType.Fuel.getCode()) {
            if (vehicleServiceModel.getFuelForm()== null) {
                throw new AWSDataAccessException(ErrorMessage.FuelFormNotBeNull);
            }
            if (vehicleServiceModel.getFuelNumber()== null) {
                throw new AWSDataAccessException(ErrorMessage.FuelNumberNotBeNull);
            }
            if (vehicleServiceModel.getFuelDate() == null) {
                throw new AWSDataAccessException(ErrorMessage.FuelDateNotBeNull);
            }
            if (vehicleServiceModel.getFuelCost() == null) {
                throw new AWSDataAccessException(ErrorMessage.FuelCostNotBeNull);
            }
        } else if (vehicleServiceModel.getVehicleServiceType() == VehicleServiceType.Other.getCode()) {
            if (vehicleServiceModel.getCostAmount() == null) {
                throw new AWSDataAccessException(ErrorMessage.CostAmountNotBeNull);
            }
            if (vehicleServiceModel.getCostDate() == null) {
                throw new AWSDataAccessException(ErrorMessage.CostDateNotBeNull);
            }
            if (Strings.isBlank(vehicleServiceModel.getCostProject())) {
                throw new AWSDataAccessException(ErrorMessage.CostProjectNotBeNull);
            }
            if (vehicleServiceModel.getCostProject().length() > 100) {
                throw new AWSDataAccessException(ErrorMessage.CostProjectTooLong);
            }
        }
        if (Strings.isEmpty(vehicleServiceModel.getFiles())) {
            throw new AWSDataAccessException(ErrorMessage.FileNotBeNull);
        }
        if (vehicleServiceModel.getRemark() != null && vehicleServiceModel.getRemark().length() > 1000) {
            throw new AWSDataAccessException(ErrorMessage.RemarkTooLong);
        }
    }
}
