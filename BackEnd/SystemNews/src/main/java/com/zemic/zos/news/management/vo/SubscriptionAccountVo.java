package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SubscriptionAccountVo {
    private String id;
    private String name;
    private String detail;
    private String icon;
    private String creater;
    private String createrName;
    private String createDatetime;
    private List<FileVo> files = new ArrayList<>();
    private List<BasicVo> groupList = new ArrayList<>();
}
