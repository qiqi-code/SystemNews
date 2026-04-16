package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.command.NewsApprovalCommand;
import com.zemic.zos.news.management.command.PersonalSubscribeCommand;
import com.zemic.zos.news.management.command.SubscriptionCommand;
import com.zemic.zos.news.management.dao.SubscriptionAccountDao;
import com.zemic.zos.news.management.dao.SubscriptionDao;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import com.zemic.zos.news.management.enums.ApprovalStatus;
import com.zemic.zos.news.management.enums.Status;
import com.zemic.zos.news.management.enums.SubscriptionStatus;
import com.zemic.zos.news.management.model.GroupUserModel;
import com.zemic.zos.news.management.model.SubscriptionAccountModel;
import com.zemic.zos.news.management.model.SubscriptionModel;
import com.zemic.zos.news.management.model.SysApprovalRecordModel;
import com.zemic.zos.news.management.vo.*;
import jodd.jtx.meta.Transaction;
import org.springframework.beans.BeanUtils;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

public class SubscriptionService {

    private final SubscriptionDao subscriptionDao;
    private final SubscriptionAccountDao subscriptionAccountDao;
    private final UserContext userContext;
    private final SystemPermissionDao systemPermissionDao;
    private final SubscriptionGroupService subscriptionGroupService;

    public SubscriptionService(UserContext userContext) {
        this.userContext = userContext;
        this.subscriptionDao = new SubscriptionDao();
        this.subscriptionAccountDao = new SubscriptionAccountDao();
        this.systemPermissionDao = new SystemPermissionDao();
        this.subscriptionGroupService = new SubscriptionGroupService(userContext);
    }

