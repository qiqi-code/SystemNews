package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class NewsOperateLogModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSPUBLISHLOG";
    public static final String FIELD_OPERATEID = "OPERATEID"; // 业务id
    public static final String FIELD_OPERATEUSERID = "OPERATEUSERID"; // 操作用户
    public static final String FIELD_OPERATETIME = "OPERATETIME"; // 操作时间
    public static final String FIELD_OPERATETYPE = "OPERATETYPE"; // 操作类型
    public static final String FIELD_FUNCTIONTYPE = "FUNCTIONTYPE"; // 功能类型
    public static final String FIELD_OLDVALUE = "OLDVALUE"; // 原始数据
    public static final String FIELD_NEWVALUE = "NEWVALUE"; // 更新数据

    private String operateId;
    private String operateUserId;
    private Date operateTime;
    private Integer operateType;
    private Integer functionType;
    private String oldValue;
    private String newValue;

    public static BO getNewsOperateLogBO(NewsOperateLogModel newsModel) {
        BO rowData = new BO();
        rowData.set(FIELD_ID, UUIDGener.getUUID());
        rowData.set(NewsOperateLogModel.FIELD_OPERATEID, newsModel.getOperateId());
        rowData.set(NewsOperateLogModel.FIELD_OPERATEUSERID, newsModel.getOperateUserId());
        rowData.set(NewsOperateLogModel.FIELD_OPERATETIME, newsModel.getOperateTime());
        rowData.set(NewsOperateLogModel.FIELD_OPERATETYPE, newsModel.getOperateType());
        rowData.set(NewsOperateLogModel.FIELD_FUNCTIONTYPE, newsModel.getFunctionType());
        rowData.set(NewsOperateLogModel.FIELD_OLDVALUE, newsModel.getOldValue());
        rowData.set(NewsOperateLogModel.FIELD_NEWVALUE, newsModel.getNewValue());
        return rowData;
    }
}
