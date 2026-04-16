package com.zemic.zos.news.management.model;

import lombok.Data;

@Data
public class SubscriptionAccountModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_SYSSUBSCRIPTIONACCOUNT";
    public static final String FIELD_NAME = "NAME"; //名称
    public static final String FIELD_DETAIL = "DETAIL"; //描述
    public static final String FIELD_FILES = "FILES"; // 图标
    public static final String FIELD_CREATER = "CREATER"; //创建人
    public static final String FIELD_CREATEDATETIME = "CREATEDATETIME"; //创建时间
    public static final String FIELD_ISDELETE = "ISDELETE"; //是否删除

    private String name;
    private String detail;
    private String files;
    private String creater;
    private String createDatetime;
    private Integer isDelete;

}
