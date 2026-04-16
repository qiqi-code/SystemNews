package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.command.SubscriptionGroupCommand;
import com.zemic.zos.news.management.dao.*;
import com.zemic.zos.news.management.enums.Status;
import com.zemic.zos.news.management.enums.SubscriptionStatus;
import com.zemic.zos.news.management.model.*;
import com.zemic.zos.news.management.vo.BasicVo;
import com.zemic.zos.news.management.vo.SubscriptionGroupDropDownVo;
import com.zemic.zos.news.management.vo.SubscriptionGroupVo;
import jodd.jtx.meta.Transaction;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

public class SubscriptionGroupService {

    SubscriptionGroupDao subscriptionGroupDao;
    SubscriptionAccountDao subscriptionAccountDao;
    UserContext userContext;
    SubscriptionDao subscriptionDao;
    SystemPermissionDao systemPermissionDao;
    GroupSubscriptionDao groupSubscriptionDao;
    GroupUserDao groupUserDao;

    public SubscriptionGroupService(UserContext userContext) {
        this.userContext = userContext;
        this.subscriptionGroupDao = new SubscriptionGroupDao();
        this.subscriptionAccountDao = new SubscriptionAccountDao();
        this.subscriptionDao = new SubscriptionDao();
        this.systemPermissionDao = new SystemPermissionDao();
        this.groupSubscriptionDao = new GroupSubscriptionDao();
        this.groupUserDao = new GroupUserDao();
    }

