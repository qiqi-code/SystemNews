package com.zemic.zos.news.management.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SystemPermissionModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_VM_SYSTEMPERMISSION";
    public static final String FIELD_ORIGINALORGANIZATION = "ORIGINALORGANIZATION"; //原始单位
    public static final String FIELD_AUTHORIZEDORIGANIAZTION = "AUTHORIZEDORIGANIAZTION"; //授权单位

    private String originalOrganization;
    private String authorizedOrganization;

}
