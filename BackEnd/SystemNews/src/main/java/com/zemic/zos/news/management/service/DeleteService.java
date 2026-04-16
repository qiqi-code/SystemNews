package com.zemic.zos.news.management.service;

import com.actionsoft.sdk.local.SDK;
import com.zemic.zos.news.management.dao.*;
import com.zemic.zos.news.management.model.*;

public class DeleteService {
    private SubscriptionGroupDao subscriptionGroupDao;
    private GroupSubscriptionDao groupSubscriptionDao;
    private GroupUserDao groupUserDao;
    private SubscriptionDao subscriptionDao;
    private NewsDao newsDao;
    private NewPushDao newPushDao;
    private SubscriptionAccountDao subscriptionAccountDao;

    public DeleteService() {
        this.subscriptionGroupDao = new SubscriptionGroupDao();
        this.groupSubscriptionDao = new GroupSubscriptionDao();
        this.groupUserDao = new GroupUserDao();
        this.subscriptionDao = new SubscriptionDao();
        this.newsDao = new NewsDao();
        this.newPushDao = new NewPushDao();
        this.subscriptionAccountDao = new SubscriptionAccountDao();
    }

    public void deleteData() {
        subscriptionGroupDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(SubscriptionGroupModel.DATABASE_ENTITY, model.getId());
        });
        groupSubscriptionDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(GroupSubscriptionModel.DATABASE_ENTITY, model.getId());
        });
        groupUserDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(GroupUserModel.DATABASE_ENTITY, model.getId());
        });
        subscriptionDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(SubscriptionModel.DATABASE_ENTITY, model.getId());
        });
        newsDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(NewsModel.DATABASE_ENTITY, model.getId());
        });
        newPushDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(NewPushModel.DATABASE_ENTITY, model.getId());
        });
        subscriptionAccountDao.queryDeleteDate().forEach(model -> {
            SDK.getBOAPI().remove(SubscriptionAccountModel.DATABASE_ENTITY, model.getId());
        });
        System.out.println("数据已清除-----");
    }
}
