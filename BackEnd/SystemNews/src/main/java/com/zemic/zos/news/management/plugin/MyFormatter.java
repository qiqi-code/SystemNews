package com.zemic.zos.news.management.plugin;

import com.actionsoft.bpms.client.notification.NotificationMessageFormatter;
import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.UserContext;
//import io.transwarp.guardian.federation.net.sf.json.JSONObject;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyFormatter implements NotificationMessageFormatter {
    public final static String DEMO_NAME = "AWS插件->演示消息通知";
    @Override
    public ResponseObject parser(UserContext userContext, String content) {
        // 逻辑处理，开发者自定义的格式，见发送时的封装
        JSONObject json = JSONObject.parseObject(content);
        String myVar = json.getString("myVar");
        String data = json.getString("data");
        // 封装结果
        ResponseObject ro = ResponseObject.newOkResponse();
        ro.put("content", data + "//myVar=" + myVar);
        List<Map<String, String>> buttons = new ArrayList<>();
        Map<String, String> button1 = new HashMap<>();
        button1.put("name", "查看");
        String url = "http//www.baidu.com";
        button1.put("action", url);
        button1.put("target", "_blank");// 新窗口，不常用。只允许三个常量：_blank/mainFrame/ajax
        button1.put("color", "blue");// 只允许三个常量：blue/white/red
        buttons.add(button1);
        ro.put("buttons", buttons);
        return ro;
    }
}
