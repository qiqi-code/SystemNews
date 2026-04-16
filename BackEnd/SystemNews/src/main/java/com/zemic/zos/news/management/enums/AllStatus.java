package com.zemic.zos.news.management.enums;

import java.util.Arrays;

public enum AllStatus implements BaseEnum {
    UnSubmit(0, "已取消"),
    UnApproval(1, "待审批"),
    InApproval(2, "审批中"),
    ApprovalPass(3, "审批通过"),
    ApprovalReject(4, "审批驳回"),
    UnDispatch(5, "待调度"),
    UnDeparture(6, "待出车"),
    InDeparture(7, "出车中"),
    CompleteDeparture(8, "出车完成"),

    CancelDispatch(9, "调度终止");


    private final int code;
    private final String desc;

    AllStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getDescription() {
        return desc;
    }

    public static String getDescriptionByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(AllStatus.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }

}
