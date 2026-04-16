package com.zemic.zos.news.management.model;

import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.sdk.local.SDK;
import lombok.Data;

@Data
public class ApprovalAuthorityModel extends Entity {
    private static final long serialVersionUID = 1L;
    public static final String DATABASE_ENTITY = "BO_EU_APPROVALAUTHORITY";
    public static final String FIELD_ID = "ID";
    public static final String FIELD_APPROVALUSER = "APPROVALUSER";//审批人
    public static final String FIELD_APPROVALTYPE = "APPROVALTYPE";//审批类型
    public static final String FIELD_APPROVALLEVEL = "APPROVALLEVEL";//审批级
    public static final String FIELD_DEPARTMENT = "DEPARTMENT";//审批级

    private String id;
    private String approvalUser;
    private String approvalType;
    private Integer approvalLevel;
    private String department;


    /**
     * 取工号
     * @return String
     */
    public String getApprovalUserCode(){
        UserModel userModel = SDK.getORGAPI().getUser(this.approvalUser);
        if(userModel != null){
            return userModel.getUserNo();
        }
        return null;
    }
}
