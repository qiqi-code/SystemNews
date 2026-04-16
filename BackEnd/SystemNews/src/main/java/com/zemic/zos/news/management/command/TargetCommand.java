package com.zemic.zos.news.management.command;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TargetCommand {
    /**
     * 必填 人员登录名
     */
    @JSONField(name = "Id")
    private String id;
}
