package com.zemic.zos.news.management.command;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsCommand implements Serializable {
    private String id;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "导语")
    private String introduction;

    @ApiModelProperty(value = "封面图片")
    private String image;

    @ApiModelProperty(value = "快讯正文")
    private String content;

    @ApiModelProperty(value = "附件")
    private String files;

    @ApiModelProperty(value = "发布人")
    private String publisher;

    @ApiModelProperty(value = "发布部门")
    private String publishDep;

    @ApiModelProperty(value = "发布时间")
    private String publishTime;

    @ApiModelProperty(value = "浏览量")
    private Integer pageViews;

    @ApiModelProperty(value = "订阅号id")
    private String subscriptionId;

    @ApiModelProperty(value = "是否发布")
    private Boolean isSend;

    @ApiModelProperty(value = "强制推送")
    private List<String> forcePush = new ArrayList<>();
}
