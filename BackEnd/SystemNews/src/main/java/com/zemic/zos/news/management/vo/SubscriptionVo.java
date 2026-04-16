package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.Date;

@Data
public class SubscriptionVo {
    private String id;
    private String accountId;
    private String accountName;
    private String userId;
    private String userName;
    private Date subscribeApplyTime;
    private Date subscribeTime;
    private Date unSubscribeApplyTime;
    private Date unSubscribeTime;
    private Integer status;
    private String statusName;

}
