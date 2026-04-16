package com.zemic.zos.news.management.event;

import com.actionsoft.bpms.dw.design.event.DataWindowExportGridEventInterface;
import com.actionsoft.bpms.dw.design.model.DWModel;
import com.actionsoft.bpms.dw.exec.component.Column;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.fs.DCContext;
import com.actionsoft.i18n.I18nRes;
import com.actionsoft.sdk.local.api.LogAPI;
import com.actionsoft.sdk.local.api.Logger;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExportDataFormatDataEvent implements DataWindowExportGridEventInterface {
    @Override
    public void exportBefore(UserContext userContext, Map<String, Object> eventContext) {

//        Logger logger = LogAPI.getLogger("actionsoft.vmlog");
//        if(eventContext == null){
//            logger.info("eventContext空" + userContext.getUID());
//            return;
//        }
//
//        JSONArray exportData = (JSONArray) eventContext.get("exportData");
//        if(exportData == null){
//            logger.info("exportData空" + userContext.getUID());
//            return;
//        }
//        List<Object> list = new ArrayList<>();
    }
    @Override
    public void exportAfter(UserContext userContext, Map<String, Object> eventContext, CreateExportFile createExportFile) {

//        DWModel dwModel = (DWModel)eventContext.get("DWModel");
//        String cacheId = (String)eventContext.get("cacheId");
//        JSONObject configJson = (JSONObject)eventContext.get("configJson");
//        String viewId = (String)eventContext.get("viewId");
//        List<Column> showColumnList = (List)eventContext.get("showColumnList");
//        JSONObject multiHeaderJson = (JSONObject)eventContext.get("multiHeaderJson");
//        JSONArray exportData = (JSONArray)eventContext.get("exportData");
//        String type = (String)eventContext.get("type");
//        Logger logger = LogAPI.getLogger("actionsoft.vmlog");
//        List<Object> list = new ArrayList<>();
//        if(exportData == null){
//            logger.info("exportData空" + userContext.getUID());
//            return;
//        }
//        StringBuilder s = new StringBuilder();
//        exportData.forEach(x -> s.append(x == null ? "空的x" : x).append("--"));
//        logger.info("这是exportData信息日志" + s);
//        for (Object exportDatum : exportData) {
//            JSONObject jsonObject = (JSONObject)exportDatum;
//            if (jsonObject.get("APPLYNO") != null) {
//                logger.info("APPLYNO 修改" + jsonObject.get("APPLYNO"));
//                jsonObject.put("APPLYNO", "用车申请导出后" + jsonObject.get("APPLYNO"));
//            }
//            if (jsonObject.get("申请单号") != null) {
//                logger.info("申请单号 修改" + jsonObject.get("申请单号"));
//                jsonObject.put("申请单号", "申请单号导出后" + jsonObject.get("申请单号"));
//            }
//            list.add(jsonObject);
//        }
//        eventContext.put("exportData", new JSONArray(list));
//
//        DCContext exportFiledc = createExportFile.execute();//此处进行创建导出的excel文件
//        //重新命名excel文件名称
//        exportFiledc.setExtParams(eventContext);
//        String fileTitle = I18nRes.findValue(userContext.getLanguage(), dwModel.getTitle().getLabel() + "（" + dwModel.getViewById(viewId).getLabel() + "）");
//        exportFiledc.setFileNameShow(fileTitle + "test" + "." + type);
//        eventContext.put("dc", exportFiledc);
    }

    @Override
    public void exportPrepare(UserContext userContext, Map<String, Object> eventContext) {
//        Logger logger = LogAPI.getLogger("actionsoft.vmlog");
//        if(eventContext == null){
//            logger.info("eventContext空" + userContext.getUID());
//            return;
//        }
//        try {
//            logger.info("这是信息日志用户" + userContext.getUID());
//            if (eventContext != null) {
////                logger.info("这是信息日志" + eventContext);
//                StringBuilder s = new StringBuilder();
//                eventContext.forEach((key, value) -> s.append(key == null ? "空的x" : key).append("--"));
//                logger.info("这是exportPrepare信息日志" + s);
//            }
//        } catch (Exception ex) {
//            StackTraceElement[] stackElements = ex.getStackTrace();
//            if (stackElements != null) {
//                for (int i = 0; i < stackElements.length; i++) {
//                    logger.info(stackElements[i].getClassName()+"/t");
//                    logger.info(stackElements[i].getFileName()+"/t");
//                    logger.info(stackElements[i].getLineNumber()+"/t");
//                    logger.info(stackElements[i].getMethodName());
//                    logger.info("-----------------------------------");
//                }
//            }
//            logger.info("异常：" + ex.getMessage());
//        }
//        JSONArray exportData = (JSONArray) eventContext.get("exportData");
//
//        if(exportData == null){
//            logger.info("exportData空" + userContext.getUID());
//            return;
//        }
//        List<Object> list = new ArrayList<>();
//
//        StringBuilder s = new StringBuilder();
//        exportData.forEach(x -> s.append(x == null ? "空的x" : x).append("--"));
//        logger.info("这是exportData信息日志" + s);
//        for (Object exportDatum : exportData) {
//            JSONObject jsonObject = (JSONObject)exportDatum;
//            if (jsonObject.get("APPLYNO") != null) {
//                jsonObject.put("APPLYNO", "用车申请exportPrepare" + jsonObject.get("APPLYNO"));
//            }
//            if (jsonObject.get("申请单号") != null) {
//                jsonObject.put("申请单号", "用车申请exportPrepare" + jsonObject.get("申请单号"));
//            }
//            list.add(jsonObject);
//        }
//        eventContext.put("exportData", new JSONArray(list));
    }
}
