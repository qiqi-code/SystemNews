package com.zemic.zos.news.management.vo;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class NextApprovalUserVo{
    private int approvalLevel;
    private List<String> approvalUser = new ArrayList<>();
}