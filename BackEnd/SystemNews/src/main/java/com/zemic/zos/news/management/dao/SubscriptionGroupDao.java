package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.SubscriptionGroupModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SubscriptionGroupDao extends DaoObject<SubscriptionGroupModel> {

    public SubscriptionGroupModel queryById(String id) {
        if (StringUtils.isEmpty(id)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM " + SubscriptionGroupModel.DATABASE_ENTITY + " WHERE ID = ?");
        List<SubscriptionGroupModel> list = DBSql.query(sql.toString(), new SubscriptionGroupDao.SubscriptionGroupModelMapper(), id);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public int insert(SubscriptionGroupModel subscriptionModel) throws AWSDataAccessException {
        subscriptionModel.setId(UUIDGener.getUUID());
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(SubscriptionGroupModel.FIELD_ID, subscriptionModel.getId());
        paramsMap.put(SubscriptionGroupModel.FIELD_GROUPNAME, subscriptionModel.getGroupName());
        paramsMap.put(SubscriptionGroupModel.FIELD_SUBSCRIBERS, subscriptionModel.getSubscribers());
        paramsMap.put(SubscriptionGroupModel.FIELD_SUBSCRIPTIONACCOUNTS, subscriptionModel.getSubscriptionAccounts());
        paramsMap.put(SubscriptionGroupModel.FIELD_ISDELETE, 0);
        paramsMap.put(SubscriptionGroupModel.FIELD_CREATEDATE, subscriptionModel.getCreateDate());
        paramsMap.put(SubscriptionGroupModel.FIELD_CREATEUSER, subscriptionModel.getCreateUser());
        return DBSql.update(DBSql.getInsertStatement(SubscriptionGroupModel.DATABASE_ENTITY, paramsMap), paramsMap);
    }

    @Override
    public int update(SubscriptionGroupModel subscriptionModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(SubscriptionGroupModel.FIELD_ID, subscriptionModel.getId());
        paramsMap.put(SubscriptionGroupModel.FIELD_GROUPNAME, subscriptionModel.getGroupName());
        paramsMap.put(SubscriptionGroupModel.FIELD_SUBSCRIBERS, subscriptionModel.getSubscribers());
        paramsMap.put(SubscriptionGroupModel.FIELD_SUBSCRIPTIONACCOUNTS, subscriptionModel.getSubscriptionAccounts());
        paramsMap.put(SubscriptionGroupModel.FIELD_ISDELETE, subscriptionModel.getIsDelete());
        paramsMap.put(SubscriptionGroupModel.FIELD_UPDATEDATE, subscriptionModel.getUpdateDate());
        paramsMap.put(SubscriptionGroupModel.FIELD_UPDATEUSER, subscriptionModel.getUpdateUser());
        return super.update(subscriptionModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return SubscriptionGroupModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<SubscriptionGroupModel> rowMapper() {
        return null;
    }


    public List<SubscriptionGroupModel> queryAllSubscriptionGroups(List<String> orgIds) {
        StringBuffer sql = new StringBuffer();
        List<Object> params = new ArrayList<>(orgIds);
        String where = SystemNewsConstant.GetOrgFilterSql(orgIds);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE ISDELETE = 0 ").append(where).append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new SubscriptionGroupDao.SubscriptionGroupModelMapper(), params.toArray());
    }

    public List<SubscriptionGroupModel> querySubscriptionGroupsByIds(String groupIds) {
        StringBuffer sql = new StringBuffer();
        List<String> ids = Arrays.asList(groupIds.split(","));
        String where = SystemNewsConstant.getByIdsSql(ids);
        List<Object> params = new ArrayList<>(ids);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE ISDELETE = 0 ").append(where).append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new SubscriptionGroupModelMapper(), params.toArray());
    }

    private static class SubscriptionGroupModelMapper implements RowMapper<SubscriptionGroupModel> {
        private SubscriptionGroupModelMapper() {
        }

        public SubscriptionGroupModel mapRow(ResultSet rs, int arg1) throws SQLException {
            SubscriptionGroupModel model = new SubscriptionGroupModel();
            model.setId(rs.getString(SubscriptionGroupModel.FIELD_ID));
            model.setGroupName(rs.getString(SubscriptionGroupModel.FIELD_GROUPNAME));
            model.setSubscribers(rs.getString(SubscriptionGroupModel.FIELD_SUBSCRIBERS));
            model.setSubscriptionAccounts(rs.getString(SubscriptionGroupModel.FIELD_SUBSCRIPTIONACCOUNTS));
            return model;
        }
    }

    public List<SubscriptionGroupModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + SubscriptionGroupModel.DATABASE_ENTITY;
        return DBSql.query(sql, new SubscriptionGroupModelMapper());
    }
}
