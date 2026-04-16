package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.command.PersonalSubscribeCommand;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.enums.SubscriptionStatus;
import com.zemic.zos.news.management.model.SubscriptionModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubscriptionDao extends DaoObject<SubscriptionModel> {

    public SubscriptionModel queryById(String id) {
        if (StringUtils.isEmpty(id)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM " + SubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 AND ID = ?");
        List<SubscriptionModel> list = DBSql.query(sql.toString(), new SubscriptionDao.SubscriptionModelMapper(), new Object[]{id});
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public int insert(SubscriptionModel subscriptionModel) throws AWSDataAccessException {
        subscriptionModel.setId(UUIDGener.getUUID());
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(SubscriptionModel.FIELD_ID, subscriptionModel.getId());
        paramsMap.put(SubscriptionModel.FIELD_ACCOUNTID, subscriptionModel.getAccountId());
        paramsMap.put(SubscriptionModel.FIELD_USERID, subscriptionModel.getUserId());
        paramsMap.put(SubscriptionModel.FIELD_SUBSCRIBEAPPLYTIME, subscriptionModel.getSubscribeApplyTime());
        paramsMap.put(SubscriptionModel.FIELD_STATUS, subscriptionModel.getStatus());
        paramsMap.put(SubscriptionModel.FIELD_ISDELETE, 0);
        paramsMap.put(SubscriptionModel.FIELD_CREATEDATE, subscriptionModel.getCreateDate());
        paramsMap.put(SubscriptionModel.FIELD_CREATEUSER, subscriptionModel.getCreateUser());
        return DBSql.update(DBSql.getInsertStatement(SubscriptionModel.DATABASE_ENTITY, paramsMap), paramsMap);
    }

    @Override
    public int update(SubscriptionModel subscriptionModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(SubscriptionModel.FIELD_ID, subscriptionModel.getId());
        paramsMap.put(SubscriptionModel.FIELD_ACCOUNTID, subscriptionModel.getAccountId());
        paramsMap.put(SubscriptionModel.FIELD_USERID, subscriptionModel.getUserId());
        paramsMap.put(SubscriptionModel.FIELD_SUBSCRIBEAPPLYTIME, subscriptionModel.getSubscribeApplyTime());
        paramsMap.put(SubscriptionModel.FIELD_SUBSCRIBETIME, subscriptionModel.getSubscribeTime());
        paramsMap.put(SubscriptionModel.FIELD_UNSUBSCRIBEAPPLYTIME, subscriptionModel.getUnSubscribeApplyTime());
        paramsMap.put(SubscriptionModel.FIELD_UNSUBSCRIBETIME, subscriptionModel.getUnSubscribeTime());
        paramsMap.put(SubscriptionModel.FIELD_STATUS, subscriptionModel.getStatus());
        paramsMap.put(SubscriptionModel.FIELD_ISDELETE, subscriptionModel.getIsDelete());
        paramsMap.put(SubscriptionModel.FIELD_UPDATEDATE, subscriptionModel.getUpdateDate());
        paramsMap.put(SubscriptionModel.FIELD_UPDATEUSER, subscriptionModel.getUpdateUser());
        paramsMap.put(SubscriptionModel.FIELD_APPROVALSTATUS, subscriptionModel.getApprovalStatus());
        paramsMap.put(SubscriptionModel.FIELD_APPROVALUSERID, subscriptionModel.getApprovalUserId());
        paramsMap.put(SubscriptionModel.FIELD_APPROVALTIME, subscriptionModel.getApprovalTime());
        return super.update(subscriptionModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return SubscriptionModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<SubscriptionModel> rowMapper() {
        return null;
    }


    public List<SubscriptionModel> queryAllSubscriptions(List<String> orgIds) {
        StringBuffer sql = new StringBuffer();
        String where = SystemNewsConstant.GetOrgFilterSql(orgIds);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE ISDELETE = 0  ").append(where).append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new SubscriptionDao.SubscriptionModelMapper(), orgIds.toArray());
    }

    public List<SubscriptionModel> querySubscriptionByPage(Integer startNum, Integer endNum, List<String> orgIds, Integer status) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND STATUS = ? ");
        params.add(status);
        params.add(startNum);
        params.add(endNum);
        sql.append("SELECT * FROM (" + "SELECT * FROM " + SubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        return DBSql.query(sql.toString(), new SubscriptionModelMapper(), params.toArray());
    }

    public int querySubscriptionCount(List<String> orgIds, Integer status) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND STATUS = ? ");
        params.add(status);
        sql.append("SELECT COUNT(Id) FROM " + SubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public List<SubscriptionModel> querySubscriptionByIds(List<String> ids, Integer status) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.getByIdsSql(ids));
        List<Object> params = new ArrayList<>(ids);
        if (status != null) {
            where.append(" AND STATUS = ? ");
            params.add(status);
        }
        sql.append("SELECT * FROM " + SubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0")
                .append(where);
        return DBSql.query(sql.toString(), new SubscriptionModelMapper(), params.toArray());
    }

    public SubscriptionModel querySubscriptionByAccountIdAndUserId(String accountId, String userId) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();
        if (!StringUtils.isEmpty(accountId)) {
            where.append(" AND ACCOUNTID = ? ");
            params.add(accountId);
        }
        where.append(" AND USERID = ? ");
        params.add(userId);
        sql.append("SELECT * FROM " + SubscriptionModel.DATABASE_ENTITY + " WHERE ISDELETE = 0 ")
                .append(where).append(" ORDER BY CREATEDATE DESC ");
        List<SubscriptionModel> list = DBSql.query(sql.toString(), new SubscriptionModelMapper(), params.toArray());
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public List<SubscriptionModel> queryPersonalSubscribe(List<String> orgIds, PersonalSubscribeCommand command, String userId) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND USERID = ? ");
        params.add(userId);
        if (command.getSubscriptionStatus() != null) {
            if (SubscriptionStatus.Subscription.getCode() == command.getSubscriptionStatus()) {
                where.append(" AND STATUS IN (1,2) ");
            } else if (SubscriptionStatus.NotSubscription.getCode() == command.getSubscriptionStatus()) {
                where.append(" AND STATUS IN (0,1,2) ");
            } else {
                where.append(" AND STATUS = ? ");
                params.add(command.getSubscriptionStatus());
            }
        }

        sql.append("SELECT * FROM BO_EU_SYSSUBSCRIPTION WHERE ISDELETE = 0 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC");
        return DBSql.query(sql.toString(), new SubscriptionModelMapper(), params.toArray());
    }

    public List<SubscriptionModel> queryBySubscriptionId(String subId) {
        String sql = "SELECT * FROM BO_EU_SYSSUBSCRIPTION WHERE ISDELETE = 0 AND ACCOUNTID = ? ";
        return DBSql.query(sql, new SubscriptionModelMapper(), subId);
    }

    private static class SubscriptionModelMapper implements RowMapper<SubscriptionModel> {
        private SubscriptionModelMapper() {
        }

        public SubscriptionModel mapRow(ResultSet rs, int arg1) throws SQLException {
            SubscriptionModel model = new SubscriptionModel();
            model.setId(rs.getString(SubscriptionModel.FIELD_ID));
            model.setAccountId(rs.getString(SubscriptionModel.FIELD_ACCOUNTID));
            model.setUserId(rs.getString(SubscriptionModel.FIELD_USERID));
            model.setSubscribeApplyTime(rs.getTimestamp(SubscriptionModel.FIELD_SUBSCRIBEAPPLYTIME));
            model.setSubscribeTime(rs.getTimestamp(SubscriptionModel.FIELD_SUBSCRIBETIME));
            model.setUnSubscribeApplyTime(rs.getTimestamp(SubscriptionModel.FIELD_UNSUBSCRIBEAPPLYTIME));
            model.setUnSubscribeTime(rs.getTimestamp(SubscriptionModel.FIELD_UNSUBSCRIBETIME));
            model.setStatus(rs.getInt(SubscriptionModel.FIELD_STATUS));
            return model;
        }
    }

    public List<SubscriptionModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + SubscriptionModel.DATABASE_ENTITY;
        return DBSql.query(sql, new SubscriptionModelMapper());
    }
}
