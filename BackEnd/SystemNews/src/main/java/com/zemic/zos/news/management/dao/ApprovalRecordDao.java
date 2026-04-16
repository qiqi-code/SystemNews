package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.zemic.zos.news.management.model.ApprovalRecordModel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ApprovalRecordDao extends DaoObject<ApprovalRecordModel> {
    @Override
    public int insert(ApprovalRecordModel approvalRecordModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(ApprovalRecordModel approvalRecordModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return ApprovalRecordModel.DATABASE_ENTITY;
    }

    public List<ApprovalRecordModel> queryByApplicationId( String applyId){
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT * FROM ").append(entityName())
                .append(" WHERE APPLICATIONID = ? ORDER BY CREATEDATE ASC");
        return DBSql.query(sql.toString(), new ApprovalRecordDao.ApprovalRecordModelMapper(), new Object[]{applyId});
    }


    @Override
    public RowMapper<ApprovalRecordModel> rowMapper() {
        return null;
    }

    private static class ApprovalRecordModelMapper implements RowMapper<ApprovalRecordModel> {
        private ApprovalRecordModelMapper() {
        }

        public ApprovalRecordModel mapRow(ResultSet rs, int arg1) throws SQLException {
            ApprovalRecordModel model = new ApprovalRecordModel();
            model.setId(rs.getString(ApprovalRecordModel.FIELD_ID));
            model.setApplicationId(rs.getString(ApprovalRecordModel.FIELD_APPLICATIONID));
            model.setApprovalUser(rs.getString(ApprovalRecordModel.FIELD_APPROVALUSER));
            model.setApprovalTime(rs.getTimestamp(ApprovalRecordModel.FIELD_APPROVALTIME));
            model.setApprovalResult(rs.getInt(ApprovalRecordModel.FIELD_APPROVALRESULT));
            model.setApprovalLevel(rs.getInt(ApprovalRecordModel.FIELD_APPROVALLEVEL));
            model.setApprovalRemark(rs.getString(ApprovalRecordModel.FIELD_APPROVALREMARK));
            return model;
        }
    }
}
