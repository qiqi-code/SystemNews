package com.zemic.zos.news.management.vo;

import lombok.Data;

@Data
public class SubscriptionGroupDropDownVo {
    private String id;
    private String name;
    private String subscribers;
    private String subscriberNames;
    private String subscriptionAccounts;
    private String subscriptionAccountNames;

    public SubscriptionGroupDropDownVo(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
