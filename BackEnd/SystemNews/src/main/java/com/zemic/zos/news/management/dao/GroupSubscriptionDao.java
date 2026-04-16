package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.GroupSubscriptionModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GroupSubscriptionDao extends DaoObject<GroupSubscriptionModel> {
    @Override
    public int insert(GroupSubscriptionModel model) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(GroupSubscriptionModel model) throws AWSDataAccessException {
        HashMap<String, Object> paramsMap = new HashMap<>();
        paramsMap.put(GroupSubscriptionModel.FIELD_GROUPID, model.getGroupId());
        paramsMap.put(GroupSubscriptionModel.FIELD_SUBSCRIPTIONID, model.getSubscriptionId());
        paramsMap.put(GroupSubscriptionModel.FIELD_ISDELETE, model.getIsDelete());
        paramsMap.put(GroupSubscriptionModel.FIELD_UPDATEDATE, model.getUpdateDate());
        paramsMap.put(GroupSubscriptionModel.FIELD_UPDATEUSER, model.getUpdateUser());
        return super.update(model.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return GroupSubscriptionModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<GroupSubscriptionModel> rowMapper() {
        return null;
    }

    public List<GroupSubscriptionModel> queryByGroupId(String groupId) {
        if (StringUtils.isEmpty(groupId)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM " + GroupSubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 AND GROUPID = ? ");
        List<GroupSubscriptionModel> list = DBSql.query(sql.toString(), new GroupSubscriptionModelMapper(), groupId);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list;
    }

    public List<GroupSubscriptionModel> queryByGroupId(List<String> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM " + GroupSubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ");
        String where = SystemNewsConstant.getByColumnInSql("GROUPID", groupIds);
        sql.append(where);
        List<Object> params = new ArrayList<>(groupIds);
        List<GroupSubscriptionModel> list = DBSql.query(sql.toString(), new GroupSubscriptionModelMapper(), params.toArray());
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list;
    }

    public List<GroupSubscriptionModel> queryAllModel(List<String> orgIds) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        sql.append("SELECT * FROM " + GroupSubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ");
        sql.append(where);
        return DBSql.query(sql.toString(), new GroupSubscriptionModelMapper(), params.toArray());
    }

    public List<GroupSubscriptionModel> queryBySubAccountId(String subAccountId) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();
        sql.append("SELECT * FROM " + GroupSubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 AND SUBSCRIPTIONID = ? ");
        params.add(subAccountId);
        return DBSql.query(sql.toString(), new GroupSubscriptionModelMapper(), params.toArray());
    }


    private static class GroupSubscriptionModelMapper implements RowMapper<GroupSubscriptionModel> {
        private GroupSubscriptionModelMapper() {
        }

        public GroupSubscriptionModel mapRow(ResultSet rs, int arg1) throws SQLException {
            GroupSubscriptionModel model = new GroupSubscriptionModel();
            model.setId(rs.getString(GroupSubscriptionModel.FIELD_ID));
            model.setGroupId(rs.getString(GroupSubscriptionModel.FIELD_GROUPID));
            model.setSubscriptionId(rs.getString(GroupSubscriptionModel.FIELD_SUBSCRIPTIONID));
            return model;
        }
    }

    public List<GroupSubscriptionModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + GroupSubscriptionModel.DATABASE_ENTITY;
        return DBSql.query(sql, new GroupSubscriptionModelMapper());
    }
}
