package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.org.model.DepartmentModel;
import com.actionsoft.bpms.org.model.UserMapModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.zemic.zos.news.management.model.SystemPermissionModel;
import com.zemic.zos.news.management.model.VehicleModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SystemPermissionDao extends DaoObject<SystemPermissionModel> {
    @Override
    public int insert(SystemPermissionModel systemPermissionModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(SystemPermissionModel systemPermissionModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return SystemPermissionModel.DATABASE_ENTITY;
    }

    public SystemPermissionModel queryByOrgId(String orgId){
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT * FROM BO_EU_VM_SYSTEMPERMISSION WHERE ORIGINALORGANIZATION = ? LIMIT 1 ");
        List<SystemPermissionModel> results = DBSql.query(sql.toString(), this.rowMapper(), orgId);
        if(CollectionUtils.isEmpty(results)){
            return null;
        }
        return results.get(0);
    }
    public List<String> queryAuthorizeOrgStrByOrgId(String orgId, UserContext userContext){
        StringBuffer sql = new StringBuffer();
        List<String> resultOrgIds = new ArrayList<>();
        resultOrgIds.add(userContext.getCompanyModel().getId());
        sql.append("SELECT * FROM BO_EU_VM_SYSTEMPERMISSION WHERE ORIGINALORGANIZATION = ? LIMIT 1 ");
        List<SystemPermissionModel> results = DBSql.query(sql.toString(), this.rowMapper(), orgId);
        List<UserMapModel> userMaps = SDK.getORGAPI().getUserMaps(userContext.getUID());
        if(CollectionUtils.isNotEmpty(userMaps)){
            for (UserMapModel userMap : userMaps) {
                DepartmentModel departmentById = SDK.getORGAPI().getDepartmentById(userMap.getDepartmentId());
                resultOrgIds.add(departmentById.getCompanyId());
            }
        }
        if(CollectionUtils.isNotEmpty(results)){
            resultOrgIds.addAll(Arrays.stream(results.get(0).getAuthorizedOrganization().split(",")).collect(Collectors.toList()));
        }
        return resultOrgIds.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public RowMapper<SystemPermissionModel> rowMapper() {
        return new SystemPermissionDao.SystemPermissionModelMapper();
    }
    private static class SystemPermissionModelMapper implements RowMapper<SystemPermissionModel> {
        private SystemPermissionModelMapper() {
        }

        public SystemPermissionModel mapRow(ResultSet rs, int arg1) throws SQLException {
            SystemPermissionModel model = new SystemPermissionModel();
            model.setId(rs.getString(VehicleModel.FIELD_ID));
            model.setCreateDate(rs.getTimestamp(VehicleModel.FIELD_CREATEDATE));
            model.setOriginalOrganization(rs.getString(SystemPermissionModel.FIELD_ORIGINALORGANIZATION));
            model.setAuthorizedOrganization(rs.getString(SystemPermissionModel.FIELD_AUTHORIZEDORIGANIAZTION));
            //对应DevDemoModel类中定义的所有属性
            return model;
        }
    }
}
