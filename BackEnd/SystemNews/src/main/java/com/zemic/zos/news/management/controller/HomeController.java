package com.zemic.zos.news.management.controller;

import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.bind.annotation.Controller;
import com.actionsoft.bpms.server.bind.annotation.Mapping;
import com.zemic.zos.news.management.web.HomeWeb;

@Controller
public class HomeController {

    @Mapping("com.awspaas.user.apps.systemnews_home")
    public String openHome(UserContext uc, String type) {
        HomeWeb devDemoWeb = new HomeWeb(uc);
        return devDemoWeb.openHome();
    }

    @Mapping("com.awspaas.user.apps.vehiclemanagement_driver_list")
    public String driverList(UserContext uc) {
        HomeWeb devDemoWeb = new HomeWeb(uc);
        return devDemoWeb.openHome();
    }

}
