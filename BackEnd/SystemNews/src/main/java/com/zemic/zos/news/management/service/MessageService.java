package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.csb.sdk.*;
import com.alibaba.fastjson.JSON;
import com.zemic.zos.news.management.command.DeleteTodoCommand;
import com.zemic.zos.news.management.command.SendTodoCommand;
import com.zemic.zos.news.management.command.SetTodoDoneCommand;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class MessageService {
    private static final int process = Runtime.getRuntime().availableProcessors();
    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(process * 2 + 1,
            process * 4,
            0,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(1024),
            Executors.defaultThreadFactory(),
            new ThreadPoolExecutor.DiscardOldestPolicy());

    public static void sendTodo(SendTodoCommand command) {
        HttpParameters.Builder build = getHttpclient("post", "sendTodo");
        build.contentBody(new ContentBody(JSON.toJSONString(command)));
        SDK.getLogAPI().consoleInfo("待办服务ContentBody:" + JSON.toJSONString(command));
        sendApi(build);
    }

    public static void deleteTodo(DeleteTodoCommand command) {
        HttpParameters.Builder build = getHttpclient("post", "deleteTodo");
        build.contentBody(new ContentBody(JSON.toJSONString(command)));
        SDK.getLogAPI().consoleInfo("待办服务ContentBody:" + JSON.toJSONString(command));
        sendApi(build);
    }

    public static void setTodoDone(SetTodoDoneCommand command) {
        HttpParameters.Builder build = getHttpclient("post", "setTodoDone");
        build.contentBody(new ContentBody(JSON.toJSONString(command)));
        SDK.getLogAPI().consoleInfo("待办服务ContentBody:" + JSON.toJSONString(command));
        sendApi(build);
    }

    private static HttpParameters.Builder getHttpclient(String method, String apiName) {
        String api = "http://api.eavic.com:8086/CSB";
        String appkey = "bpm_appkey";
        String accessKey = "b7254780d21642c49fa7e92154bf78cb";
        String secretKey = "KN3FV30I8ly+t5BcRxxLUBFbWIw=";

        List<BO> configs = SDK.getBOAPI().query(SystemNewsConstant.DATABASE_ENTITY_BASICCONFIGURATION).list();
        if (CollectionUtils.isNotEmpty(configs)) {
            for (BO config : configs) {
                SDK.getLogAPI().consoleInfo("待办服务参数:" + config.get("ITEMKEY") + "---" + config.get("ITEMVALUE"));
                if (config.get("ITEMKEY").equals("api")) {
                    api = config.get("ITEMVALUE").toString();
                }
                if (config.get("ITEMKEY").equals("appkey")) {
                    appkey = config.get("ITEMVALUE").toString();
                }
                if (config.get("ITEMKEY").equals("accessKey")) {
                    accessKey = config.get("ITEMVALUE").toString();
                }
                if (config.get("ITEMKEY").equals("secretKey")) {
                    secretKey = config.get("ITEMVALUE").toString();
                }
            }
        }
        HttpParameters.Builder builder = HttpParameters.newBuilder();
        SendTodoCommand command = new SendTodoCommand();
        command.setAppName(SystemNewsConstant.APP_Name);
        builder.putHeaderParamsMap("appkey", appkey)
                .requestURL(api)
                .api(apiName)
                .version("1.0.0")
                .method(method)
                .contentType("application/json;charset=utf-8")
                .accessKey(accessKey)
                .secretKey(secretKey);

//        SDK.getLogAPI().consoleInfo("待办服务调用 api---:" + api);
        return builder;
    }

    private static void sendApi(HttpParameters.Builder builder) {

//        Logger logger = LogAPI.getLogger("actionsoft.vmlog");
        SDK.getLogAPI().consoleInfo("待办服务调用 start---:" + JSON.toJSONString(builder));
        executor.execute(() -> {
                    HttpReturn res = null;
                    try {
                        res = HttpCaller.invokeReturn(builder.build());
                        // 在res⾥获取相关的信息
                        System.out.println(res.getResponseStr());
                    } catch (HttpCallerException e) {
//                        logger.info("待办服务调用异常---:" + e.getMessage());
                        SDK.getLogAPI().consoleErr("待办服务调用异常：" + e.getMessage());
                    }
                    if (res == null) {
//                        logger.info("待办服务调用异常!");
                        SDK.getLogAPI().consoleErr("待办服务调用异常！");
                        return;
                    }
                    SDK.getLogAPI().consoleInfo("待办服务调用结束：\n" + JSON.toJSONString(res));
//                    logger.info("待办服务调用结束：\n" + JSON.toJSONString(res));
                    if (res.httpCode < 200 || res.httpCode > 300) {
                        SDK.getLogAPI().consoleErr("待办服务调用异常！");
                    }
                }
        );
    }
}
