package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.command.SubscriptionAccountCommand;
import com.zemic.zos.news.management.dao.*;
import com.zemic.zos.news.management.enums.Status;
import com.zemic.zos.news.management.enums.SubscriptionStatus;
import com.zemic.zos.news.management.model.*;
import com.zemic.zos.news.management.vo.*;
import jodd.jtx.meta.Transaction;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class SubscriptionAccountService {

    private final SubscriptionAccountDao subscriptionAccountDao;
    private final UserContext userContext;
    private final NewsDao newsDao;
    private final SubscriptionDao subscriptionDao;
    private final NewPushDao newPushDao;
    private final GroupSubscriptionDao groupSubscriptionDao;
    private final SubscriptionGroupDao subscriptionGroupDao;

    public SubscriptionAccountService(UserContext userContext) {
        this.userContext = userContext;
        this.subscriptionAccountDao = new SubscriptionAccountDao();
        this.newsDao = new NewsDao();
        this.subscriptionDao = new SubscriptionDao();
        this.newPushDao = new NewPushDao();
        this.groupSubscriptionDao = new GroupSubscriptionDao();
        this.subscriptionGroupDao = new SubscriptionGroupDao();
    }

    @Transaction
    public void create(SubscriptionAccountCommand command) {
        SubscriptionAccountModel model = new SubscriptionAccountModel();
        BeanUtils.copyProperties(command, model);
        model.setFiles(command.getIcon());
        model.setCreater(userContext.getUID());
        model.setCreateDatetime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        model.setIsDelete(Status.Active.getCode());
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(command, conn);
            BO subAccountBO = getSubscriptionAccountBO(model);
            SDK.getBOAPI().createDataBO(SubscriptionAccountModel.DATABASE_ENTITY, subAccountBO, userContext, conn);
            if (CollectionUtils.isNotEmpty(command.getGroupIds())) {
                List<BO> groupSubBoList = command.getGroupIds().stream().map(it -> {
                    GroupSubscriptionModel groupSubModel = new GroupSubscriptionModel(it, subAccountBO.getId(), Status.Active.getCode());
                    return GroupSubscriptionModel.getGroupSubBO(groupSubModel);
                }).collect(Collectors.toList());
                if (!groupSubBoList.isEmpty()) {
                    SDK.getBOAPI().createDataBO(GroupSubscriptionModel.DATABASE_ENTITY, groupSubBoList, userContext, conn);
                }
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    private BO getSubscriptionAccountBO(SubscriptionAccountModel model) {
        BO rowData = new BO();
        rowData.set(SubscriptionAccountModel.FIELD_ID, model.getId());
        rowData.set(SubscriptionAccountModel.FIELD_NAME, model.getName());
        rowData.set(SubscriptionAccountModel.FIELD_DETAIL, model.getDetail());
        rowData.set(SubscriptionAccountModel.FIELD_FILES, model.getFiles());
        rowData.set(SubscriptionAccountModel.FIELD_CREATER, model.getCreater());
        rowData.set(SubscriptionAccountModel.FIELD_CREATEDATETIME, model.getCreateDatetime());
        rowData.set(SubscriptionAccountModel.FIELD_CREATEUSER, model.getCreateUser());
        rowData.set(SubscriptionAccountModel.FIELD_CREATEDATE, model.getCreateDate());
        rowData.set(SubscriptionAccountModel.FIELD_ISDELETE, model.getIsDelete());
        return rowData;
    }

    @Transaction
    public void update(SubscriptionAccountCommand command) {
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(command, conn);
            SubscriptionAccountModel model = subscriptionAccountDao.queryById(command.getId());
            if (model == null) {
                throw new AWSDataAccessException(ErrorMessage.DataNotExist);
            }
            Timestamp time = new Timestamp(new Date().getTime());
            model.setName(command.getName());
            model.setDetail(command.getDetail());
            model.setFiles(command.getIcon());
            model.setIsDelete(Status.Active.getCode());
            model.setUpdateDate(time);
            model.setUpdateUser(userContext.getUID());
            subscriptionAccountDao.update(model);

            List<GroupSubscriptionModel> groupSubModels = groupSubscriptionDao.queryBySubAccountId(command.getId());
            groupSubModels.forEach(item -> {
                item.setIsDelete(Status.Delete.getCode());
                item.setUpdateUser(userContext.getUID());
                item.setUpdateDate(time);
                groupSubscriptionDao.update(item);
            });
            if (CollectionUtils.isNotEmpty(command.getGroupIds())) {
                List<BO> groupSubBoList = command.getGroupIds().stream().map(it -> {
                    GroupSubscriptionModel groupSubModel = new GroupSubscriptionModel(it, command.getId(), Status.Active.getCode());
                    return GroupSubscriptionModel.getGroupSubBO(groupSubModel);
                }).collect(Collectors.toList());
                if (!groupSubBoList.isEmpty()) {
                    SDK.getBOAPI().createDataBO(GroupSubscriptionModel.DATABASE_ENTITY, groupSubBoList, userContext, conn);
                }
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    @Transaction
    public void deleteSubscriptionAccount(String id) {
        SubscriptionAccountModel subscriptionAccountModel = subscriptionAccountDao.queryById(id);
        if (subscriptionAccountModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        subscriptionAccountModel.setIsDelete(Status.Delete.getCode());
        subscriptionAccountModel.setUpdateDate(time);
        subscriptionAccountModel.setUpdateUser(userContext.getUID());
        subscriptionAccountDao.update(subscriptionAccountModel);
        List<NewsModel> newsModels = newsDao.queryBySubscriptionId(id);
        newsModels.forEach(model -> {
            model.setIsDelete(Status.Delete.getCode());
            model.setUpdateDate(time);
            model.setUpdateUser(userContext.getUID());
            newsDao.update(model);
        });
        List<String> newsIds = newsModels.stream().map(NewsModel::getId).collect(Collectors.toList());
        if (!newsIds.isEmpty()) {
            List<NewPushModel> newPushModelList = newPushDao.queryNewPushByNewId(newsIds);
            newPushModelList.forEach(model -> {
                model.setIsDelete(Status.Delete.getCode());
                model.setUpdateDate(time);
                model.setUpdateUser(userContext.getUID());
                newPushDao.update(model);
            });
        }
        List<SubscriptionModel> subscriptionModels = subscriptionDao.queryBySubscriptionId(id);
        subscriptionModels.forEach(model -> {
            model.setIsDelete(Status.Delete.getCode());
            model.setUpdateDate(time);
            model.setUpdateUser(userContext.getUID());
            subscriptionDao.update(model);
        });
    }


    public List<SubscriptionAccountDropDownVo> querySubscriptionAccountDropdown() {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        CommonService commonService = new CommonService();
        List<String> authOrgIds = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<SubscriptionAccountModel> subscriptionAccounts = subscriptionAccountDao.queryAllSubscriptionAccounts(authOrgIds);
        List<GroupSubscriptionModel> groupSubscriptionModels = groupSubscriptionDao.queryAllModel(authOrgIds);
        List<SubscriptionGroupModel> subGroupModels = subscriptionGroupDao.queryAllSubscriptionGroups(authOrgIds);
        return subscriptionAccounts.stream().map(x -> {
            List<String> groupNames = new ArrayList<>();
            SubscriptionAccountDropDownVo vo = new SubscriptionAccountDropDownVo(x.getId(), x.getName(), x.getCreateDatetime(), x.getCreater());
            vo.setCreaterName(commonService.getUserName(vo.getCreater()));
            if (CollectionUtils.isNotEmpty(groupSubscriptionModels)) {
                groupSubscriptionModels.stream().filter(fil -> Objects.equals(fil.getSubscriptionId(), x.getId())).forEach(model -> {
                    subGroupModels.stream().filter(fil -> Objects.equals(fil.getId(), model.getGroupId())).findFirst().ifPresent(item -> groupNames.add(item.getGroupName()));
                });
            }
            vo.setGroupNames(String.join("、", groupNames));
            return vo;
        }).collect(Collectors.toList());
    }


    public PageVo<SubscriptionAccountVo> querySubscriptionAccountByPage(String currentPage, String pageSize, String search) {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        CommonService commonService = new CommonService();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        List<SubscriptionAccountModel> subscriptionAccounts = subscriptionAccountDao.querySubscriptionAccountByPage(startNum, endNum, authorizedOrganizations, search);
        List<GroupSubscriptionModel> groupSubscriptionModels = groupSubscriptionDao.queryAllModel(authorizedOrganizations);
        List<SubscriptionGroupModel> subGroupModels = subscriptionGroupDao.queryAllSubscriptionGroups(authorizedOrganizations);
        List<SubscriptionAccountVo> results = subscriptionAccounts.stream().map(x -> {
            SubscriptionAccountVo vo = new SubscriptionAccountVo();
            BeanUtils.copyProperties(x, vo);
            vo.setCreaterName(commonService.getUserName(x.getCreater()));
            vo.setCreateDatetime(x.getCreateDatetime().endsWith(".0") ? x.getCreateDatetime().replace(".0", "") : x.getCreateDatetime());
            vo.setIcon(x.getFiles());
            vo.setFiles(commonService.getFileVo(x.getFiles(), x.getId(), SubscriptionAccountModel.FIELD_FILES));
            List<BasicVo> groupList = groupSubscriptionModels.stream().filter(fil -> Objects.equals(fil.getSubscriptionId(), x.getId())).map(model -> {
                BasicVo basicVo = new BasicVo();
                basicVo.setId(model.getGroupId());
                subGroupModels.stream().filter(fil -> Objects.equals(fil.getId(), model.getGroupId())).findFirst().ifPresent(item -> basicVo.setName(item.getGroupName()));
                return basicVo;
            }).collect(Collectors.toList());
            vo.setGroupList(groupList);
            return vo;
        }).collect(Collectors.toList());
        int total = subscriptionAccountDao.querySubscriptionAccountCount(authorizedOrganizations, search);
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), total, results);
    }

    public SubscriptionAccountVo querySubscriptionAccountById(String id) {
        SubscriptionAccountModel subscriptionAccountModel = subscriptionAccountDao.queryById(id);
        if (subscriptionAccountModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        SubscriptionAccountVo subscriptionAccountVo = new SubscriptionAccountVo();
        BeanUtils.copyProperties(subscriptionAccountModel, subscriptionAccountVo);
        CommonService commonService = new CommonService();
        subscriptionAccountVo.setCreaterName(commonService.getUserName(subscriptionAccountVo.getCreater()));
        return subscriptionAccountVo;
    }

    public List<SubscriptionStatVo> queryStat(String search, String statDate) {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        List<String> authOrgId = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<SubscriptionStatVo> statVos = subscriptionAccountDao.queryStatList(authOrgId, search, statDate);
        Map<String, List<SubscriptionStatVo>> subStatMap = statVos.stream().collect(Collectors.groupingBy(SubscriptionStatVo::getId));
        List<SubscriptionStatVo> voList = new ArrayList<>();
        subStatMap.forEach((key, values) -> {
            SubscriptionStatVo vo = new SubscriptionStatVo();
            vo.setId(key);
            vo.setName(values.get(0).getName());
            long subscribeCount = values.stream().filter(fil -> Objects.equals(fil.getStatus(), SubscriptionStatus.Subscription.getCode())).count();
            long cancelSubscribeCount = values.stream().filter(fil -> Objects.equals(fil.getStatus(), SubscriptionStatus.UnSubscription.getCode())).count();
            vo.setSubscribeCount((int) subscribeCount);
            vo.setCancelSubscribeCount((int) cancelSubscribeCount);
            voList.add(vo);
        });
        return voList;
    }

    private void validate(SubscriptionAccountCommand command, Connection connection) {
        List<Object> param = new ArrayList<>();
        StringBuilder whereClause = new StringBuilder();
        if (StringUtils.isEmpty(command.getName())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionAccountNameNotBeNULL);
        }
        if (StringUtils.isEmpty(command.getDetail())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionAccountDetailNotBeNULL);
        }

        whereClause.append("ISDELETE = 0 AND Name = ? ");
        param.add(command.getName());
        if (!StringUtils.isEmpty(command.getId())) {
            whereClause.append("AND ID <> ? ");
            param.add(command.getId());
        }
        List<String> subscriptionAccounts = subscriptionAccountDao.queryIdListBy(connection, whereClause.toString(), param.toArray());
        if (!CollectionUtils.isEmpty(subscriptionAccounts)) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionAccountIsExist);
        }
    }

}
