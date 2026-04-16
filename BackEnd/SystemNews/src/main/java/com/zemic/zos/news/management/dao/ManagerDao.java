package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.ManagerModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManagerDao extends DaoObject<ManagerModel> {
    @Override
    public int insert(ManagerModel managerModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(ManagerModel managerModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(ManagerModel.FIELD_ISDELETE, managerModel.getIsDelete());
        paramsMap.put(ManagerModel.FIELD_UPDATEUSER, managerModel.getUpdateUser());
        paramsMap.put(ManagerModel.FIELD_UPDATEDATE, managerModel.getUpdateDate());
        return super.update(managerModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return ManagerModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<ManagerModel> rowMapper() {
        return null;
    }

    public ManagerModel queryById(String id) {
        List<ManagerModel> list = DBSql.query("SELECT * FROM BO_EU_SYSMANAGER WHERE ISDELETE = 0 AND ID = ? ", new ManagerDao.ManagerModelMapper(), id);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public List<ManagerModel> queryManagerList(List<String> orgIds) {
        StringBuffer sql = new StringBuffer();
        String where = SystemNewsConstant.GetOrgFilterSql(orgIds);
        sql.append("SELECT * FROM BO_EU_SYSMANAGER WHERE ISDELETE = 0 ").append(where).append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new ManagerDao.ManagerModelMapper(), orgIds.toArray());
    }

    private static class ManagerModelMapper implements RowMapper<ManagerModel> {
        private ManagerModelMapper() {
        }

        public ManagerModel mapRow(ResultSet rs, int arg1) throws SQLException {
            ManagerModel model = new ManagerModel();
            model.setId(rs.getString(ManagerModel.FIELD_ID));
            model.setCreateDate(rs.getTimestamp(ManagerModel.FIELD_CREATEDATE));
            model.setManager(rs.getString(ManagerModel.FIELD_MANAGER));
            return model;
        }
    }
}
