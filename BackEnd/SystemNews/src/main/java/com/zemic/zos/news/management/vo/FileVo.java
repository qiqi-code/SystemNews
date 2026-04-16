package com.zemic.zos.news.management.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class FileVo {

    private String id;
    private String fileName;
    private String fileSize;
    private Integer orderIndex;

    public FileVo(String id, String fileName, String fileSize, Integer orderIndex) {
        this.id = id;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.orderIndex = orderIndex;
    }
}
