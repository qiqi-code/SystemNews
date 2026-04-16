package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.util.UUIDGener;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewPushModel extends Entity {
    private static final long serialVersionUID = 1L;

    public static final String DATABASE_ENTITY = "BO_EU_SYSNEWPUSH";
    public static final String FIELD_NEWID = "NEWID"; // 快讯id
    public static final String FIELD_RECEIVER = "RECEIVER"; // 接收人
    public static final String FIELD_ISDELETE = "ISDELETE"; // 是否删除

    private String newId;
    private String receiver;
    private Integer isDelete;

    public static List<BO> getNewPushModelBO(List<NewPushModel> newPushModels) {
        return newPushModels.stream().map(model -> {
            BO rowData = new BO();
            if (StringUtils.isEmpty(model.getId())) {
                rowData.set(FIELD_ID, UUIDGener.getUUID());
            } else {
                //文件关联的
                rowData.set(FIELD_ID, model.getId());
            }
            rowData.set(NewPushModel.FIELD_NEWID, model.getNewId());
            rowData.set(NewPushModel.FIELD_RECEIVER, model.getReceiver());
            rowData.set(NewPushModel.FIELD_ISDELETE, model.getIsDelete());
            return rowData;
        }).collect(Collectors.toList());
    }
}
