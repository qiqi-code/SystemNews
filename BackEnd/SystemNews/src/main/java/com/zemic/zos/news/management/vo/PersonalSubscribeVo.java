package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class PersonalSubscribeVo {
    private String id;
    private String accountId;
    private String accountName;
    private String accountCreateUserId;
    private String accountCreateUserName;
    private String userId;
    private String publishUserName;
    private Date subscribeApplyTime;
    private Date subscribeTime;
    private Date unSubscribeApplyTime;
    private Date unsubscribeTime;
    private String status;
}
