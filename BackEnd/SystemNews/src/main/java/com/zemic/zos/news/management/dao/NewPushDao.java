package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.NewPushModel;
import lombok.Data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Data
public class NewPushDao extends DaoObject<NewPushModel> {
    @Override
    public int insert(NewPushModel newPushModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(NewPushModel model) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(NewPushModel.FIELD_NEWID, model.getNewId());
        paramsMap.put(NewPushModel.FIELD_RECEIVER, model.getReceiver());
        paramsMap.put(NewPushModel.FIELD_ISDELETE, model.getIsDelete());
        paramsMap.put(NewPushModel.FIELD_UPDATEUSER, model.getUpdateUser());
        paramsMap.put(NewPushModel.FIELD_UPDATEDATE, model.getUpdateDate());
        return super.update(model.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return NewPushModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<NewPushModel> rowMapper() {
        return null;
    }

    public List<NewPushModel> queryNewPushByNewId(String newId) {
        StringBuffer sql = new StringBuffer();
        List<String> ids = Arrays.asList(newId.split(","));
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE ISDELETE = 0 AND NEWID = ? ").append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new NewPushModelMapper(), newId);
    }

    public List<NewPushModel> queryNewPushByNewId(List<String> newIds) {
        if (newIds.isEmpty()) {
            return null;
        }
        StringBuffer sql = new StringBuffer();
        String where = SystemNewsConstant.getByColumnInSql("NEWID", newIds);
        List<Object> params = new ArrayList<>(newIds);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE ISDELETE = 0 ").append(where).append(" ORDER BY CREATEDATE DESC ");
        return DBSql.query(sql.toString(), new NewPushModelMapper(), params.toArray());
    }

    private static class NewPushModelMapper implements RowMapper<NewPushModel> {
        private NewPushModelMapper() {
        }

        public NewPushModel mapRow(ResultSet rs, int arg1) throws SQLException {
            NewPushModel model = new NewPushModel();
            model.setId(rs.getString(NewPushModel.FIELD_ID));
            model.setNewId(rs.getString(NewPushModel.FIELD_NEWID));
            model.setReceiver(rs.getString(NewPushModel.FIELD_RECEIVER));
            return model;
        }
    }

    public List<NewPushModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + NewPushModel.DATABASE_ENTITY;
        return DBSql.query(sql, new NewPushModelMapper());
    }
}
