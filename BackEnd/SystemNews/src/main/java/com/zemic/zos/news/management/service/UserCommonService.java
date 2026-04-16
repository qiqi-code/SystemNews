package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;
import com.alipay.remoting.util.StringUtils;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.vo.FunctionVo;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserCommonService {
    private final UserContext userContext;

    public UserCommonService(UserContext userContext) {
        this.userContext = userContext;
    }

    public List<FunctionVo> queryAllFunctionByUser() {
        List<FunctionVo> results = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBSql.open();
            List<BO> allFunctionBOs = SDK.getBOAPI().query(SystemNewsConstant.DATABASE_ENTITY_SYSFUNCTION)
                    .orderBy("FUNCTIONORDER").asc().connection(conn).list();
            List<BO> userRole = SDK.getBOAPI().query(SystemNewsConstant.DATABASE_ENTITY_SYSUSERROLE)
                    .addQuery("USERID=", userContext.getUID()).orderBy("CREATEDATE").desc().connection(conn).list();
            if (CollectionUtils.isEmpty(userRole)) {
                //用户未绑定角色， 默认返回申请权限
                results = allFunctionBOs.stream()
                        .filter(x -> x.getString("NAME").contains("申请"))
                        .map(x -> new FunctionVo(x.getString("FUNCTIONKEY"), x.getString("NAME"), x.get("FUNCTIONORDER", Integer.class))).collect(Collectors.toList());
            }else{

                List<BO> role = SDK.getBOAPI().query(SystemNewsConstant.DATABASE_ENTITY_SYSROLE)
                        .addQuery("ID=", userRole.get(0).getString("ROLE"))
                        .orderBy("CREATEDATE").asc().connection(conn).list();

                if (CollectionUtils.isNotEmpty(role)) {
                    List<String> rolesFunctions = role.stream().map(x -> x.getString("AUTHORITY")).distinct().collect(Collectors.toList());
                    String functionString = String.join(",", rolesFunctions);
                    if (CollectionUtils.isNotEmpty(allFunctionBOs) && StringUtils.isNotEmpty(functionString)) {
                        results = allFunctionBOs.stream()
                                .filter(x -> functionString.contains(x.getString("ID")))
                                .map(x -> new FunctionVo(x.getString("FUNCTIONKEY"), x.getString("NAME"), x.get("FUNCTIONORDER", Integer.class))).collect(Collectors.toList());
                    }
                }
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
        if(results.stream().noneMatch(x -> x.getKey().equals("VehicleApplication"))){
            results.add(new FunctionVo("VehicleApplication", "用车申请",0));
        }
        if(results.stream().noneMatch(x -> x.getKey().equals("VehicleOut"))){
            results.add(new FunctionVo("VehicleOut", "出车",0));
        }
        return results;
    }

}
