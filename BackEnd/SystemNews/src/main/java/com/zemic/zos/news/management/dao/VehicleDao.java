package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.enums.VehicleSource;
import com.zemic.zos.news.management.model.VehicleModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VehicleDao extends DaoObject<VehicleModel> {
    @Override
    public int insert(VehicleModel vehicleModel) throws AWSDataAccessException {
        vehicleModel.setId(UUIDGener.getUUID());
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(VehicleModel.FIELD_ID, vehicleModel.getId());
        paramsMap.put(VehicleModel.FIELD_CREATOR, vehicleModel.getCreator());
        paramsMap.put(VehicleModel.FIELD_LICENSEPLATENUMBER, vehicleModel.getLicensePlateNumber());
        paramsMap.put(VehicleModel.FIELD_MILEAGE, vehicleModel.getMileage());
        paramsMap.put(VehicleModel.FIELD_FUELTYPE, vehicleModel.getFuelType());
        paramsMap.put(VehicleModel.FIELD_FUELGRADE, vehicleModel.getFuelGrade());
        paramsMap.put(VehicleModel.FIELD_DEPARTMENT, vehicleModel.getDepartment());
        paramsMap.put(VehicleModel.FIELD_DRIVER, vehicleModel.getDriver());
        paramsMap.put(VehicleModel.FIELD_REMARK, vehicleModel.getRemark());
        paramsMap.put(VehicleModel.FIELD_BRAND, vehicleModel.getBrand());
        paramsMap.put(VehicleModel.FIELD_VEHICLETYPE, vehicleModel.getVehicleType());
        paramsMap.put(VehicleModel.FIELD_PASSENGERCAPACITY, vehicleModel.getPassengerCapacity());
        paramsMap.put(VehicleModel.FIELD_ENABLED, vehicleModel.getEnabled());
        //其他字段参考以上代码进行编写
        return DBSql.update(DBSql.getInsertStatement(VehicleModel.DATABASE_ENTITY, paramsMap), paramsMap);
    }

    @Override
    public int update(VehicleModel vehicleModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(VehicleModel.FIELD_LICENSEPLATENUMBER, vehicleModel.getLicensePlateNumber());
        paramsMap.put(VehicleModel.FIELD_MILEAGE, vehicleModel.getMileage());
        paramsMap.put(VehicleModel.FIELD_FUELTYPE, vehicleModel.getFuelType());
        paramsMap.put(VehicleModel.FIELD_FUELGRADE, vehicleModel.getFuelGrade());
        paramsMap.put(VehicleModel.FIELD_DEPARTMENT, vehicleModel.getDepartment());
        paramsMap.put(VehicleModel.FIELD_DRIVER, vehicleModel.getDriver());
        paramsMap.put(VehicleModel.FIELD_REMARK, vehicleModel.getRemark());
        paramsMap.put(VehicleModel.FIELD_BRAND, vehicleModel.getBrand());
        paramsMap.put(VehicleModel.FIELD_FILES, vehicleModel.getFiles());
        paramsMap.put(VehicleModel.FIELD_UPDATEDATE, vehicleModel.getUpdateDate());
        paramsMap.put(VehicleModel.FIELD_UPDATEUSER, vehicleModel.getUpdateUser());
        paramsMap.put(VehicleModel.FIELD_VEHICLETYPE, vehicleModel.getVehicleType());
        paramsMap.put(VehicleModel.FIELD_PASSENGERCAPACITY, vehicleModel.getPassengerCapacity());
        paramsMap.put(VehicleModel.FIELD_ENABLED, vehicleModel.getEnabled());
        paramsMap.put(VehicleModel.FIELD_VEHICLESOURCE, vehicleModel.getVehicleSource());
        return super.update(vehicleModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return VehicleModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<VehicleModel> rowMapper() {
        return null;
    }

    public VehicleModel queryById(String id) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_VEHICLE WHERE ID = ?");
        List<VehicleModel> list = DBSql.query(sql.toString(), new VehicleDao.VehicleModelMapper(), new Object[]{id});
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public List<VehicleModel> queryAll(List<String> orgIds, VehicleSource vehicleSource) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (vehicleSource != null) {
            where.append(" AND VEHICLESOURCE = ? ");
            params.add(vehicleSource.getCode());
        }
        where.append(" AND ENABLED = 1 ");
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE 1 = 1 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new VehicleModelMapper(), params.toArray());
    }

    public List<VehicleModel> queryByPage(Integer startNum, Integer endNum, List<String> orgIds, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(search)) {
            where.append(" AND (BRAND LIKE ? OR LICENSEPLATENUMBER LIKE ?)");
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT * FROM (" + "SELECT * FROM BO_EU_VEHICLE WHERE 1 = 1 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        return DBSql.query(sql.toString(), new VehicleModelMapper(), params.toArray());
    }

    /**
     * 分页数量
     *
     * @return int
     */
    public int queryVehicleCount(List<String> orgIds, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(search)) {
            where.append(" AND (BRAND LIKE ? OR LICENSEPLATENUMBER LIKE ?)");
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT COUNT(Id) FROM BO_EU_VEHICLE WHERE 1 = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public int queryVehicleDriverCount(String userId) {
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT COUNT(Id) FROM BO_EU_VEHICLE WHERE DRIVER = ?");
        return DBSql.getInt(sql.toString(), new Object[]{userId});
    }

    private static class VehicleModelMapper implements RowMapper<VehicleModel> {
        private VehicleModelMapper() {
        }

        public VehicleModel mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleModel model = new VehicleModel();
            model.setId(rs.getString(VehicleModel.FIELD_ID));
            model.setCreateDate(rs.getTimestamp(VehicleModel.FIELD_CREATEDATE));
            model.setCreator(rs.getString(VehicleModel.FIELD_CREATOR));
            model.setLicensePlateNumber(rs.getString(VehicleModel.FIELD_LICENSEPLATENUMBER));
            model.setMileage(rs.getString(VehicleModel.FIELD_MILEAGE));
            model.setFuelType(rs.getString(VehicleModel.FIELD_FUELTYPE));
            model.setFuelGrade(rs.getString(VehicleModel.FIELD_FUELGRADE));
            model.setDepartment(rs.getString(VehicleModel.FIELD_DEPARTMENT));
            model.setDriver(rs.getString(VehicleModel.FIELD_DRIVER));
            model.setRemark(rs.getString(VehicleModel.FIELD_REMARK));
            model.setBrand(rs.getString(VehicleModel.FIELD_BRAND));
            model.setFiles(rs.getString(VehicleModel.FIELD_FILES));
            model.setVehicleType(rs.getInt(VehicleModel.FIELD_VEHICLETYPE));
            model.setPassengerCapacity(rs.getInt(VehicleModel.FIELD_PASSENGERCAPACITY));
            model.setEnabled(rs.getBoolean(VehicleModel.FIELD_ENABLED));
            model.setVehicleSource(rs.getInt(VehicleModel.FIELD_VEHICLESOURCE));
            //对应DevDemoModel类中定义的所有属性
            return model;
        }
    }
}
