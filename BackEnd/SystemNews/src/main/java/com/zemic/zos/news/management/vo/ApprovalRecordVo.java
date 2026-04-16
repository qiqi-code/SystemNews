package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;
@Data
public class ApprovalRecordVo {
    private String applicationId;
    private String approvalUser;
    private String approvalUserName;
    private Date approvalTime;
    //通过 1  驳回 0
    private Integer approvalResult;
    private Integer approvalLevel;
    private String approvalRemark;
}
