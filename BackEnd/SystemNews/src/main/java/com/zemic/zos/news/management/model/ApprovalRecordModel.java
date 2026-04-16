package com.zemic.zos.news.management.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
@EqualsAndHashCode(callSuper = true)
@Data
public class ApprovalRecordModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_APPROVALRECORD";
    public static final String FIELD_APPLICATIONID = "APPLICATIONID"; //申请Id
    public static final String FIELD_APPROVALUSER = "APPROVALUSER"; //审批人
    public static final String FIELD_APPROVALTIME = "APPROVALTIME"; //审批时间
    public static final String FIELD_APPROVALRESULT = "APPROVALRESULT"; //审批结果
    public static final String FIELD_APPROVALLEVEL = "APPROVALLEVEL"; //审批级
    public static final String FIELD_APPROVALREMARK = "APPROVALREMARK"; //审批意见

    private String applicationId;
    private String approvalUser;
    private Date approvalTime;
    //通过 1  驳回 0
    private Integer approvalResult;
    private Integer approvalLevel;
    private String approvalRemark;
}
