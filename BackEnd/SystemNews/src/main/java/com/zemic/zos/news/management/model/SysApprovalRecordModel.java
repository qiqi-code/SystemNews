package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.StringUtils;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class SysApprovalRecordModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSAPPROVALRECORD";
    public static final String FIELD_APPLICATIONID = "APPLICATIONID"; // 申请id
    public static final String FIELD_APPLYUSER = "APPLYUSER"; // 申请人
    public static final String FIELD_APPLYDATE = "APPLYDATE"; // 申请时间
    public static final String FIELD_APPLYSTATUS = "APPLYSTATUS"; // 申请状态
    public static final String FIELD_APPLYSTATUSCN = "APPLYSTATUSCN"; // 申请状态中文
    public static final String FIELD_APPROVALUSER = "APPROVALUSER"; // 审批人
    public static final String FIELD_APPROVALSTATUS = "APPROVALSTATUS"; // 审批状态
    public static final String FIELD_APPROVALSTATUSCN = "APPROVALSTATUSCN"; // 审批状态中文
    public static final String FIELD_APPROVALDATE = "APPROVALDATE"; // 审批时间
    public static final String FIELD_ISDELETE = "ISDELETE"; // 是否删除

    private String applicationId;
    private String applyUser;
    private Date applyDate;
    private String applyStatus;
    private String applyStatusCN;
    private String approvalUser;
    private String approvalStatus;
    private String approvalStatusCN;
    private Date approvalDate;
    private String isDelete;

    public static BO getModelBO(SysApprovalRecordModel model) {
        BO rowData = new BO();
        if (StringUtils.isEmpty(model.getId())) {
            rowData.set(FIELD_ID, UUIDGener.getUUID());
        } else {
            //文件关联的
            rowData.set(FIELD_ID, model.getId());
        }
        rowData.set(SysApprovalRecordModel.FIELD_APPLICATIONID, model.getApplicationId());
        rowData.set(SysApprovalRecordModel.FIELD_APPLYUSER, model.getApplyUser());
        rowData.set(SysApprovalRecordModel.FIELD_APPLYDATE, model.getApplyDate());
        rowData.set(SysApprovalRecordModel.FIELD_APPLYSTATUS, model.getApplyStatus());
        rowData.set(SysApprovalRecordModel.FIELD_APPLYSTATUSCN, model.getApplyStatusCN());
        rowData.set(SysApprovalRecordModel.FIELD_APPROVALUSER, model.getApprovalUser());
        rowData.set(SysApprovalRecordModel.FIELD_APPROVALSTATUS, model.getApprovalStatus());
        rowData.set(SysApprovalRecordModel.FIELD_APPROVALSTATUSCN, model.getApprovalStatusCN());
        rowData.set(SysApprovalRecordModel.FIELD_APPROVALDATE, model.getApprovalDate());
        rowData.set(SysApprovalRecordModel.FIELD_ISDELETE, model.getIsDelete());
        return rowData;
    }
}
