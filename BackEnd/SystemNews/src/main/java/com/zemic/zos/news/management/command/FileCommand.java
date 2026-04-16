package com.zemic.zos.news.management.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.InputStream;
import java.io.Serializable;

@Data
@NoArgsConstructor
public class FileCommand implements Serializable {
    @JsonProperty("fileName")
    private String fileName;
    @JsonProperty("fileSize")
    private Integer fileSize;
    @JsonProperty("boId")
    private String boId;
    @JsonProperty("boName")
    private String boName;
    @JsonProperty("orderIndex")
    private Integer orderIndex;

    public FileCommand(String fileName, Integer fileSize, String boId, String boName, Integer orderIndex) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.boId = boId;
        this.boName = boName;
        this.orderIndex = orderIndex;
    }
}
