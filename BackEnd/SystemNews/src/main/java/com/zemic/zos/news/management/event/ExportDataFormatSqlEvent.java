package com.zemic.zos.news.management.event;

import com.actionsoft.bpms.dw.design.event.DataWindowFormatSQLEventInterface;
import com.actionsoft.bpms.dw.exec.component.DataView;
import com.actionsoft.bpms.server.UserContext;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

public class ExportDataFormatSqlEvent implements DataWindowFormatSQLEventInterface {
    @Override
    public String formatSQL(UserContext userContext, DataView dataView, String sql) {
        if ("admin".equals(userContext.getUID())) {
            return sql;
        }
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(),userContext);
        if (CollectionUtils.isEmpty(authorizedOrganizations)) {
            return sql;
        }
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSqlWithParam(authorizedOrganizations, "A"));
//        where.append(" AND A.APPLYUSER = '").append(userContext.getUniqueId()).append("'");
        sql = sql + where;
        return sql;
    }
}
