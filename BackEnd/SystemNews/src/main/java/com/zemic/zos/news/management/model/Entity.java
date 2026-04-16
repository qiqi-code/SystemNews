package com.zemic.zos.news.management.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
@Data
public class Entity implements Serializable {

    public static final String FIELD_ID = "ID";
    public static final String FIELD_ORGID = "ORGID"; //单位Id
    public static final String FIELD_BINDID = "BINDID"; //BINDID
    public static final String FIELD_CREATEDATE = "CREATEDATE"; //创建时间
    public static final String FIELD_CREATEUSER = "CREATEUSER"; //创建人
    public static final String FIELD_UPDATEDATE = "UPDATEDATE"; //更新时间
    public static final String FIELD_UPDATEUSER = "UPDATEUSER"; //更新人
    public static final String FIELD_PROCESSDEFID = "PROCESSDEFID"; //流程ID
    public static final String FIELD_ISEND = "ISEND"; //ISEND

    private String id;
    private String orgId;
    private String bindId;
    private Date createDate;
    private String createUser;
    private Date updateDate;
    private String updateUser;
    private Integer isEnd;
}
