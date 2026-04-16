package com.zemic.zos.news.management.constant;

import com.actionsoft.sdk.local.SDK;
import com.alibaba.fastjson.JSON;
import com.rometools.utils.Strings;
import org.apache.commons.collections4.CollectionUtils;

import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SystemNewsConstant {

    // testURL https://jzbpm.eavic.com/portal/aws/openpage?params={"cmd":"com.awspaas.user.apps.vehiclemanagement_home"}
//    http://10.10.66.42:3000/?type=vehicle-profile&id=46356835-63e5-4fb2-b869-93926b6ded85
    private SystemNewsConstant() {
    }

    public static final String APP_ID = "com.awspaas.user.apps.systemnews";
    public static final String APP_Name = "体系快讯";
    public static final String API_SERVER = "http://localhost:10056/portal/api";
    public static final String ACCESSKEY = "5c9d3b4a-2e8c-4f6b-9b4d-a2d7e3f5c6e9";
    public static final String SECRET = "f8b7c62e-1a5d-4dd3-8e2a-3b7fc9f4d1e2";

    public static final String DATABASE_ENTITY_SYSFUNCTION = "BO_EU_SYSFUNCTION";
    public static final String DATABASE_ENTITY_SYSROLE = "BO_EU_SYSROLE";
    public static final String DATABASE_ENTITY_SYSUSERROLE = "BO_EU_SYSUSERROLE";
    public static final String DATABASE_ENTITY_APPROVALAUTHORITY = "BO_EU_APPROVALAUTHORITY";
    public static final String DATABASE_ENTITY_BASICCONFIGURATION = "BO_EU_VM_BASICCONFIGURATION";

    public static final String VehicleApproval = "用车审批";
    public static final String VehicleDispatch = "车辆调度";
    public static final String VehicleApprovalAddSignature = "审批加签";
    public static final String RepositoryName = "snapp";
    public static final String VehicleOut = "出车";

    public static final String RouteUrl = "https://jzbpm.eavic.com/portal/aws/openpage?params=";

    public static final String HomeUrl = "com.awspaas.user.apps.systemnews_home";

    public static String GetOrgFilterSql(List<String> orgIds, String prefix) {
        if (CollectionUtils.isEmpty(orgIds)) {
            return "";
        }
        StringBuilder where = new StringBuilder();
        if (!Strings.isEmpty(prefix)) {
            where.append(" AND ").append(prefix).append(".ORGID IN (");
        } else {
            where.append(" AND ORGID IN (");
        }
        for (int i = 0; i < orgIds.size(); i++) {
            where.append("?");
            if (i < orgIds.size() - 1) {
                where.append(",");
            }
        }
        where.append(" ) ");
        return where.toString();
    }

    public static String GetOrgFilterSql(List<String> orgIds) {
        if (CollectionUtils.isEmpty(orgIds)) {
            return "";
        }
        StringBuilder where = new StringBuilder();
        where.append(" AND ORGID IN (");
        for (int i = 0; i < orgIds.size(); i++) {
            where.append("?");
            if (i < orgIds.size() - 1) {
                where.append(",");
            }
        }
        where.append(" ) ");
        return where.toString();
    }

    /**
     * 逗号分隔的orgId
     *
     * @param orgId 例如：1,2,3
     * @return String
     */
    public static String GetOrgFilterSql(String orgId) {
        if (Strings.isEmpty(orgId)) {
            return "";
        }
        List<String> orgIds = Arrays.stream(orgId.split(",")).collect(Collectors.toList());
        return GetOrgFilterSql(orgIds);
    }

    public static String GetOrgFilterSqlWithParam(List<String> orgIds, String prefix) {
        if (CollectionUtils.isEmpty(orgIds)) {
            return "";
        }
        StringBuilder where = new StringBuilder();
        if (!Strings.isEmpty(prefix)) {
            where.append(" AND ").append(prefix).append(".ORGID IN (");
        } else {
            where.append(" AND ORGID IN (");
        }
        for (int i = 0; i < orgIds.size(); i++) {
            where.append("'").append(orgIds.get(i)).append("'");
            if (i < orgIds.size() - 1) {
                where.append(",");
            }
        }
        where.append(" ) ");
        return where.toString();
    }


    public static String routeUrl(Map<String, String> map) {
        StringBuilder result = new StringBuilder(RouteUrl);
        try{
            String route = JSON.toJSONString(map);
            return result.append(URLEncoder.encode(route, "utf-8")).toString();
        }catch (Exception e){
            SDK.getLogAPI().consoleInfo(e.getMessage());
        }
        return null;
    }


    public static String getByIdsSql(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return "";
        }
        StringBuilder where = new StringBuilder();
        where.append(" AND ID IN (");
        for (int i = 0; i < ids.size(); i++) {
            where.append("?");
            if (i < ids.size() - 1) {
                where.append(",");
            }
        }
        where.append(" ) ");
        return where.toString();
    }

    public static String getByColumnInSql(String column, List<String> values) {
        if (CollectionUtils.isEmpty(values)) {
            return "";
        }
        StringBuilder where = new StringBuilder();
        where.append(" AND ").append(column).append(" IN (");
        for (int i = 0; i < values.size(); i++) {
            where.append("?");
            if (i < values.size() - 1) {
                where.append(",");
            }
        }
        where.append(" ) ");
        return where.toString();
    }
}
