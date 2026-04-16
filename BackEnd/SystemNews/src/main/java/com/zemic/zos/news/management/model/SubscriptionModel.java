package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.Data;

import java.util.Date;

@Data
public class SubscriptionModel extends Entity {

    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSSUBSCRIPTION";
    public static final String FIELD_ACCOUNTID = "ACCOUNTID"; //订阅号id
    public static final String FIELD_USERID = "USERID"; //订阅人
    public static final String FIELD_SUBSCRIBEAPPLYTIME = "SUBSCRIBEAPPLYTIME"; //订阅申请时间
    public static final String FIELD_SUBSCRIBETIME = "SUBSCRIBETIME"; //订阅时间
    public static final String FIELD_UNSUBSCRIBEAPPLYTIME = "UNSUBSCRIBEAPPLYTIME"; //退订申请时间
    public static final String FIELD_UNSUBSCRIBETIME = "UNSUBSCRIBETIME"; //退订时间
    public static final String FIELD_STATUS = "STATUS"; //订阅状态
    public static final String FIELD_APPROVALSTATUS = "APPROVALSTATUS"; //审批状态
    public static final String FIELD_APPROVALUSERID = "APPROVALUSERID"; //审批人
    public static final String FIELD_APPROVALTIME = "APPROVALTIME"; //审批时间
    public static final String FIELD_ISDELETE = "ISDELETE"; //是否删除

    private String accountId;
    private String userId;
    private Date subscribeApplyTime;
    private Date subscribeTime;
    private Date unSubscribeApplyTime;
    private Date unSubscribeTime;
    private Integer status;
    private Integer approvalStatus;
    private String approvalUserId;
    private Date approvalTime;
    private Integer isDelete;

    public static BO getSubscriptionBO(SubscriptionModel subscriptionModel) {
        BO rowData = new BO();
        rowData.set(SubscriptionModel.FIELD_ID, UUIDGener.getUUID());
        rowData.set(SubscriptionModel.FIELD_ACCOUNTID, subscriptionModel.getAccountId());
        rowData.set(SubscriptionModel.FIELD_USERID, subscriptionModel.getUserId());
        rowData.set(SubscriptionModel.FIELD_SUBSCRIBEAPPLYTIME, subscriptionModel.getSubscribeApplyTime());
        rowData.set(SubscriptionModel.FIELD_STATUS, subscriptionModel.getStatus());
        rowData.set(SubscriptionModel.FIELD_ISDELETE, subscriptionModel.getIsDelete());
        rowData.set(SubscriptionModel.FIELD_APPROVALSTATUS, subscriptionModel.getApprovalStatus());
        return rowData;
    }
}
