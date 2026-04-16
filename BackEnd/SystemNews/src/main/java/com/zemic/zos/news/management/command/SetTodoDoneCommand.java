package com.zemic.zos.news.management.command;

import lombok.Data;

import java.util.List;

@Data
public class SetTodoDoneCommand {
    /**
     * Y 待办来源
     */
    private String appName;
    /**
     * Y 模块名
     */
    private String modelName;
    /**
     * Y 待办唯⼀标识
     */
    private String modelId;
    /**
     * Y 操作类型，其值：1表示设待办为已办操作、2表
     * 示设置⽬标待办所属⼈为已办操作
     */
    private int optType;
    private String key;
    private String param1;
    private String param2;
    private String type;
    /**
     * Y
     */
    private String targets;
}
