package com.zemic.zos.news.management.model;

import lombok.Data;

import java.util.Date;
@Data
public class DriverModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_DRIVER";
    public static final String FIELD_CREATOR = "CREATOR"; //添加人
    public static final String FIELD_NAME = "NAME"; //名称
    public static final String FIELD_CODE = "CODE"; //工号
    public static final String FIELD_DEPARTMENT = "DEPARTMENT"; //部门
    public static final String FIELD_LICENSETYPE = "LICENSETYPE"; //驾驶证类型
    public static final String FIELD_GETTIME = "GETTIME"; //取证时间
    //    public static final String FIELD_VEHICLE = "VEHICLE"; //联系人手机
    public static final String FIELD_REMARK = "REMARK"; //备注
    public static final String FIELD_CONTACTPHONE = "CONTACTPHONE";
    private String creator;
    private String name;
    private String code;
    private String department;
    private String licenseType;
    private Date getTime;
    private String remark;
    private String contactPhone;
}