    /**
     * 订阅/退订申请
     *
     * @param command
     */
    @Transaction
    public void doSubscriptionApply(SubscriptionCommand command) {
        validate(command);
        Timestamp time = new Timestamp(new Date().getTime());
        Connection conn = null;
        try {
            conn = DBSql.open();
            if (SubscriptionStatus.SubscriptionApply.getCode() == command.getStatus()) {
                Connection finalConn = conn;
                Arrays.asList(command.getAccountId().split(",")).forEach(x -> {
                    SubscriptionModel model = new SubscriptionModel();
                    model.setAccountId(x);
                    model.setUserId(command.getUserId());
                    model.setSubscribeApplyTime(time);
                    model.setStatus(SubscriptionStatus.SubscriptionApply.getCode());
                    model.setApprovalStatus(ApprovalStatus.UnApproval.getCode());
                    model.setIsDelete(Status.Active.getCode());
                    BO subscriptionBO = SubscriptionModel.getSubscriptionBO(model);
                    model.setId(subscriptionBO.getId());
                    SysApprovalRecordModel recordModel = createRecord(time, finalConn, model);
                    SDK.getBOAPI().createDataBO(SubscriptionModel.DATABASE_ENTITY, subscriptionBO, userContext, finalConn);
                    SDK.getBOAPI().createDataBO(SysApprovalRecordModel.DATABASE_ENTITY, SysApprovalRecordModel.getModelBO(recordModel), userContext, finalConn);
                });
            } else {
                List<SubscriptionModel> subscriptionModelList = subscriptionDao.querySubscriptionByIds(Arrays.asList(command.getId().split(",")), null);
                subscriptionModelList.forEach(model -> {
                    model.setUnSubscribeApplyTime(time);
                    model.setUnSubscribeTime(time);
                    model.setStatus(SubscriptionStatus.UnSubscription.getCode());
                    model.setIsDelete(Status.Active.getCode());
                    model.setUpdateDate(time);
                    model.setUpdateUser(userContext.getUID());
                    subscriptionDao.update(model);
                });
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    private SysApprovalRecordModel createRecord(Timestamp time, Connection conn, SubscriptionModel model) {
        SysApprovalRecordModel recordModel = new SysApprovalRecordModel();
        recordModel.setApplicationId(model.getId());
        recordModel.setApplyUser(model.getUserId());
        recordModel.setApplyDate(time);
        recordModel.setApplyStatus(String.valueOf(model.getStatus()));
        recordModel.setApplyStatusCN(SubscriptionStatus.getDescriptionByCode(model.getStatus()));
        recordModel.setApprovalStatus(String.valueOf(model.getApprovalStatus()));
        recordModel.setApprovalStatusCN(ApprovalStatus.getDescriptionByCode(model.getApprovalStatus()));
        return recordModel;
    }

    /**
     * 订阅申请审批
     */
    @Transaction
    public void doSubscriptionConfirm(NewsApprovalCommand command) {
        List<SubscriptionModel> subscriptionModels = subscriptionDao.querySubscriptionByIds(command.getIds(), command.getStatus());
        List<SubscriptionGroupVo> subscriptionGroupVos = subscriptionGroupService.querySubscriptionGroup();
        Connection conn = null;
        try {
            conn = DBSql.open();
            Connection finalConn = conn;
            subscriptionModels.forEach(model -> {
                Timestamp time = new Timestamp(new Date().getTime());
                model.setSubscribeTime(time);
                model.setStatus(SubscriptionStatus.Subscription.getCode());
                model.setIsDelete(Status.Active.getCode());
                model.setUpdateDate(time);
                model.setUpdateUser(userContext.getUID());
                model.setApprovalStatus(ApprovalStatus.ApprovalPass.getCode());
                model.setApprovalUserId(userContext.getUID());
                model.setApprovalTime(time);
                SysApprovalRecordModel recordModel = createRecord(time, finalConn, model);
                subscriptionDao.update(model);
                SDK.getBOAPI().createDataBO(SysApprovalRecordModel.DATABASE_ENTITY, SysApprovalRecordModel.getModelBO(recordModel), userContext, finalConn);
                subscriptionGroupVos.forEach(x -> {
                    Optional<BasicVo> subAccountOp = x.getSubscriptionAccountNames().stream().filter(fil -> Objects.equals(fil.getId(), model.getAccountId())).findFirst();
                    if (subAccountOp.isPresent()) {
                        Optional<BasicVo> userOp = x.getSubscriberNames().stream().filter(fil -> Objects.equals(fil.getId(), model.getUserId())).findFirst();
                        if (!userOp.isPresent()) {
                            GroupUserModel userModel = new GroupUserModel();
                            userModel.setGroupId(x.getId());
                            userModel.setUserId(model.getUserId());
                            userModel.setIsDelete(Status.Active.getCode());
                            SDK.getBOAPI().createDataBO(GroupUserModel.DATABASE_ENTITY, GroupUserModel.getGroupUserBO(userModel), userContext, finalConn);
                        }
                    }
                });
            });
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    public List<PersonalSubscribeVo> queryPersonalSubscribe(PersonalSubscribeCommand command) {
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<SubscriptionModel> personalModelList;
        List<SubscriptionModel> personalModels = subscriptionDao.queryPersonalSubscribe(authorizedOrganizations, command, userContext.getUniqueId());
        List<String> accountIds = personalModels.stream().map(SubscriptionModel::getAccountId).collect(Collectors.toList());
        List<SubscriptionAccountModel> subscriptionModels = subscriptionAccountDao.queryAllSubscriptionAccounts(authorizedOrganizations);
        if (SubscriptionStatus.NotSubscription.getCode() == command.getSubscriptionStatus()) {
            personalModelList = subscriptionModels.stream().filter(fil -> !accountIds.contains(fil.getId())).map(x -> {
                SubscriptionModel model = new SubscriptionModel();
                model.setAccountId(x.getId());
                return model;
            }).collect(Collectors.toList());
        } else {
            personalModelList = personalModels;
        }
        CommonService commonService = new CommonService();
        return personalModelList.stream().map(model -> {
            PersonalSubscribeVo vo = new PersonalSubscribeVo();
            BeanUtils.copyProperties(model, vo);
            subscriptionModels.stream().filter(fil -> Objects.equals(fil.getId(), model.getAccountId())).findFirst().ifPresent(item -> {
                vo.setAccountName(item.getName());
                vo.setAccountCreateUserName(commonService.getUserNameByUid(item.getCreater()));
            });
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 列表页
     *
     * @param currentPage
     * @param pageSize
     * @return
     */
    public synchronized PageVo<SubscriptionVo> querySubscriptionByPage(String currentPage, String pageSize, Integer status) {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        CommonService commonService = new CommonService();
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int endNum = Integer.parseInt(pageSize);
        List<SubscriptionModel> subscriptions = subscriptionDao.querySubscriptionByPage(startNum, endNum, authorizedOrganizations, status);
        List<SubscriptionVo> results = subscriptions.stream().map(x -> {
            SubscriptionVo subscriptionVo = new SubscriptionVo();
            BeanUtils.copyProperties(x, subscriptionVo);
            SubscriptionAccountModel accountModel = subscriptionAccountDao.queryById(subscriptionVo.getAccountId());
            subscriptionVo.setAccountName(accountModel.getName());
            subscriptionVo.setUserName(commonService.getUserName(subscriptionVo.getUserId()));
            subscriptionVo.setStatusName(SubscriptionStatus.getDescriptionByCode(subscriptionVo.getStatus()));
            return subscriptionVo;
        }).collect(Collectors.toList());
        int total = subscriptionDao.querySubscriptionCount(authorizedOrganizations, status);
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), total, results);
    }

    private void validate(SubscriptionCommand command) {
        if (SubscriptionStatus.SubscriptionApply.getCode() == command.getStatus() && StringUtils.isEmpty(command.getAccountId())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionAccountIdNotBeNULL);
        }
        if (SubscriptionStatus.UnSubscriptionApply.getCode() == command.getStatus() && StringUtils.isEmpty(command.getId())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionAccountIdNotBeNULL);
        }
        if (StringUtils.isEmpty(command.getUserId())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionUseridNotBeNULL);
        }
    }

}
