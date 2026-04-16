package com.zemic.zos.news.management.service;

import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.zemic.zos.news.management.command.ManagerCommand;
import com.zemic.zos.news.management.dao.ManagerDao;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import com.zemic.zos.news.management.enums.Status;
import com.zemic.zos.news.management.model.ManagerModel;
import com.zemic.zos.news.management.vo.ManagerVo;
import com.zemic.zos.news.management.vo.UserInfoVo;
import jodd.jtx.meta.Transaction;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ManagerService {
    private final UserContext userContext;
    private final ManagerDao managerDao;
    private final SystemPermissionDao systemPermissionDao;

    public ManagerService(UserContext userContext) {
        this.userContext = userContext;
        this.managerDao = new ManagerDao();
        this.systemPermissionDao = new SystemPermissionDao();
    }

    @Transaction
    public void create(ManagerCommand managerCommand) {
        List<String> repeatUsers = new ArrayList<>();
        if (!managerCommand.getManagerIds().isEmpty()) {
            List<ManagerVo> existManagerList = queryManagerList();
            existManagerList.forEach(model -> {
                if (managerCommand.getManagerIds().contains(model.getManager())) {
                    repeatUsers.add(model.getManagerName());
                }
            });
            if (!repeatUsers.isEmpty()) {
                throw new AWSDataAccessException("人员：" + String.join(",", repeatUsers) + "已经是管理员");
            }
            List<ManagerModel> managerModelList = managerCommand.getManagerIds().stream().map(model -> {
                ManagerModel managerModel = new ManagerModel();
                managerModel.setManager(model);
                managerModel.setIsDelete(Status.Active.getCode());
                return managerModel;
            }).collect(Collectors.toList());
            Connection conn = null;
            try {
                conn = DBSql.open();
                SDK.getBOAPI().createDataBO(ManagerModel.DATABASE_ENTITY, ManagerModel.getManagerModelBO(managerModelList), userContext, conn);
            } finally {
                //开启连接后必须关闭数据库连接
                DBSql.close(conn, null, null);
            }
        }
    }

    @Transaction
    public void deleteManager(String id) {
        ManagerModel managerModel = managerDao.queryById(id);
        if (managerModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        managerModel.setIsDelete(Status.Delete.getCode());
        managerModel.setUpdateDate(time);
        managerModel.setUpdateUser(userContext.getUID());
        managerDao.update(managerModel);
    }

    public List<ManagerVo> queryManagerList() {
        List<String> authorizedOrganizations = systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        List<ManagerModel> managerModelList = managerDao.queryManagerList(authorizedOrganizations);
        CommonService commonService = new CommonService();
        return managerModelList.stream().map(x -> {
            ManagerVo vo = new ManagerVo();
            vo.setId(x.getId());
            vo.setManager(x.getManager());
            vo.setManagerName(commonService.getUserNameByUid(x.getManager()));
            return vo;
        }).collect(Collectors.toList());
    }

    public UserInfoVo getUserInfo() {
        CommonService commonService = new CommonService();
        UserInfoVo userInfo = commonService.getUserInfo(userContext);
        List<String> userIds = queryManagerList().stream().map(ManagerVo::getManager).collect(Collectors.toList());
        userInfo.setIsManager(userIds.contains(userContext.getUID()));
        // 清空表数据
//        new DeleteService().deleteData();
        return userInfo;
    }
}