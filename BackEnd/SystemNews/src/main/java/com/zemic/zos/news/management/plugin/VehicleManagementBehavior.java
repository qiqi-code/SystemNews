package com.zemic.zos.news.management.plugin;

import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.sdk.local.api.LogAPI;
import com.actionsoft.sdk.local.api.Logger;
import com.actionsoft.sdk.service.model.EAITaskInstance;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zemic.zos.news.management.constant.SystemNewsConstant;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VehicleManagementBehavior {
    //用户显示的待办或则已办任务含有该EAI任务时
    //将该系统的EAI任务组织到instances
    public ResponseObject getBehaviors(UserContext user, List<EAITaskInstance> instances) {

        Logger logger = LogAPI.getLogger("actionsoft.vmlog");
//        logger.info("EAITaskInstance start---:" + JSONArray.toJSONString(instances));
        String instancesJson = JSONArray.toJSONString(instances);
        JSONArray a = JSONArray.parseArray(instancesJson);
        Map<String, Map<String, String>> behaviors = new HashMap<>();

        for (Object item : a) {
            Map<String, String> behavior = new HashMap<>();
            JSONObject instance = (JSONObject) item;
            String url = (String) instance.get("actionParameter");
            behavior.put("font-color", "red");// 字体颜色，如果不定义由工作台App默认给出
            behavior.put("background-color", "yellow");// 行背景颜色，如果不定义由工作台App默认给出
            behavior.put("icon-title", "鼠标提示文字");// 图标鼠标提示文字,若不提供则没有文字提示
            behavior.put("url", url.replace("@sid", user.getSessionId()));// 点击该行时的url地址，如果未提供，不支持点击事件
            behavior.put("title", (String) instance.get("title"));// 标题，如果不定义由工作台App默认给出
            behavior.put("type", SystemNewsConstant.APP_Name);// 任务类型,分组的基本类型分组依据,若不提供则按照应用系统名称（EXT1字段分组）
            behaviors.put((String) instance.get("id"), behavior);
//            logger.info("EAITaskInstance URL成功:---");
        }

//        logger.info("EAITaskInstance URL成功3:" + JSONArray.toJSONString(behaviors));
        return ResponseObject.newOkResponse().put("behaviors", behaviors);

    }
}
