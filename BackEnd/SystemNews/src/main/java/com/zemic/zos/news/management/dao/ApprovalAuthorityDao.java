package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.ApprovalAuthorityModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class ApprovalAuthorityDao extends DaoObject<ApprovalAuthorityModel> {
    @Override
    public int insert(ApprovalAuthorityModel approvalAuthorityModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(ApprovalAuthorityModel approvalAuthorityModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return ApprovalAuthorityModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<ApprovalAuthorityModel> rowMapper() {
        return null;
    }

    public List<ApprovalAuthorityModel> queryByUser(List<String> orgIds, String userId, String approvalType) {
        StringBuffer sql = new StringBuffer();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);

        if(!Strings.isEmpty(userId)){
            where.append(" AND find_in_set(?, APPROVALUSER) ");
            params.add(userId);
        }
        where.append(" AND APPROVALTYPE = ? ");
        params.add(approvalType);

        where.append(" ORDER BY APPROVALLEVEL DESC ");
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE 1 = 1 ").append(where);
        List<ApprovalAuthorityModel> userAuthority = DBSql.query(sql.toString(), new ApprovalAuthorityModelMapper(),
                params.toArray());
        if(SystemNewsConstant.VehicleDispatch.equals(approvalType)){
            return userAuthority;
        }
        return distinct(userAuthority);
    }
    public List<ApprovalAuthorityModel> queryAll(List<String> orgIds) {
        StringBuffer sql = new StringBuffer();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND APPROVALTYPE = ? ");
        params.add(SystemNewsConstant.VehicleApproval);
        sql.append("SELECT * FROM ").append(entityName()).append(" WHERE 1 = 1 ")
                .append(where).append("ORDER BY APPROVALLEVEL ASC");
        List<ApprovalAuthorityModel> userAuthority = DBSql.query(sql.toString(), new ApprovalAuthorityModelMapper(), params.toArray());
        return distinct(userAuthority);
    }

    /**
     * 处理一个人多行记录， 配置多个单位部门
     * @param userLevels userLevels
     * @return ApprovalAuthorityModel
     */
    private List<ApprovalAuthorityModel> distinct(List<ApprovalAuthorityModel> userLevels){
        List<ApprovalAuthorityModel> userAuthorityDistinct = new ArrayList<>();

        for (ApprovalAuthorityModel approvalAuthorityModel : userLevels) {
            Optional<ApprovalAuthorityModel> first = userAuthorityDistinct.stream()
                    .filter(x -> Objects.equals(x.getApprovalLevel(), approvalAuthorityModel.getApprovalLevel()) && Objects.equals(x.getApprovalUser(), approvalAuthorityModel.getApprovalUser())).findFirst();
            if(first.isPresent()){
                List<String> department = Strings.isNotEmpty(first.get().getDepartment()) ? new ArrayList<>(Arrays.asList(first.get().getDepartment().split(","))) : new ArrayList<>();
                //Arrays.asList 后的数组List 不能直接add  remove 操作
                List<String> departmentNew = Strings.isNotEmpty(approvalAuthorityModel.getDepartment()) ? new ArrayList<>(Arrays.asList(approvalAuthorityModel.getDepartment().split(","))) : new ArrayList<>();
                if(CollectionUtils.isNotEmpty(department)){
                    departmentNew.addAll(department);
                }
                first.get().setDepartment(departmentNew.stream().distinct().collect(Collectors.joining(",")));
            }else{
                userAuthorityDistinct.add(approvalAuthorityModel);
            }
        }
        userAuthorityDistinct.sort(Comparator.comparing(ApprovalAuthorityModel::getApprovalLevel));
        return userAuthorityDistinct;
    }
    private static class ApprovalAuthorityModelMapper implements RowMapper<ApprovalAuthorityModel> {
        private ApprovalAuthorityModelMapper() {
        }

        public ApprovalAuthorityModel mapRow(ResultSet rs, int arg1) throws SQLException {
            ApprovalAuthorityModel model = new ApprovalAuthorityModel();
            model.setId(rs.getString(ApprovalAuthorityModel.FIELD_ID));
            model.setApprovalUser(rs.getString(ApprovalAuthorityModel.FIELD_APPROVALUSER));
            model.setApprovalType(rs.getString(ApprovalAuthorityModel.FIELD_APPROVALTYPE));
            model.setApprovalLevel(rs.getInt(ApprovalAuthorityModel.FIELD_APPROVALLEVEL));
            model.setDepartment(rs.getString(ApprovalAuthorityModel.FIELD_DEPARTMENT));
            //对应DevDemoModel类中定义的所有属性
            return model;
        }
    }

}
