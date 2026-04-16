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
public class NewsApprovalCommand implements Serializable {
    @ApiModelProperty(value = "订阅/退订")
    private Integer status;

    /**
     * 审批ids
     */
    private List<String> ids = new ArrayList<>();
}
