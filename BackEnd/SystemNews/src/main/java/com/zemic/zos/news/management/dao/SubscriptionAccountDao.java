package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.enums.Status;
import com.zemic.zos.news.management.model.SubscriptionAccountModel;
import com.zemic.zos.news.management.model.SubscriptionModel;
import com.zemic.zos.news.management.vo.SubscriptionStatVo;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubscriptionAccountDao extends DaoObject<SubscriptionAccountModel> {

    public SubscriptionAccountModel queryById(String id) {
        if (StringUtils.isEmpty(id)) {
            return null;
        }
        String sql = "SELECT * FROM " + SubscriptionAccountModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 AND ID = ?";
        List<SubscriptionAccountModel> list = DBSql.query(sql, new SubscriptionAccountDao.SubscriptionAccountModelMapper(), id);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public int insert(SubscriptionAccountModel subscriptionAccountModel) throws AWSDataAccessException {
        subscriptionAccountModel.setId(UUIDGener.getUUID());
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(SubscriptionAccountModel.FIELD_ID, subscriptionAccountModel.getId());
        paramsMap.put(SubscriptionAccountModel.FIELD_NAME, subscriptionAccountModel.getName());
        paramsMap.put(SubscriptionAccountModel.FIELD_DETAIL, subscriptionAccountModel.getDetail());
        paramsMap.put(SubscriptionAccountModel.FIELD_FILES, subscriptionAccountModel.getFiles());
        paramsMap.put(SubscriptionAccountModel.FIELD_CREATER, subscriptionAccountModel.getCreater());
        paramsMap.put(SubscriptionAccountModel.FIELD_CREATEDATETIME, subscriptionAccountModel.getCreateDatetime());
        paramsMap.put(SubscriptionAccountModel.FIELD_ISDELETE, Status.Active.getCode());
        paramsMap.put(SubscriptionAccountModel.FIELD_CREATEDATE, subscriptionAccountModel.getCreateDate());
        paramsMap.put(SubscriptionAccountModel.FIELD_CREATEUSER, subscriptionAccountModel.getCreateUser());
        return DBSql.update(DBSql.getInsertStatement(SubscriptionAccountModel.DATABASE_ENTITY, paramsMap), paramsMap);
    }

    @Override
    public int update(SubscriptionAccountModel subscriptionAccountModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(SubscriptionAccountModel.FIELD_ID, subscriptionAccountModel.getId());
        paramsMap.put(SubscriptionAccountModel.FIELD_NAME, subscriptionAccountModel.getName());
        paramsMap.put(SubscriptionAccountModel.FIELD_DETAIL, subscriptionAccountModel.getDetail());
        paramsMap.put(SubscriptionAccountModel.FIELD_FILES, subscriptionAccountModel.getFiles());
        paramsMap.put(SubscriptionAccountModel.FIELD_ISDELETE, subscriptionAccountModel.getIsDelete());
        paramsMap.put(SubscriptionAccountModel.FIELD_UPDATEDATE, subscriptionAccountModel.getUpdateDate());
        paramsMap.put(SubscriptionAccountModel.FIELD_UPDATEUSER, subscriptionAccountModel.getUpdateUser());
        return super.update(subscriptionAccountModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return SubscriptionAccountModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<SubscriptionAccountModel> rowMapper() {
        return null;
    }


    public List<SubscriptionAccountModel> queryAllSubscriptionAccounts(List<String> orgIds) {
        StringBuffer sql = new StringBuffer();
        String where = SystemNewsConstant.GetOrgFilterSql(orgIds);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE ISDELETE = 0 ").append(where).append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new SubscriptionAccountDao.SubscriptionAccountModelMapper(), orgIds.toArray());
    }

    public List<SubscriptionAccountModel> querySubscriptionAccountByPage(Integer startNum, Integer endNum, List<String> orgIds, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(search)) {
            where.append(" AND NAME LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        params.add(startNum);
        params.add(endNum);

        sql.append("SELECT * FROM (" + "SELECT * FROM " + SubscriptionAccountModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        return DBSql.query(sql.toString(), new SubscriptionAccountModelMapper(), params.toArray());
    }

    public int querySubscriptionAccountCount(List<String> orgIds, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);

        if (!Strings.isBlank(search)) {
            where.append(" AND NAME LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT COUNT(Id) FROM " + SubscriptionAccountModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    private static class SubscriptionAccountModelMapper implements RowMapper<SubscriptionAccountModel> {
        private SubscriptionAccountModelMapper() {
        }

        public SubscriptionAccountModel mapRow(ResultSet rs, int arg1) throws SQLException {
            SubscriptionAccountModel model = new SubscriptionAccountModel();
            model.setId(rs.getString(SubscriptionAccountModel.FIELD_ID));
            model.setName(rs.getString(SubscriptionAccountModel.FIELD_NAME));
            model.setDetail(rs.getString(SubscriptionAccountModel.FIELD_DETAIL));
            model.setFiles(rs.getString(SubscriptionAccountModel.FIELD_FILES));
            model.setCreater(rs.getString(SubscriptionAccountModel.FIELD_CREATER));
            model.setCreateDatetime(rs.getString(SubscriptionAccountModel.FIELD_CREATEDATETIME));
            return model;
        }
    }


    public List<SubscriptionStatVo> queryStatList(List<String> orgIds, String search, String statDate) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds).replace("ORGID", "SUA.ORGID"));
        List<Object> params = new ArrayList<>();
        String where2 = "";
        if (!Strings.isBlank(statDate)) {
            statDate = statDate + "-01 00:00:00";
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime statStartDate = LocalDateTime.parse(statDate, formatter);
            LocalDateTime statEndDate = statStartDate.plusMonths(1).minusSeconds(1);
            where2 = " AND (SU.UNSUBSCRIBEAPPLYTIME BETWEEN ? AND ? OR SU.SUBSCRIBETIME BETWEEN ? AND ? ) ";
            params.add(statStartDate.toString());
            params.add(statEndDate.toString());
            params.add(statStartDate.toString());
            params.add(statEndDate.toString());
        }
        params.addAll(orgIds);
        if (!Strings.isBlank(search)) {
            where.append(" AND SUA.NAME LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT SUA.ID, SUA.NAME, SU.USERID, SU.STATUS FROM BO_EU_SYSSUBSCRIPTIONACCOUNT SUA" +
                " LEFT JOIN BO_EU_SYSSUBSCRIPTION AS SU ON SU.ACCOUNTID = SUA.ID AND SU.ISDELETE = 0 ")
                .append(where2)
                .append(" WHERE SUA.ISDELETE = 0 ")
                .append(where)
                .append(" ORDER BY SUA.CREATEDATE DESC");
        System.out.println("sql --------------" + sql);
        return DBSql.query(sql.toString(), new SubscriptionStatVoMapper(), params.toArray());
    }

    private static class SubscriptionStatVoMapper implements RowMapper<SubscriptionStatVo> {
        private SubscriptionStatVoMapper() {
        }

        public SubscriptionStatVo mapRow(ResultSet rs, int arg1) throws SQLException {
            SubscriptionStatVo vo = new SubscriptionStatVo();
            vo.setId(rs.getString(SubscriptionAccountModel.FIELD_ID));
            vo.setName(rs.getString(SubscriptionAccountModel.FIELD_NAME));
            vo.setUserId(rs.getString(SubscriptionModel.FIELD_USERID));
            vo.setStatus(rs.getInt(SubscriptionModel.FIELD_STATUS));
            return vo;
        }
    }

    public List<SubscriptionAccountModel> querySubscriptionByIds(List<String> ids) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>(ids);
        sql.append("SELECT * FROM " + SubscriptionAccountModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ")
                .append(SystemNewsConstant.getByColumnInSql("ID", ids));
        return DBSql.query(sql.toString(), new SubscriptionAccountModelMapper(), params.toArray());
    }

    public List<SubscriptionAccountModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + SubscriptionAccountModel.DATABASE_ENTITY;
        return DBSql.query(sql, new SubscriptionAccountModelMapper());
    }
}
