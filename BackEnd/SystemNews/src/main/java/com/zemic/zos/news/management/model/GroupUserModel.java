package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupUserModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSGROUPUSER";
    public static final String FIELD_GROUPID = "GROUPID"; // 分组id
    public static final String FIELD_USERID = "USERID"; // 分组用户id
    public static final String FIELD_DEPARTMENTID = "DEPARTMENTID"; // 用户部门id
    public static final String FIELD_ORGANIZEID = "ORGANIZEID"; // 用户单位id
    public static final String FIELD_ISDELETE = "ISDELETE"; // 是否删除

    private String groupId;
    private String userId;
    private String departmentId;
    private String organizeId;
    private Integer isDelete;

    public static BO getGroupUserBO(GroupUserModel model) {
        BO rowData = new BO();
        rowData.set(GroupUserModel.FIELD_ID, UUIDGener.getUUID());
        rowData.set(GroupUserModel.FIELD_GROUPID, model.getGroupId());
        rowData.set(GroupUserModel.FIELD_USERID, model.getUserId());
        rowData.set(GroupUserModel.FIELD_DEPARTMENTID, model.getDepartmentId());
        rowData.set(GroupUserModel.FIELD_ORGANIZEID, model.getOrganizeId());
        rowData.set(GroupUserModel.FIELD_ISDELETE, model.getIsDelete());
        return rowData;
    }
}
