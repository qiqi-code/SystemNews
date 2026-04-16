package com.zemic.zos.news.management.enums;


import java.util.Arrays;

public enum ApprovalStatus implements BaseEnum {
    UnSubmit(0,"已取消"),
    UnApproval(1,"待审批"),
    InApproval(2,"审批中"),
    ApprovalPass(3,"审批通过"),
    ApprovalReject(4,"审批驳回");

    private final int code;
    private final String desc;

    ApprovalStatus(int code, String desc) {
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

    public static String getDescriptionByCode(Integer code){
        if(code == null){
            return null;
        }
        return Arrays.stream(ApprovalStatus.values()).filter(x -> code.equals(x.getCode())).findFirst().get().getDescription();
    }
}
