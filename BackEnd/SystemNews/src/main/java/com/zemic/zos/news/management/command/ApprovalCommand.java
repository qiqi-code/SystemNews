package com.zemic.zos.news.management.command;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalCommand implements Serializable {

    @JsonProperty("id")
    private String id;

    @JsonProperty("approvalResult")
    private Integer approvalResult;
    @JsonProperty("approvalRemark")
    private String approvalRemark;

    @JsonProperty("approvalLevel")
    private Integer approvalLevel;

}
