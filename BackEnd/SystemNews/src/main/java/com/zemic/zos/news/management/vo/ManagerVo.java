package com.zemic.zos.news.management.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ManagerVo {
    private String id;
    private String manager;
    private String managerName;

    public ManagerVo(String manager, String managerName) {
        this.manager = manager;
        this.managerName = managerName;
    }
}
