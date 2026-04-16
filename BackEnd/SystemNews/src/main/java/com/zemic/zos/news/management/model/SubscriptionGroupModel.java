package com.zemic.zos.news.management.model;

import lombok.Data;

@Data
public class SubscriptionGroupModel extends Entity {

    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSSUBSCRIPTIONGROUP";
    public static final String FIELD_GROUPNAME = "GROUPNAME"; // 分组名称
    public static final String FIELD_SUBSCRIBERS = "SUBSCRIBERS"; //订阅人
    public static final String FIELD_SUBSCRIPTIONACCOUNTS = "SUBSCRIPTIONACCOUNTS"; //订阅号
    public static final String FIELD_ISDELETE = "ISDELETE"; //是否删除

    private String groupName;
    private String subscribers;
    private String subscriptionAccounts;
    private Integer isDelete;

}
