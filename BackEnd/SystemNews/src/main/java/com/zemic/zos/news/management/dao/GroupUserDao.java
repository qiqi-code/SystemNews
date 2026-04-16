package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.GroupUserModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GroupUserDao extends DaoObject<GroupUserModel> {
    @Override
    public int insert(GroupUserModel groupUserModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return GroupUserModel.DATABASE_ENTITY;
    }

    @Override
    public int update(GroupUserModel model) throws AWSDataAccessException {
        HashMap<String, Object> paramsMap = new HashMap<>();
        paramsMap.put(GroupUserModel.FIELD_GROUPID, model.getGroupId());
        paramsMap.put(GroupUserModel.FIELD_USERID, model.getUserId());
        paramsMap.put(GroupUserModel.FIELD_DEPARTMENTID, model.getDepartmentId());
        paramsMap.put(GroupUserModel.FIELD_ORGANIZEID, model.getOrganizeId());
        paramsMap.put(GroupUserModel.FIELD_ISDELETE, model.getIsDelete());
        paramsMap.put(GroupUserModel.FIELD_UPDATEDATE, model.getUpdateDate());
        paramsMap.put(GroupUserModel.FIELD_UPDATEUSER, model.getUpdateUser());
        return super.update(model.getId(), paramsMap);
    }

    @Override
    public RowMapper<GroupUserModel> rowMapper() {
        return null;
    }

    public List<GroupUserModel> queryByGroupId(String groupId) {
        if (StringUtils.isEmpty(groupId)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM " + GroupUserModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 AND GROUPID = ? ");
        List<GroupUserModel> list = DBSql.query(sql.toString(), new GroupUserModelMapper(), groupId);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list;
    }

    public List<GroupUserModel> queryByGroupId(List<String> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM " + GroupUserModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ");
        String where = SystemNewsConstant.getByColumnInSql("GROUPID", groupIds);
        sql.append(where);
        List<Object> params = new ArrayList<>(groupIds);
        List<GroupUserModel> list = DBSql.query(sql.toString(), new GroupUserModelMapper(), params.toArray());
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list;
    }

    private static class GroupUserModelMapper implements RowMapper<GroupUserModel> {
        private GroupUserModelMapper() {
        }

        public GroupUserModel mapRow(ResultSet rs, int arg1) throws SQLException {
            GroupUserModel model = new GroupUserModel();
            model.setId(rs.getString(GroupUserModel.FIELD_ID));
            model.setGroupId(rs.getString(GroupUserModel.FIELD_GROUPID));
            model.setUserId(rs.getString(GroupUserModel.FIELD_USERID));
            model.setDepartmentId(rs.getString(GroupUserModel.FIELD_DEPARTMENTID));
            model.setOrganizeId(rs.getString(GroupUserModel.FIELD_ORGANIZEID));
            return model;
        }
    }

    public List<GroupUserModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + GroupUserModel.DATABASE_ENTITY;
        return DBSql.query(sql, new GroupUserModelMapper());
    }
}
