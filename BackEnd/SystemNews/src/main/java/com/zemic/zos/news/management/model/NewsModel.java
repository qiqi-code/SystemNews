package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.StringUtils;

@EqualsAndHashCode(callSuper = true)
@Data
public class NewsModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSNEW";
    public static final String FIELD_TITLE = "TITLE"; // 标题
    public static final String FIELD_INTRODUCTION = "INTRODUCTION"; // 导语
    public static final String FIELD_IMAGE = "IMAGE"; // 封面图片
    public static final String FIELD_CONTENT = "CONTENT"; // 内容
    public static final String FIELD_FILES = "FILES"; // 附件
    public static final String FIELD_PUBLISHER = "PUBLISHER"; // 发布人
    public static final String FIELD_PUBLISHDEP = "PUBLISHDEP"; // 发布部门
    public static final String FIELD_PUBLISHTIME = "PUBLISHTIME"; // 发布时间
    public static final String FIELD_PAGEVIEWS = "PAGEVIEWS"; // 浏览量
    public static final String FIELD_ISDELETE = "ISDELETE"; // 是否删除
    public static final String FIELD_SUBSCRIPTIONID = "SUBSCRIPTIONID"; // 订阅号id
    public static final String FIELD_ISSEND = "ISSEND"; // 是否发布
    public static final String FIELD_PUBLISHSCOPE = "PUBLISHSCOPE"; // 发布范围
    public static final String FIELD_FORCEPUSH = "FORCEPUSH"; // 强制推送

    private String title;
    private String introduction;
    private String image;
    private String content;
    private String files;
    private String publisher;
    private String publishDep;
    private String publishTime;
    private Integer pageViews;
    private Integer isDelete;
    private String subscriptionId;
    private Integer isSend;
    private String forcePush;

    public static BO getNewsModelBO(NewsModel newsModel) {
        BO rowData = new BO();
        if (StringUtils.isEmpty(newsModel.getId())) {
            rowData.set(FIELD_ID, UUIDGener.getUUID());
        } else {
            //文件关联的
            rowData.set(FIELD_ID, newsModel.getId());
        }
        rowData.set(NewsModel.FIELD_TITLE, newsModel.getTitle());
        rowData.set(NewsModel.FIELD_INTRODUCTION, newsModel.getIntroduction());
        rowData.set(NewsModel.FIELD_IMAGE, newsModel.getImage());
        rowData.set(NewsModel.FIELD_CONTENT, newsModel.getContent());
        rowData.set(NewsModel.FIELD_FILES, newsModel.getFiles());
        rowData.set(NewsModel.FIELD_PUBLISHER, newsModel.getPublisher());
        rowData.set(NewsModel.FIELD_PUBLISHDEP, newsModel.getPublishDep());
        rowData.set(NewsModel.FIELD_PUBLISHTIME, newsModel.getPublishTime());
        rowData.set(NewsModel.FIELD_PAGEVIEWS, newsModel.getPageViews());
        rowData.set(NewsModel.FIELD_ISDELETE, newsModel.getIsDelete());
        rowData.set(NewsModel.FIELD_SUBSCRIPTIONID, newsModel.getSubscriptionId());
        rowData.set(NewsModel.FIELD_ISSEND, newsModel.getIsSend());
        rowData.set(NewsModel.FIELD_FORCEPUSH, newsModel.getForcePush());
        return rowData;
    }
}
