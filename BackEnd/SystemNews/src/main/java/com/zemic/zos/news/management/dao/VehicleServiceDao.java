package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.VehicleServiceModel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VehicleServiceDao extends DaoObject<VehicleServiceModel> {
    @Override
    public int insert(VehicleServiceModel vehicleServiceModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(VehicleServiceModel vehicleServiceModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return VehicleServiceModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<VehicleServiceModel> rowMapper() {
        return new VehicleServiceDao.VehicleServiceModelMapper();
    }


    public List<VehicleServiceModel> queryVehicleServiceByPage(Integer startNum, Integer size, String userId, String vehicle, List<String> orgIds){
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(userId)) {
            where.append(" AND ADDUSER = ? ");
            params.add(userId);
        }
        if (!Strings.isBlank(vehicle)) {
            where.append(" AND VEHICLE = ? ");
            params.add(vehicle);
        }
        where.append(" ORDER BY CREATEDATE DESC ");
        where.append(" LIMIT ?,? ");
        params.add(startNum);
        params.add(size);
        sql.append("SELECT * FROM BO_EU_VM_VEHICLESERVICE WHERE STATUS = 1 ").append(where);
        return DBSql.query(sql.toString(), this.rowMapper(), params.toArray());
    }
    public Integer queryVehicleServiceCount(String userId, String vehicle, List<String> orgIds){
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(userId)) {
            where.append(" AND ADDUSER = ? ");
            params.add(userId);
        }
        if (!Strings.isBlank(vehicle)) {
            where.append(" AND VEHICLE = ? ");
            params.add(vehicle);
        }
        sql.append("SELECT COUNT(Id) FROM BO_EU_VM_VEHICLESERVICE WHERE STATUS = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }



    private static class VehicleServiceModelMapper implements RowMapper<VehicleServiceModel> {
        private VehicleServiceModelMapper() {
        }

        public VehicleServiceModel mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleServiceModel model = new VehicleServiceModel();
            model.setId(rs.getString(VehicleServiceModel.FIELD_ID));
            model.setOrgId(rs.getString(VehicleServiceModel.FIELD_ORGID));
            model.setCreateDate(rs.getTimestamp(VehicleServiceModel.FIELD_CREATEDATE));
            model.setCreateUser(rs.getString(VehicleServiceModel.FIELD_CREATEUSER));
            model.setUpdateDate(rs.getTimestamp(VehicleServiceModel.FIELD_UPDATEDATE));
            model.setUpdateUser(rs.getString(VehicleServiceModel.FIELD_UPDATEUSER));

            model.setVehicleServiceType(rs.getInt(VehicleServiceModel.FIELD_VEHICLESERVICETYPE));
            model.setVehicle(rs.getString(VehicleServiceModel.FIELD_VEHICLE));
            model.setAddUser(rs.getString(VehicleServiceModel.FIELD_ADDUSER));
            model.setRegistrationTime(rs.getTimestamp(VehicleServiceModel.FIELD_REGISTRATIONTIME));
            model.setFiles(rs.getString(VehicleServiceModel.FIELD_FILES));
            model.setLicensePlateNumber(rs.getString(VehicleServiceModel.FIELD_LICENSEPLATENUMBER));
            model.setRemark(rs.getString(VehicleServiceModel.FIELD_REMARK));

            model.setRepairProject(rs.getString(VehicleServiceModel.FIELD_REPAIRPROJECT));
            model.setRepairLocation(rs.getString(VehicleServiceModel.FIELD_REPAIRLOCATION));
            model.setRepairDate(rs.getTimestamp(VehicleServiceModel.FIELD_REPAIRDATE));
            model.setRepairCost(rs.getBigDecimal(VehicleServiceModel.FIELD_REPAIRCOST));

            model.setMaintenanceMileage(rs.getInt(VehicleServiceModel.FIELD_MAINTENANCEMILEAGE));
            model.setMaintenanceStartDate(rs.getTimestamp(VehicleServiceModel.FIELD_MAINTENANCESTARTDATE));
            model.setMaintenanceEndDate(rs.getTimestamp(VehicleServiceModel.FIELD_MAINTENANCEENDDATE));
            model.setMaintenanceCost(rs.getBigDecimal(VehicleServiceModel.FIELD_MAINTENANCECOST));

            model.setFuelForm(rs.getInt(VehicleServiceModel.FIELD_FUELFORM));
            model.setFuelNumber(rs.getInt(VehicleServiceModel.FIELD_FUELNUMBER));
            model.setFuelDate(rs.getTimestamp(VehicleServiceModel.FIELD_FUELDATE));
            model.setFuelCost(rs.getBigDecimal(VehicleServiceModel.FIELD_FUELCOST));

            model.setCostProject(rs.getString(VehicleServiceModel.FIELD_COSTPROJECT));
            model.setCostDate(rs.getTimestamp(VehicleServiceModel.FIELD_COSTDATE));
            model.setCostAmount(rs.getBigDecimal(VehicleServiceModel.FIELD_COSTAMOUNT));
            model.setStatus(rs.getBoolean(VehicleServiceModel.FIELD_STATUS));
            //对应DevDemoModel类中定义的所有属性
            return model;
        }
    }
}
