package com.zemic.zos.news.management.web;

import com.actionsoft.bpms.commons.htmlframework.HtmlPageTemplate;
import com.actionsoft.bpms.server.UserContext;
import com.alibaba.fastjson.JSON;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.service.UserCommonService;

import java.util.HashMap;
import java.util.Map;

public class HomeWeb {

    private UserContext _userContext;

    public HomeWeb(UserContext userContext) {
        _userContext = userContext;
    }

    /**
     * 加载自定义的首页面
     *
     * @return
     */
    public String openHome() {
        //初始化页面需要的参数
        Map<String, Object> result = new HashMap();
        result.put("sessionId", _userContext.getSessionId());
        result.put("userId", _userContext.getUniqueId());
        result.put("userCode", _userContext.getUID());
        result.put("userName", _userContext.getUserModel().getUserName());
        result.put("roleId", _userContext.getUserModel().getRoleId());
        result.put("deptName", _userContext.getDepartmentModel().getName());
        result.put("deptId", _userContext.getDepartmentModel().getId());
        result.put("orgId", _userContext.getCompanyModel().getId());
        result.put("functions", JSON.toJSONString(new UserCommonService(_userContext).queryAllFunctionByUser()));
        return HtmlPageTemplate.merge(SystemNewsConstant.APP_ID, "index.html", result);
    }
}
