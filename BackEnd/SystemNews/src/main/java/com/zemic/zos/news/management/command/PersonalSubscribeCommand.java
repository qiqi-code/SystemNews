package com.zemic.zos.news.management.command;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonalSubscribeCommand implements Serializable {
    @ApiModelProperty(value = "搜索字段")
    private String search;

    @ApiModelProperty(value = "订阅状态")
    private Integer subscriptionStatus;

    /**
     * 订阅号id
     */
    private List<String> subscriptionId = new ArrayList<>();
}
