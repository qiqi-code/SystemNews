package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoVo {

    private String userName;
    private String userNo;
    private String orgName;
    private List<String> departments;
    private String mobile;
    private String userPhoto;
    private String userInfo;
    private String driver;
    private Boolean isManager;
    private List<DropDownVo> userDepartments;
}
