package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class DepartmentDropDown {
    private String label;
    private String value;
    private boolean isDepartment;
    private List<DepartmentDropDown> children;
    private List<UserDropDown> userDropDowns;

    public DepartmentDropDown(String label, String value) {
        this.label = label;
        this.value = value;
        this.isDepartment = true;
        this.children = new ArrayList<>();
        this.userDropDowns = new ArrayList<>();
    }

    public DepartmentDropDown(String label, String value, boolean isDepartment) {
        this.label = label;
        this.value = value;
        this.isDepartment = isDepartment;
        this.children = new ArrayList<>();
        this.userDropDowns = new ArrayList<>();
    }
    public DepartmentDropDown(String label, String value, List<DepartmentDropDown> children) {
        this.label = label;
        this.value = value;
        this.isDepartment = true;
        this.children = children;
        this.userDropDowns = new ArrayList<>();
    }
}
