package com.zemic.zos.news.management.plugin;

import com.actionsoft.apps.listener.PluginListener;
import com.actionsoft.apps.resource.AppContext;
import com.actionsoft.apps.resource.plugin.profile.AWSPluginProfile;
import com.actionsoft.apps.resource.plugin.profile.AppExtensionProfile;
import com.actionsoft.apps.resource.plugin.profile.DCPluginProfile;
import com.zemic.zos.news.management.constant.SystemNewsConstant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Plugins implements PluginListener {
    @Override
    public List<AWSPluginProfile> register(AppContext appContext) {
        List<AWSPluginProfile> results = new ArrayList<>();
        results.add(new DCPluginProfile(SystemNewsConstant.RepositoryName, VmAppFileProcessor.class.getName(), "快讯管理文件", false));
        // 注册应用扩展点
        Map<String, Object> params3 = new HashMap<String, Object>();
        params3.put("applicationName", SystemNewsConstant.APP_Name);
        params3.put("behaviorClass", VehicleManagementBehavior.class.getName());
        results.add(new AppExtensionProfile(SystemNewsConstant.APP_Name, "aslp://com.actionsoft.apps.workbench/registerEAIBehavior", params3));
//        Map<String, Object> params1 = new HashMap<String, Object>();
//        params1.put("systemName", SystemNewsConstant.APP_Name);
//        params1.put("icon", "../apps/com.actionsoft.apps.poc.plugin/img/icon96.png");
//        params1.put("formatter", MyFormatter.class.getName());
//        results.add(new AppExtensionProfile(MyFormatter.DEMO_NAME, "aslp://com.actionsoft.apps.notification/registerApp", params1));
        return results;
    }
}
