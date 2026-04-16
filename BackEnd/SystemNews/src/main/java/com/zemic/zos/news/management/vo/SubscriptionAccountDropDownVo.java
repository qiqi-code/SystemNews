package com.zemic.zos.news.management.vo;

import lombok.Data;

@Data
public class SubscriptionAccountDropDownVo {
    private String id;
    private String name;
    private String createDatetime;
    private String creater;
    private String createrName;
    private String groupNames;

    public SubscriptionAccountDropDownVo(String id, String name, String createDatetime, String creater) {
        this.id = id;
        this.name = name;
        this.createDatetime = createDatetime;
        this.creater = creater;
    }
}
