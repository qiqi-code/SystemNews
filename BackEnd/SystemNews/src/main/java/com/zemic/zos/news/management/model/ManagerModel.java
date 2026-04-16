package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
public class ManagerModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSMANAGER";
    public static final String FIELD_MANAGER = "MANAGER"; // 管理员
    public static final String FIELD_ISDELETE = "ISDELETE"; // 是否删除

    private String manager;
    private Integer isDelete;

    public static List<BO> getManagerModelBO(List<ManagerModel> managerModelList) {
        return managerModelList.stream().map(model -> {
            BO rowData = new BO();
            rowData.set(FIELD_ID, UUIDGener.getUUID());
            rowData.set(ManagerModel.FIELD_MANAGER, model.getManager());
            rowData.set(ManagerModel.FIELD_ISDELETE, model.getIsDelete());
            return rowData;
        }).collect(Collectors.toList());
    }
}
