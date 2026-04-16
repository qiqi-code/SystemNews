package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.DriverModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DriverDao extends DaoObject<DriverModel> {


    public DriverModel queryById(String id) {
        if (StringUtils.isEmpty(id)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_DRIVER WHERE ID = ?");
        List<DriverModel> list = DBSql.query(sql.toString(), new DriverDao.DriverModelMapper(), new Object[]{id});
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public DriverModel queryByUid(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_DRIVER WHERE CODE = ?");
        List<DriverModel> list = DBSql.query(sql.toString(), new DriverDao.DriverModelMapper(), new Object[]{uid});
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public int insert(DriverModel driverModel) throws AWSDataAccessException {
        driverModel.setId(UUIDGener.getUUID());
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(DriverModel.FIELD_ID, driverModel.getId());
        paramsMap.put(DriverModel.FIELD_CREATOR, driverModel.getCreator());
        paramsMap.put(DriverModel.FIELD_NAME, driverModel.getName());
        paramsMap.put(DriverModel.FIELD_CODE, driverModel.getCode());
        paramsMap.put(DriverModel.FIELD_DEPARTMENT, driverModel.getDepartment());
        paramsMap.put(DriverModel.FIELD_LICENSETYPE, driverModel.getLicenseType());
        paramsMap.put(DriverModel.FIELD_GETTIME, driverModel.getGetTime());
        paramsMap.put(DriverModel.FIELD_REMARK, driverModel.getRemark());
        paramsMap.put(DriverModel.FIELD_CONTACTPHONE, driverModel.getContactPhone());
        //其他字段参考以上代码进行编写
        return DBSql.update(DBSql.getInsertStatement(DriverModel.DATABASE_ENTITY, paramsMap), paramsMap);
    }

    @Override
    public int update(DriverModel driverModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(DriverModel.FIELD_ID, driverModel.getId());
        paramsMap.put(DriverModel.FIELD_CREATOR, driverModel.getCreator());
        paramsMap.put(DriverModel.FIELD_NAME, driverModel.getName());
        paramsMap.put(DriverModel.FIELD_CODE, driverModel.getCode());
        paramsMap.put(DriverModel.FIELD_DEPARTMENT, driverModel.getDepartment());
        paramsMap.put(DriverModel.FIELD_LICENSETYPE, driverModel.getLicenseType());
        paramsMap.put(DriverModel.FIELD_GETTIME, driverModel.getGetTime());
        paramsMap.put(DriverModel.FIELD_REMARK, driverModel.getRemark());
        paramsMap.put(DriverModel.FIELD_UPDATEDATE, driverModel.getUpdateDate());
        paramsMap.put(DriverModel.FIELD_UPDATEUSER, driverModel.getUpdateUser());
        paramsMap.put(DriverModel.FIELD_CONTACTPHONE, driverModel.getContactPhone());

        return super.update(driverModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return DriverModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<DriverModel> rowMapper() {
        return null;
    }


    public List<DriverModel> queryAllDrivers(List<String> orgIds) {
        StringBuffer sql = new StringBuffer();
        String where = SystemNewsConstant.GetOrgFilterSql(orgIds);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE 1 = 1 ").append(where).append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new DriverDao.DriverModelMapper(), orgIds.toArray());
    }

    public List<DriverModel> queryDriverByPage(Integer startNum, Integer endNum, List<String> orgIds, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if(!Strings.isBlank(search)){
            where.append(" AND NAME LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        params.add(startNum);
        params.add(endNum);

        sql.append("SELECT * FROM (" + "SELECT * FROM BO_EU_DRIVER WHERE 1 = 1 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        return DBSql.query(sql.toString(), new DriverModelMapper(), params.toArray());
    }

    public int queryDriverCount(List<String> orgIds, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);

        if(!Strings.isBlank(search)){
            where.append(" AND NAME LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT COUNT(Id) FROM BO_EU_DRIVER WHERE 1 = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    private static class DriverModelMapper implements RowMapper<DriverModel> {
        private DriverModelMapper() {
        }

        public DriverModel mapRow(ResultSet rs, int arg1) throws SQLException {
            DriverModel model = new DriverModel();
            model.setId(rs.getString(DriverModel.FIELD_ID));
            model.setCreator(rs.getString(DriverModel.FIELD_CREATOR));
            model.setName(rs.getString(DriverModel.FIELD_NAME));
            model.setCode(rs.getString(DriverModel.FIELD_CODE));
            model.setDepartment(rs.getString(DriverModel.FIELD_DEPARTMENT));
            model.setLicenseType(rs.getString(DriverModel.FIELD_LICENSETYPE));
            model.setGetTime(rs.getTimestamp(DriverModel.FIELD_GETTIME));
            model.setRemark(rs.getString(DriverModel.FIELD_REMARK));
            model.setContactPhone(rs.getString(DriverModel.FIELD_CONTACTPHONE));
            return model;
        }
    }
}
