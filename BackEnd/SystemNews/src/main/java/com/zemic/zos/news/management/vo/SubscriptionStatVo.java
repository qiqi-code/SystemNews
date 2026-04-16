package com.zemic.zos.news.management.vo;

import lombok.Data;

@Data
public class SubscriptionStatVo {
    private String id;
    private String name;
    private Integer subscribeCount;
    private Integer cancelSubscribeCount;

    private String userId;
    private Integer status;
}
