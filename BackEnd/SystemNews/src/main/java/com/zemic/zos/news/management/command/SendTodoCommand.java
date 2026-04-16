package com.zemic.zos.news.management.command;

import lombok.Data;

import java.util.List;

@Data
public class SendTodoCommand {
    /**
     * 必填 待办来源
     */
    private String appName;
    /**
     * 必填 模块名
     */
    private String modelName;
    /**
     * 非必填 模块图标Url
     */
    private String modelPicUrl;
    /**
     * 必填 待办唯⼀标识
     */
    private String modelId;
    /**
     * 必填 标题
     */
    private String subject;
    /**
     * 必填 连接
     */
    private String link;
    /**
     * 必填 待办类型，1表示待办，2表示待阅；
     */
    private String type;
    /**
     * 非必填 关键
     */
    private String key;
    private String param1;
    private String param2;
    /**
     * 必填 待办所属数组，格式为字符串型的Json对象列表
     */
    private String targets;
    /**
     * 必填 创建时间，格式为：yyyy-MM-dd HH:mm:ss
     */
    private String createTime;
    /**
     * 必填 待办优先级，1表示紧急，2表示急，3表示⼀般
     */
    private String level;
    /**
     * N 待办创建者数组，格式为字符串型的Json对象列
     * 表
     */
    private String docCreator;
}
