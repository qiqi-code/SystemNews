package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.org.model.DepartmentModel;
import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.druid.util.StringUtils;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.command.DriverCommand;
import com.zemic.zos.news.management.dao.DriverDao;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import com.zemic.zos.news.management.dao.VehicleApplicationDao;
import com.zemic.zos.news.management.dao.VehicleDao;
import com.zemic.zos.news.management.model.DriverModel;
import com.zemic.zos.news.management.vo.DriverDropDownVo;
import com.zemic.zos.news.management.vo.DriverVo;
import com.zemic.zos.news.management.vo.PageVo;
import org.springframework.beans.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class DriverService {
    DriverDao driverDao;
    VehicleApplicationDao vehicleApplicationDao;
    VehicleDao vehicleDao;
    UserContext userContext;

    public DriverService(UserContext userContext) {
        this.userContext = userContext;
        this.driverDao = new DriverDao();
        this.vehicleApplicationDao = new VehicleApplicationDao();
        this.vehicleDao = new VehicleDao();

    }

    public void create(DriverCommand driverCommand) {
        DriverModel driverModel = new DriverModel();
        BeanUtils.copyProperties(driverCommand, driverModel);
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(driverCommand, conn);
            SDK.getBOAPI().createDataBO(DriverModel.DATABASE_ENTITY, getDriverBO(driverModel), userContext, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    private BO getDriverBO(DriverModel driverModel) {
        BO rowData = new BO();
        rowData.set(DriverModel.FIELD_ID, UUIDGener.getUUID());
        rowData.set(DriverModel.FIELD_CREATOR, driverModel.getCreator());
        rowData.set(DriverModel.FIELD_NAME, driverModel.getName());
        rowData.set(DriverModel.FIELD_CODE, driverModel.getCode());
        rowData.set(DriverModel.FIELD_DEPARTMENT, driverModel.getDepartment());
        rowData.set(DriverModel.FIELD_LICENSETYPE, driverModel.getLicenseType());
        rowData.set(DriverModel.FIELD_GETTIME, driverModel.getGetTime());
        rowData.set(DriverModel.FIELD_REMARK, driverModel.getRemark());
        rowData.set(DriverModel.FIELD_CONTACTPHONE, driverModel.getContactPhone());
        return rowData;
    }

    public void update(DriverCommand driverCommand) {
        DriverModel driverModel = driverDao.queryById(driverCommand.getId());
        if (driverModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        driverModel.setGetTime(driverCommand.getGetTime());
        driverModel.setLicenseType(driverCommand.getLicenseType());
        driverModel.setRemark(driverCommand.getRemark());
        driverModel.setUpdateDate(time);
        driverModel.setUpdateUser(userContext.getUID());
        driverModel.setContactPhone(driverCommand.getContactPhone());
        driverDao.update(driverModel);
    }

    public void deleteDriver(String id) {
        DriverModel driverModel = driverDao.queryById(id);
        if (driverModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        UserModel userModel = SDK.getORGAPI().getUser(driverModel.getCode());
        if (userModel == null) {
            SDK.getBOAPI().remove(DriverModel.DATABASE_ENTITY, id);
            return;
        }
        int vehicleApplicationModel = vehicleApplicationDao.queryDriverCount(userModel.getUniqueId());
        if (vehicleApplicationModel > 0) {
            throw new AWSDataAccessException(ErrorMessage.DriverExistApplication);
        }
        int vehicleDriverCount = vehicleDao.queryVehicleDriverCount(driverModel.getId());
        if (vehicleDriverCount > 0) {
            throw new AWSDataAccessException(ErrorMessage.DriverExistVehicle);
        }
        SDK.getBOAPI().remove(DriverModel.DATABASE_ENTITY, id);
    }


    public List<DriverDropDownVo> queryDriverDropdown() {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        List<DriverModel> drivers = driverDao.queryAllDrivers(authorizedOrganizations);
        return drivers.stream().map(x -> {
            DriverDropDownVo driverModel = new DriverDropDownVo(x.getId(), x.getName(), x.getGetTime(), x.getContactPhone());
            if(Strings.isBlank(x.getContactPhone())){
                UserModel userModel = SDK.getORGAPI().getUser(x.getCode());
                if(userModel != null){
                    driverModel.setMobile(userModel.getMobile());
                }
            }
            return driverModel;
        }).collect(Collectors.toList());
    }
    public PageVo<DriverModel> queryDriverByPage(String currentPage, String pageSize, String search) {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        List<DriverModel> drivers = driverDao.queryDriverByPage(startNum, endNum, authorizedOrganizations, search);
        for (DriverModel driver : drivers) {
            DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(driver.getDepartment());
            if (departmentModel != null) {
                driver.setDepartment(departmentModel.getName());
            }
        }
        int total = driverDao.queryDriverCount(authorizedOrganizations, search);
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), total, drivers);
    }

    public DriverVo queryDriverById(String id) {
        DriverModel driverModel = driverDao.queryById(id);
        if (driverModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        DriverVo driverVo = new DriverVo();
        BeanUtils.copyProperties(driverModel, driverVo);
        CommonService commonService = new CommonService();
        driverVo.setCreatorName(commonService.getUserName(driverVo.getCreator()));
        driverVo.setDepartmentName(commonService.getDepartmentName(driverVo.getDepartment()));
        driverVo.setNo(commonService.getUserNo(driverModel.getCode()));
        return driverVo;
    }

    private void validate(DriverCommand driverCommand, Connection connection) {
        List<Object> param = new ArrayList<>();
        StringBuilder whereClause = new StringBuilder();

        if (StringUtils.isEmpty(driverCommand.getName())) {
            throw new AWSDataAccessException(ErrorMessage.DriverNameNotBeNULL);
        }
        if (StringUtils.isEmpty(driverCommand.getLicenseType())) {
            throw new AWSDataAccessException(ErrorMessage.DriverLicenseTypeNotBeNull);
        }
        if (driverCommand.getGetTime() == null) {
            throw new AWSDataAccessException(ErrorMessage.DriverGetTimeNotBeNull);
        }
        if (StringUtils.isEmpty(driverCommand.getContactPhone())) {
            throw new AWSDataAccessException(ErrorMessage.DriverPhoneNotBeNull);
        }
        whereClause.append("CODE = ? ");
        param.add(driverCommand.getCode());
        if (!StringUtils.isEmpty(driverCommand.getId())) {
            whereClause.append("AND ID <> ? ");
            param.add(driverCommand.getId());
        }
        List<String> drivers = driverDao.queryIdListBy(connection, whereClause.toString(), param.toArray());
        if (!CollectionUtils.isEmpty(drivers)) {
            throw new AWSDataAccessException(ErrorMessage.DriverIsExist);
        }
    }

}
