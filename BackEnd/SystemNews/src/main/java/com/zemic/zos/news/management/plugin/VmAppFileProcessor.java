package com.zemic.zos.news.management.plugin;

import com.actionsoft.bpms.commons.formfile.model.FormFileModel;
import com.actionsoft.bpms.server.fs.AbstFileProcessor;
import com.actionsoft.bpms.server.fs.DCContext;
import com.actionsoft.bpms.server.fs.FileProcessorListener;
import com.actionsoft.bpms.server.fs.dc.DCMessage;
import com.actionsoft.bpms.server.fs.file.ReadDCFile;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.bpms.util.UtilString;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.fastjson.JSONObject;

import java.io.InputStream;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Map;

public class VmAppFileProcessor extends AbstFileProcessor implements FileProcessorListener {

    public boolean uploadReady(Map<String, Object> param) {
        DCContext context = (DCContext) param.get("DCContext");
        DCContext setEncrypt = context.setEncrypt(false);

        System.out.println("准备上传文件--" + setEncrypt.getPath() + setEncrypt.getFileName());
        return true;
    }

    public void uploadError(Map<String, Object> param) {
        DCContext context = (DCContext) param.get("DCContext");
        System.out.println("上传失败--" + context.getPath() + context.getFileName());
    }

    public void uploadBeforeEncrypt(Map<String, Object> param) {
        DCContext context = (DCContext) param.get("DCContext");
        System.out.println("已上传明文，准备加密前--" + context.getPath() + context.getFileName());
    }

    public void uploadSuccess(Map<String, Object> param) {
        DCContext context = (DCContext) param.get("DCContext");
        boolean encrypt = context.isEncrypt();

        InputStream inPut = ReadDCFile.getInstance().read(context);
        if (encrypt) {
            // System.out.println("111111111111111111111111111111111111111111111");
        }
        String extParam = context.getExtParam();
        System.out.println("extParam是" + extParam);
        JSONObject paramObj = JSONObject.parseObject(extParam);

//        String processInstId = paramObj.getString("processInstId");
        String boName = paramObj.getString("boName");
        String boId = paramObj.getString("boId");
        String orderIndex = paramObj.getString("orderIndex");
        String fileId = paramObj.getString("fileId");

        FormFileModel formFileModel = new FormFileModel();
        formFileModel.setId(fileId);
        boolean create = UtilString.isEmpty(formFileModel.getId());
        if (create) {
            formFileModel.setId(UUIDGener.getUUID());
            formFileModel.setCreateDate(new Timestamp(new Date().getTime()));
        }
        formFileModel.setAppId(context.getAppId());
        formFileModel.setBoId(boId);
        formFileModel.setBoName(boName);
//        formFileModel.setProcessInstId(processInstId);
        formFileModel.setBoItemName(paramObj.getString("boItemName"));// 上传到的附件字段
        formFileModel.setFileName(context.getFileName());// 附件的名称
        System.out.println("contextFileName" + context.getFileName());
        formFileModel.setFileSize(Long.valueOf(context.getFileLength()));
        formFileModel.setCreateUser(context.getSession().getUID());
        formFileModel.setOrderIndex(Integer.parseInt(orderIndex));
        System.out.println("is=============== " + inPut);
        System.out.println("is=============== " + formFileModel);


//        SDK.getBOAPI().upFile(formFileModel, SystemNewsConstant.RepositoryName, inPut);

        SDK.getBOAPI().upFile(formFileModel, inPut);

        context.setDCMessage(DCMessage.OK, "");
        context.getDCMessage().addAttr("fileName", context.getFileName());
        context.getDCMessage().addAttr("url", context.getDownloadURL());
        System.out.println("getDownloadURL" + context.getDownloadURL());
        context.getDCMessage().addAttr("user", context.getSession().getUserName());
        // 上传成功，后删除自定义路径下的缓存文件
        // context.delete();

        System.out.println("上传成功--" + context.getPath() + context.getFileName());
    }

    public boolean downloadValidate(Map<String, Object> param) {
        DCContext context = (DCContext) param.get("DCContext");
        System.out.println("下载校验--" + context.getPath() + context.getFileName());
        return true;
    }

    public void downloadComplete(Map<String, Object> param) {
        DCContext context = (DCContext) param.get("DCContext");
        System.out.println("下载结束--" + context.getPath() + context.getFileName());
    }
}
