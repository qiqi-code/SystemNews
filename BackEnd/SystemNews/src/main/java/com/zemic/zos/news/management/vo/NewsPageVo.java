package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class NewsPageVo {
    private String id;
    private String title;
    private String introduction;
    private String content;
    private String attachment;
    private String attachmentName;
    private String publisher;
    private String publisherName;
    private String publishDep;
    private String publishDepName;
    private String publishTime;
    private String createDate;
    private Integer pageViews;
    private BasicVo subscription;
    private Boolean isSend;
    private Integer status;
    private String applyId;
    private List<BasicVo> forcePushList = new ArrayList<>();
    private List<FileVo> images = new ArrayList<>();
    private List<FileVo> files = new ArrayList<>();
}
