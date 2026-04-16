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
public class GroupSubscriptionModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSGROUPSUBSCRIPTION";
    public static final String FIELD_GROUPID = "GROUPID"; // 分组id
    public static final String FIELD_SUBSCRIPTIONID = "SUBSCRIPTIONID"; // 订阅号id
    public static final String FIELD_ISDELETE = "ISDELETE"; // 是否删除

    private String groupId;
    private String subscriptionId;
    private Integer isDelete;

    public static BO getGroupSubBO(GroupSubscriptionModel model) {
        BO rowData = new BO();
        rowData.set(GroupSubscriptionModel.FIELD_ID, UUIDGener.getUUID());
        rowData.set(GroupSubscriptionModel.FIELD_GROUPID, model.getGroupId());
        rowData.set(GroupSubscriptionModel.FIELD_SUBSCRIPTIONID, model.getSubscriptionId());
        rowData.set(GroupSubscriptionModel.FIELD_ISDELETE, model.getIsDelete());
        return rowData;
    }
}
