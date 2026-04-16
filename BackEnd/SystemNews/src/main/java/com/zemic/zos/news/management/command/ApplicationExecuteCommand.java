package com.zemic.zos.news.management.command;

import lombok.Data;

import java.util.List;

@Data
public class ApplicationExecuteCommand {

    private String dispatchId;
    private String type;
    /**
     * 里程
     */
    private Integer millage;
    /**
     * 文件
     */
    private List<String> files;
}
