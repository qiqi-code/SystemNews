package com.zemic.zos.news.management.web;

import com.actionsoft.bpms.commons.htmlframework.HtmlPageTemplate;
import com.actionsoft.bpms.server.UserContext;
import com.zemic.zos.news.management.constant.SystemNewsConstant;

import java.util.HashMap;
import java.util.Map;

public class DriverWeb {

    private UserContext _userContext;
    public DriverWeb(UserContext userContext) {
        _userContext = userContext;
    }

    public String openListPage () {
        //初始化页面需要的参数
        Map<String, Object> result = new HashMap();
        result.put("sessionId", _userContext.getSessionId());
        result.put("userId", _userContext.getUID());
        result.put("userName", _userContext.getUserModel().getUserName());
        result.put("roleId", _userContext.getUserModel().getRoleId());
        result.put("deptName", _userContext.getDepartmentModel().getName());
        result.put("deptId", _userContext.getDepartmentModel().getId());


        //return HtmlPageTemplate.merge("%AppId%", "模版文件名", macroLibraries);
        return HtmlPageTemplate.merge(SystemNewsConstant.APP_ID, "index.html", result);
    }

}
