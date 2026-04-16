package com.zemic.zos.news.management.command;


import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionGroupCommand implements Serializable {

    @JSONField(name = "id")
    private String id;

    @JsonProperty("groupName")
    private String groupName;

    @JsonProperty("subscribers")
    private String subscribers;

    @JsonProperty("subscriptionAccounts")
    private String subscriptionAccounts;

}
