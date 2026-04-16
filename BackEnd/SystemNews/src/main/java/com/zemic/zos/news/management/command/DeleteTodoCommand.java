package com.zemic.zos.news.management.command;

import lombok.Data;

import java.util.List;

@Data
public class DeleteTodoCommand {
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
    private String key;
    /**
     * Y 操作类型，其值：1表示删除待办操作、2表示删
     * 除指定待办所属⼈操办
     */
    private Integer optType;
    private String param1;
    private String param2;
    /**
     * N 待办类型，其值：1表示待审、2表示待阅、3表
     * 示暂挂
     */
    private String type;
    private String targets;
}