    @Transaction
    public void create(SubscriptionGroupCommand command) {
        List<String> authOrgList = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        SubscriptionGroupModel model = new SubscriptionGroupModel();
        BeanUtils.copyProperties(command, model);
        model.setIsDelete(Status.Active.getCode());
        Connection conn = null;
        try {
            conn = DBSql.open();
            validate(command, conn);
            List<String> groupSubIds = new ArrayList<>();
            List<String> groupUserIds = new ArrayList<>();
            if (!StringUtils.isEmpty(command.getSubscriptionAccounts())) {
                groupSubIds.addAll(Arrays.asList(command.getSubscriptionAccounts().split(",")));
            }
            if (!StringUtils.isEmpty(command.getSubscribers())) {
                groupUserIds.addAll(Arrays.asList(command.getSubscribers().split(",")));
            }
            BO groupBO = getSubscriptionGroupBO(model);
            List<GroupSubscriptionModel> groupSubList = groupSubIds.stream()
                    .map(subId -> new GroupSubscriptionModel(groupBO.getId(), subId, Status.Active.getCode())).collect(Collectors.toList());
            List<BO> groupSubBoList = groupSubList.stream().map(GroupSubscriptionModel::getGroupSubBO).collect(Collectors.toList());

            List<GroupUserModel> groupUserModelList = groupUserIds.stream()
                    .map(userId -> new GroupUserModel(groupBO.getId(), userId, null, null, Status.Active.getCode()))
                    .collect(Collectors.toList());
            List<BO> groupUserBoList = groupUserModelList.stream().map(GroupUserModel::getGroupUserBO).collect(Collectors.toList());

            List<BO> boList = getSubBoList(authOrgList, groupSubIds, groupUserIds);
            SDK.getBOAPI().createDataBO(SubscriptionGroupModel.DATABASE_ENTITY, groupBO, userContext, conn);
            if (!groupSubIds.isEmpty() && !groupUserIds.isEmpty() && !boList.isEmpty()) {
                SDK.getBOAPI().createDataBO(SubscriptionModel.DATABASE_ENTITY, boList, userContext, conn);
            }
            if (!groupSubBoList.isEmpty()) {
                SDK.getBOAPI().createDataBO(GroupSubscriptionModel.DATABASE_ENTITY, groupSubBoList, userContext, conn);
            }
            if (!groupUserBoList.isEmpty()) {
                SDK.getBOAPI().createDataBO(GroupUserModel.DATABASE_ENTITY, groupUserBoList, userContext, conn);
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    private List<BO> getSubBoList(List<String> authOrgList, List<String> groupSubIds, List<String> groupUserIds) {
        Timestamp time = new Timestamp(new Date().getTime());
        List<SubscriptionModel> subscriptionModels = subscriptionDao.queryAllSubscriptions(authOrgList);
        Map<String, List<String>> userIdToAccountIdsMap = subscriptionModels.stream()
                .collect(Collectors.groupingBy(SubscriptionModel::getUserId, Collectors.mapping(SubscriptionModel::getAccountId, Collectors.toList())));
        Map<String, List<String>> result = new HashMap<>();
        for (String userId : groupUserIds) {
            List<String> accountIdsForUser = userIdToAccountIdsMap.getOrDefault(userId, Collections.emptyList());
            if (accountIdsForUser.isEmpty()) {
                result.put(userId, groupSubIds);
            } else {
                List<String> invalidAccountIds = new ArrayList<>();
                for (String groupSubId : groupSubIds) {
                    if (!accountIdsForUser.contains(groupSubId)) {
                        invalidAccountIds.add(groupSubId);
                    }
                }
                if (!invalidAccountIds.isEmpty()) {
                    result.put(userId, invalidAccountIds);
                }
            }
        }
        List<BO> boList = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : result.entrySet()) {
            for (String accountId : entry.getValue()) {
                SubscriptionModel subscriptionModel = new SubscriptionModel();
                subscriptionModel.setAccountId(accountId);
                subscriptionModel.setUserId(entry.getKey());
                subscriptionModel.setSubscribeApplyTime(time);
                subscriptionModel.setSubscribeTime(time);
                subscriptionModel.setStatus(SubscriptionStatus.Subscription.getCode());
                subscriptionModel.setIsDelete(Status.Active.getCode());
                BO subscriptionBO = SubscriptionModel.getSubscriptionBO(subscriptionModel);
                boList.add(subscriptionBO);
            }
        }
        return boList;
    }

    private BO getSubscriptionGroupBO(SubscriptionGroupModel subscriptionGroupModel) {
        BO rowData = new BO();
        rowData.set(SubscriptionGroupModel.FIELD_ID, UUIDGener.getUUID());
        rowData.set(SubscriptionGroupModel.FIELD_GROUPNAME, subscriptionGroupModel.getGroupName());
        rowData.set(SubscriptionGroupModel.FIELD_SUBSCRIBERS, subscriptionGroupModel.getSubscribers());
        rowData.set(SubscriptionGroupModel.FIELD_SUBSCRIPTIONACCOUNTS, subscriptionGroupModel.getSubscriptionAccounts());
        rowData.set(SubscriptionGroupModel.FIELD_CREATEUSER, subscriptionGroupModel.getCreateUser());
        rowData.set(SubscriptionGroupModel.FIELD_CREATEDATE, subscriptionGroupModel.getCreateDate());
        rowData.set(SubscriptionGroupModel.FIELD_ISDELETE, subscriptionGroupModel.getIsDelete());
        return rowData;
    }

    @Transaction
    public void update(SubscriptionGroupCommand command) {
        List<String> authOrgList = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        SubscriptionGroupModel groupModel = subscriptionGroupDao.queryById(command.getId());
        if (groupModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        groupModel.setGroupName(command.getGroupName());
        groupModel.setSubscribers(command.getSubscribers());
        groupModel.setSubscriptionAccounts(command.getSubscriptionAccounts());
        groupModel.setUpdateDate(time);
        groupModel.setUpdateUser(userContext.getUID());
        groupModel.setIsDelete(Status.Active.getCode());
        subscriptionGroupDao.update(groupModel);

        List<GroupSubscriptionModel> groupSubModels = groupSubscriptionDao.queryByGroupId(command.getId());
        Optional.ofNullable(groupSubModels).ifPresent(item -> {
            item.forEach(model -> {
                model.setIsDelete(Status.Delete.getCode());
                model.setUpdateDate(time);
                model.setUpdateUser(userContext.getUID());
                groupSubscriptionDao.update(model);
            });
        });
        List<GroupUserModel> groupUserModels = groupUserDao.queryByGroupId(command.getId());
        Optional.ofNullable(groupUserModels).ifPresent(item -> {
            item.forEach(model -> {
                model.setIsDelete(Status.Delete.getCode());
                model.setUpdateDate(time);
                model.setUpdateUser(userContext.getUID());
                groupUserDao.update(model);
            });
        });

        List<String> groupSubIds = new ArrayList<>();
        List<String> groupUserIds = new ArrayList<>();
        if (!StringUtils.isEmpty(command.getSubscriptionAccounts())) {
            groupSubIds.addAll(Arrays.asList(command.getSubscriptionAccounts().split(",")));
        }
        if (!StringUtils.isEmpty(command.getSubscribers())) {
            groupUserIds.addAll(Arrays.asList(command.getSubscribers().split(",")));
        }
        List<GroupSubscriptionModel> groupSubList = groupSubIds.stream()
                .map(subId -> new GroupSubscriptionModel(groupModel.getId(), subId, Status.Active.getCode())).collect(Collectors.toList());
        List<BO> groupSubBoList = groupSubList.stream().map(GroupSubscriptionModel::getGroupSubBO).collect(Collectors.toList());

        List<GroupUserModel> groupUserModelList = groupUserIds.stream()
                .map(userId -> new GroupUserModel(groupModel.getId(), userId, null, null, Status.Active.getCode()))
                .collect(Collectors.toList());
        List<BO> groupUserBoList = groupUserModelList.stream().map(GroupUserModel::getGroupUserBO).collect(Collectors.toList());

        List<BO> boList = getSubBoList(authOrgList, groupSubIds, groupUserIds);
        Connection conn = null;
        try {
            conn = DBSql.open();
            if (!groupSubIds.isEmpty() && !groupUserIds.isEmpty() && !boList.isEmpty()) {
                SDK.getBOAPI().createDataBO(SubscriptionModel.DATABASE_ENTITY, boList, userContext, conn);
            }
            if (!groupSubBoList.isEmpty()) {
                SDK.getBOAPI().createDataBO(GroupSubscriptionModel.DATABASE_ENTITY, groupSubBoList, userContext, conn);
            }
            if (!groupUserBoList.isEmpty()) {
                SDK.getBOAPI().createDataBO(GroupUserModel.DATABASE_ENTITY, groupUserBoList, userContext, conn);
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    @Transaction
    public void deleteSubscriptionGroup(String id) {
        SubscriptionGroupModel subscriptionGroupModel = subscriptionGroupDao.queryById(id);
        if (subscriptionGroupModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        subscriptionGroupModel.setIsDelete(Status.Delete.getCode());
        subscriptionGroupModel.setUpdateDate(time);
        subscriptionGroupModel.setUpdateUser(userContext.getUID());
        subscriptionGroupDao.update(subscriptionGroupModel);

        List<GroupSubscriptionModel> groupSubModels = groupSubscriptionDao.queryByGroupId(id);
        Optional.ofNullable(groupSubModels).ifPresent(item -> {
            item.forEach(model -> {
                model.setIsDelete(Status.Delete.getCode());
                model.setUpdateDate(time);
                model.setUpdateUser(userContext.getUID());
                groupSubscriptionDao.update(model);
            });
        });
        List<GroupUserModel> groupUserModels = groupUserDao.queryByGroupId(id);
        Optional.ofNullable(groupUserModels).ifPresent(item -> {
            item.forEach(model -> {
                model.setIsDelete(Status.Delete.getCode());
                model.setUpdateDate(time);
                model.setUpdateUser(userContext.getUID());
                groupUserDao.update(model);
            });
        });
    }


    public List<SubscriptionGroupDropDownVo> querySubscriptionGroupDropdown() {
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<SubscriptionGroupModel> subscriptionGroups = subscriptionGroupDao.queryAllSubscriptionGroups(authorizedOrganizations);
        return subscriptionGroups.stream().map(x -> new SubscriptionGroupDropDownVo(x.getId(), x.getGroupName())).collect(Collectors.toList());
    }

    public List<SubscriptionGroupVo> querySubscriptionGroup() {
        CommonService commonService = new CommonService();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<SubscriptionGroupModel> subscriptionGroups = subscriptionGroupDao.queryAllSubscriptionGroups(authorizedOrganizations);
        List<SubscriptionAccountModel> subscriptionAccounts = subscriptionAccountDao.queryAllSubscriptionAccounts(authorizedOrganizations);
        Map<String, SubscriptionAccountModel> subModelMap = subscriptionAccounts.stream().collect(Collectors.toMap(SubscriptionAccountModel::getId, model -> model, (v1, v2) -> v1));
        List<String> groupIds = subscriptionGroups.stream().map(SubscriptionGroupModel::getId).collect(Collectors.toList());
        List<GroupSubscriptionModel> groupSubModels = groupSubscriptionDao.queryByGroupId(groupIds);
        List<GroupUserModel> groupUserModels = groupUserDao.queryByGroupId(groupIds);
        List<SubscriptionGroupVo> results = subscriptionGroups.stream().map(x -> {
            SubscriptionGroupVo subscriptionGroupVo = new SubscriptionGroupVo();
            BeanUtils.copyProperties(x, subscriptionGroupVo);
            if (groupUserModels != null && !groupUserModels.isEmpty()) {
                List<BasicVo> subscriberNames = groupUserModels.stream().filter(fil -> Objects.equals(fil.getGroupId(), x.getId()))
                        .map(model -> new BasicVo(model.getUserId(), commonService.getUserName(model.getUserId()))).collect(Collectors.toList());
                subscriptionGroupVo.setSubscriberNames(subscriberNames);
            }
            if (groupSubModels != null && !groupSubModels.isEmpty()) {
                List<BasicVo> subscriptionAccountNames = groupSubModels.stream().filter(fil -> Objects.equals(fil.getGroupId(), x.getId()))
                        .map(model -> {
                            SubscriptionAccountModel subModel = subModelMap.get(model.getSubscriptionId());
                            if (subModel != null) {
                                return new BasicVo(subModel.getId(), subModel.getName());
                            }
                            return null;
                        }).collect(Collectors.toList());
                subscriptionGroupVo.setSubscriptionAccountNames(subscriptionAccountNames);
            }
            return subscriptionGroupVo;
        }).collect(Collectors.toList());
        return results;
    }

    public SubscriptionGroupVo querySubscriptionGroupById(String id) {
        SubscriptionGroupModel subscriptionGroupModel = subscriptionGroupDao.queryById(id);
        if (subscriptionGroupModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        SubscriptionGroupVo subscriptionGroupVo = new SubscriptionGroupVo();
        BeanUtils.copyProperties(subscriptionGroupModel, subscriptionGroupVo);
        CommonService commonService = new CommonService();
//        subscriptionGroupVo.setSubscriberNames(commonService.getUserNames(subscriptionGroupVo.getSubscribers(), ","));
//        subscriptionGroupVo.setSubscriptionAccountNames(subscriptionAccountDao.queryAccountNamesByIds(subscriptionGroupVo.getSubscriptionAccounts()));
        return subscriptionGroupVo;
    }

    private void validate(SubscriptionGroupCommand subscriptionGroupCommand, Connection connection) {
        List<Object> param = new ArrayList<>();
        StringBuilder whereClause = new StringBuilder(" ISDELETE = 0 AND ");

        if (StringUtils.isEmpty(subscriptionGroupCommand.getGroupName())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionGroupNameNotBeNULL);
        }
        whereClause.append("GROUPNAME = ? ");
        param.add(subscriptionGroupCommand.getGroupName());
        if (!StringUtils.isEmpty(subscriptionGroupCommand.getId())) {
            whereClause.append("AND ID <> ? ");
            param.add(subscriptionGroupCommand.getId());
        }
        List<String> subscriptionGroups = subscriptionGroupDao.queryIdListBy(connection, whereClause.toString(), param.toArray());
        if (!CollectionUtils.isEmpty(subscriptionGroups)) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionGroupIsExist);
        }
    }

}
