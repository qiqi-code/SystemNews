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
public class SubscriptionCommand implements Serializable {

    @JSONField(name = "id")
    private String id;

    @JsonProperty("accountId")
    private String accountId;

    @JsonProperty("userId")
    private String userId;

    private Integer status;

}
