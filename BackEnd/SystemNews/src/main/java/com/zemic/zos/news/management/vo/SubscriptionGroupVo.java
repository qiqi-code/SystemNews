package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SubscriptionGroupVo {
    private String id;
    private String groupName;
    private String subscribers;
    private String subscriptionAccounts;
    private List<BasicVo> subscriberNames = new ArrayList<>(); // 人员信息
    private List<BasicVo> subscriptionAccountNames = new ArrayList<>(); // 订阅号信息

}
