package com.zemic.zos.news.management.service;


import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alipay.remoting.util.StringUtils;
import com.zemic.zos.news.management.command.NewsCommand;
import com.zemic.zos.news.management.command.NewsHomeCommand;
import com.zemic.zos.news.management.dao.*;
import com.zemic.zos.news.management.enums.Status;
import com.zemic.zos.news.management.enums.SubscriptionStatus;
import com.zemic.zos.news.management.model.NewPushModel;
import com.zemic.zos.news.management.model.NewsModel;
import com.zemic.zos.news.management.model.SubscriptionAccountModel;
import com.zemic.zos.news.management.model.SubscriptionModel;
import com.zemic.zos.news.management.vo.BasicVo;
import com.zemic.zos.news.management.vo.NewsPageVo;
import com.zemic.zos.news.management.vo.PageVo;
import jodd.jtx.meta.Transaction;
import org.springframework.beans.BeanUtils;

import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class NewsService {
    private final UserContext userContext;
    private final NewsDao newsDao;
    private final SystemPermissionDao systemPermissionDao;
    private final SubscriptionGroupDao subscriptionGroupDao;
    private final SubscriptionAccountDao subscriptionAccountDao;
    private final SubscriptionDao subscriptionDao;
    private final NewPushDao newPushDao;

    public NewsService(UserContext userContext) {
        this.userContext = userContext;
        this.newsDao = new NewsDao();
        this.systemPermissionDao = new SystemPermissionDao();
        this.subscriptionGroupDao = new SubscriptionGroupDao();
        this.subscriptionAccountDao = new SubscriptionAccountDao();
        this.subscriptionDao = new SubscriptionDao();
        this.newPushDao = new NewPushDao();
    }

    @Transaction
    public void create(NewsCommand command) {
        validate(command);
        NewsModel newsModel = new NewsModel();
        BeanUtils.copyProperties(command, newsModel);
        newsModel.setIsSend(command.getIsSend() ? 1 : 0);
        if (command.getIsSend()) {
            newsModel.setPublishTime(LocalDateTime.now().toString());
        }
        newsModel.setPageViews(0);
        newsModel.setIsDelete(Status.Active.getCode());
        List<FormFile> fileList = SDK.getBOAPI().getFiles(command.getId(), NewsModel.FIELD_FILES);
        if (StringUtils.isEmpty(command.getFiles())) {
            newsModel.setFiles(null);
            SDK.getBOAPI().removeFiles(command.getId(), NewsModel.FIELD_FILES);
        } else {
            List<String> files = Arrays.asList(command.getFiles().split(","));
            List<FormFile> deleteFile = fileList.stream().filter(old -> files.stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            newsModel.setFiles(files.stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }

        List<FormFile> imageList = SDK.getBOAPI().getFiles(command.getId(), NewsModel.FIELD_IMAGE);
        if (StringUtils.isEmpty(command.getImage())) {
            newsModel.setImage(null);
            SDK.getBOAPI().removeFiles(command.getId(), NewsModel.FIELD_IMAGE);
        } else {
            List<FormFile> deleteFile = imageList.stream().filter(old -> !old.getId().equals(command.getImage())).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            newsModel.setImage(command.getImage());
        }

        Connection conn = null;
        try {
            conn = DBSql.open();
            BO newsModelBO = NewsModel.getNewsModelBO(newsModel);
            SDK.getBOAPI().createDataBO(NewsModel.DATABASE_ENTITY, newsModelBO, userContext, conn);
            if (command.getForcePush() != null && !command.getForcePush().isEmpty()) {
                String id = (String) newsModelBO.get(NewsModel.FIELD_ID);
                List<NewPushModel> newPushModels = command.getForcePush().stream()
                        .map(model -> new NewPushModel(id, model, Status.Active.getCode())).collect(Collectors.toList());
                SDK.getBOAPI().createDataBO(NewPushModel.DATABASE_ENTITY, NewPushModel.getNewPushModelBO(newPushModels), userContext, conn);
            }

//            System.out.println(1/0);

            // 日志
//            command.setId(newsModel.getId());
//            NewsOperateLogModel logModel = new NewsOperateLogModel();
//            logModel.setOperateId(command.getId());
//            logModel.setOperateUserId(userContext.getUniqueId());
//            logModel.setOperateTime(new Date());
//            logModel.setOperateType(OperateType.Add.getCode());
//            logModel.setFunctionType(FunctionType.AddNews.getCode());
//            logModel.setOldValue(JSON.toJSONString(command));
//            logModel.setNewValue(null);
//            SDK.getBOAPI().createDataBO(NewsOperateLogModel.DATABASE_ENTITY, NewsOperateLogModel.getNewsOperateLogBO(logModel), userContext, conn);
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }

    @Transaction
    public void deleteNews(String id) {
        NewsModel newsModel = newsDao.queryById(id);
        if (newsModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        Timestamp time = new Timestamp(new Date().getTime());
        newsModel.setIsDelete(Status.Delete.getCode());
        newsModel.setUpdateDate(time);
        newsModel.setUpdateUser(userContext.getUID());
        newsDao.update(newsModel);

        List<NewPushModel> newPushModelList = newPushDao.queryNewPushByNewId(id);
        newPushModelList.forEach(model -> {
            model.setIsDelete(Status.Delete.getCode());
            model.setUpdateDate(time);
            model.setUpdateUser(userContext.getUID());
            newPushDao.update(model);
        });
    }

    @Transaction
    public void update(NewsCommand command) {
        NewsModel newsModel = newsDao.queryById(command.getId());
        if (newsModel == null) {
            throw new AWSDataAccessException(ErrorMessage.DataNotExist);
        }
        validate(command);
        Integer oldIsSend = newsModel.getIsSend();
        Timestamp time = new Timestamp(new Date().getTime());
        newsModel.setTitle(command.getTitle());
        newsModel.setIntroduction(command.getIntroduction());
        newsModel.setImage(command.getImage());
        newsModel.setContent(command.getContent());
        newsModel.setPublisher(command.getPublisher());
        newsModel.setPublishDep(command.getPublishDep());
        newsModel.setPublishTime(LocalDateTime.now().toString());
        newsModel.setSubscriptionId(command.getSubscriptionId());
        newsModel.setIsSend(command.getIsSend() ? 1 : 0);
        newsModel.setUpdateDate(time);
        newsModel.setUpdateUser(userContext.getUID());
        newsModel.setIsDelete(Status.Active.getCode());


        List<FormFile> fileList = SDK.getBOAPI().getFiles(command.getId(), NewsModel.FIELD_FILES);
        if (StringUtils.isEmpty(command.getFiles())) {
            newsModel.setFiles(null);
            SDK.getBOAPI().removeFiles(command.getId(), NewsModel.FIELD_FILES);
        } else {
            List<String> files = Arrays.asList(command.getFiles().split(","));
            List<FormFile> deleteFile = fileList.stream().filter(old -> files.stream().noneMatch(x -> x.equals(old.getId()))).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            newsModel.setFiles(files.stream().filter(x -> fileList.stream().anyMatch(y -> y.getId().equals(x))).collect(Collectors.joining(",")));
        }

        List<FormFile> imageList = SDK.getBOAPI().getFiles(command.getId(), NewsModel.FIELD_IMAGE);
        if (StringUtils.isEmpty(command.getImage())) {
            newsModel.setImage(null);
            SDK.getBOAPI().removeFiles(command.getId(), NewsModel.FIELD_IMAGE);
        } else {
            List<FormFile> deleteFile = imageList.stream().filter(old -> !old.getId().equals(command.getImage())).collect(Collectors.toList());
            for (FormFile formFile : deleteFile) {
                SDK.getBOAPI().removeFile(formFile.getId());
            }
            newsModel.setImage(command.getImage());
        }
        newsDao.update(newsModel);

        List<NewPushModel> newPushModelList = newPushDao.queryNewPushByNewId(newsModel.getId());
        newPushModelList.forEach(model -> {
            model.setIsDelete(Status.Delete.getCode());
            model.setUpdateDate(time);
            model.setUpdateUser(userContext.getUID());
            newPushDao.update(model);
        });

        if (command.getForcePush() != null && !command.getForcePush().isEmpty()) {
            List<NewPushModel> newPushModels = command.getForcePush().stream()
                    .map(model -> new NewPushModel(newsModel.getId(), model, Status.Active.getCode())).collect(Collectors.toList());
            Connection conn = null;
            try {
                conn = DBSql.open();
                SDK.getBOAPI().createDataBO(NewPushModel.DATABASE_ENTITY, NewPushModel.getNewPushModelBO(newPushModels), userContext, conn);
            } finally {
                //开启连接后必须关闭数据库连接
                DBSql.close(conn, null, null);
            }
        }
    }

    /**
     * 分页查询
     */
    public PageVo<NewsPageVo> queryNewsByPage(String currentPage, String pageSize, String search, boolean isSend) {
        List<NewsPageVo> list = new ArrayList<>();
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        int startNum = (Integer.parseInt(currentPage) - 1) * Integer.parseInt(pageSize);
        int size = Integer.parseInt(pageSize);
        List<NewsModel> newsModelList = newsDao.queryByPage(startNum, size, authorizedOrganizations, search, isSend);
        List<String> newIds = newsModelList.stream().map(NewsModel::getId).collect(Collectors.toList());
        List<NewPushModel> newPushModelList = newPushDao.queryNewPushByNewId(newIds);
        CommonService commonService = new CommonService();
        for (NewsModel newsModel : newsModelList) {
            NewsPageVo newsPageVo = new NewsPageVo();
            BeanUtils.copyProperties(newsModel, newsPageVo);
            newsPageVo.setPublishDepName(commonService.getDepartmentName(newsModel.getPublishDep()));
            newsPageVo.setPublisherName(commonService.getUserName(newsModel.getPublisher()));
            newsPageVo.setCreateDate(newsModel.getCreateDate().toString().endsWith(".0") ? newsModel.getCreateDate().toString().replace(".0", "") : newsModel.getCreateDate().toString());
            if (StringUtils.isNotEmpty(newsModel.getPublishTime())) {
                newsPageVo.setPublishTime(LocalDateTime.parse(newsModel.getPublishTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            if (!StringUtils.isEmpty(newsModel.getImage())) {
                newsPageVo.setImages(commonService.getFileVo(newsModel.getImage(), newsModel.getId(), NewsModel.FIELD_IMAGE));
            }
            if (!StringUtils.isEmpty(newsModel.getFiles())) {
                newsPageVo.setFiles(commonService.getFileVo(newsModel.getFiles(), newsModel.getId(), NewsModel.FIELD_FILES));
            }
            SubscriptionAccountModel accountModel = subscriptionAccountDao.queryById(newsModel.getSubscriptionId());
            newsPageVo.setSubscription(new BasicVo(accountModel.getId(), accountModel.getName()));
            if (newPushModelList != null && !newPushModelList.isEmpty()) {
                List<BasicVo> forcePushList = newPushModelList.stream().filter(fil -> Objects.equals(fil.getNewId(), newsModel.getId()))
                        .map(m -> new BasicVo(m.getReceiver(), commonService.getUserName(m.getReceiver()))).collect(Collectors.toList());
                newsPageVo.setForcePushList(forcePushList);
            }
            list.add(newsPageVo);
        }
        int total = newsDao.queryNewsCount(authorizedOrganizations, search, isSend);
        return new PageVo<>(Integer.parseInt(currentPage), Integer.parseInt(pageSize), total, list);
    }

    /**
     * 查看详情
     */
    @Transaction
    public synchronized NewsPageVo queryNewsView(String id) {
        NewsModel newsModel = newsDao.queryById(id);
        CommonService commonService = new CommonService();
        NewsPageVo newsPageVo = new NewsPageVo();
        BeanUtils.copyProperties(newsModel, newsPageVo);
        newsPageVo.setPublishDepName(commonService.getDepartmentName(newsModel.getPublishDep()));
        newsPageVo.setPublisherName(commonService.getUserName(newsModel.getPublisher()));
        newsPageVo.setCreateDate(newsModel.getCreateDate().toString().endsWith(".0") ? newsModel.getCreateDate().toString().replace(".0", "") : newsModel.getCreateDate().toString());
        if (StringUtils.isNotEmpty(newsModel.getPublishTime())) {
            newsPageVo.setPublishTime(LocalDateTime.parse(newsModel.getPublishTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (!StringUtils.isEmpty(newsModel.getImage())) {
            newsPageVo.setImages(commonService.getFileVo(newsModel.getImage(), newsModel.getId(), NewsModel.FIELD_IMAGE));
        }
        if (!StringUtils.isEmpty(newsModel.getFiles())) {
            newsPageVo.setFiles(commonService.getFileVo(newsModel.getFiles(), newsModel.getId(), NewsModel.FIELD_FILES));
        }
        SubscriptionAccountModel accountModel = subscriptionAccountDao.queryById(newsModel.getSubscriptionId());
        Optional.ofNullable(accountModel).ifPresent(item -> newsPageVo.setSubscription(new BasicVo(item.getId(), item.getName())));
        SubscriptionModel subscriptionModel = subscriptionDao.querySubscriptionByAccountIdAndUserId(newsModel.getSubscriptionId(), userContext.getUniqueId());
        Optional.ofNullable(subscriptionModel).ifPresent(item -> newsPageVo.setApplyId(item.getId()));
        if (subscriptionModel == null || subscriptionModel.getStatus() == SubscriptionStatus.UnSubscription.getCode()) {
            newsPageVo.setStatus(SubscriptionStatus.NotSubscription.getCode());
        } else {
            newsPageVo.setStatus(subscriptionModel.getStatus());
        }
        newsPageVo.setPublisherName(commonService.getUserName(newsModel.getPublisher()));
        newsModel.setPageViews(newsModel.getPageViews() + 1);
        newsDao.update(newsModel);
        return newsPageVo;
    }

    /**
     * 分页查询首页信息
     */
    public PageVo<NewsPageVo> queryNewsByHomePage(NewsHomeCommand command) {
        command.setCurrentUserId(userContext.getUniqueId());
        List<NewsPageVo> list = new ArrayList<>();
        List<String> authorizedOrganizations = this.systemPermissionDao.queryAuthorizeOrgStrByOrgId(userContext.getCompanyModel().getId(), userContext);
        int startNum = (Integer.parseInt(command.getCurrentPage()) - 1) * Integer.parseInt(command.getPageSize());
        int size = Integer.parseInt(command.getPageSize());
        List<NewsModel> newsModelList;
        if (command.getSubscriptionIds().isEmpty()) {
            newsModelList = newsDao.queryByHomePagePerson(startNum, size, authorizedOrganizations, command);
        } else {
            newsModelList = newsDao.queryByHomePage(startNum, size, authorizedOrganizations, command);
        }
        CommonService commonService = new CommonService();
        for (NewsModel newsModel : newsModelList) {
            NewsPageVo newsPageVo = new NewsPageVo();
            BeanUtils.copyProperties(newsModel, newsPageVo);
            newsPageVo.setPublishDepName(commonService.getDepartmentName(newsModel.getPublishDep()));
            if (StringUtils.isNotEmpty(newsModel.getPublishTime())) {
                newsPageVo.setPublishTime(LocalDateTime.parse(newsModel.getPublishTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            if (!StringUtils.isEmpty(newsModel.getImage())) {
                newsPageVo.setImages(commonService.getFileVo(newsModel.getImage(), newsModel.getId(), NewsModel.FIELD_IMAGE));
            }
            if (!StringUtils.isEmpty(newsModel.getFiles())) {
                newsPageVo.setFiles(commonService.getFileVo(newsModel.getFiles(), newsModel.getId(), NewsModel.FIELD_FILES));
            }
            SubscriptionAccountModel accountModel = subscriptionAccountDao.queryById(newsModel.getSubscriptionId());
            Optional.ofNullable(accountModel).ifPresent(item -> newsPageVo.setSubscription(new BasicVo(item.getId(), item.getName())));
            SubscriptionModel subscriptionModel = subscriptionDao.querySubscriptionByAccountIdAndUserId(newsModel.getSubscriptionId(), userContext.getUniqueId());
            Optional.ofNullable(subscriptionModel).ifPresent(item -> newsPageVo.setApplyId(item.getId()));
            if (subscriptionModel == null || subscriptionModel.getStatus() == SubscriptionStatus.UnSubscription.getCode()) {
                newsPageVo.setStatus(SubscriptionStatus.NotSubscription.getCode());
            } else {
                newsPageVo.setStatus(subscriptionModel.getStatus());
            }
            newsPageVo.setPublisherName(commonService.getUserName(newsModel.getPublisher()));
            list.add(newsPageVo);
        }
        return new PageVo<>(Integer.parseInt(command.getCurrentPage()), size,
                newsDao.queryNewsHomeCount(authorizedOrganizations, command), list);
    }


    private void validate(NewsCommand newsCommand) {
        if (StringUtils.isEmpty(newsCommand.getPublishDep())) {
            throw new AWSDataAccessException(ErrorMessage.PublishDepNotBeNull);
        }
        if (StringUtils.isEmpty(newsCommand.getPublisher())) {
            throw new AWSDataAccessException(ErrorMessage.PublisherNotBeNull);
        }
        if (StringUtils.isEmpty(newsCommand.getSubscriptionId())) {
            throw new AWSDataAccessException(ErrorMessage.SubscriptionNotBeNull);
        }
        if (StringUtils.isEmpty(newsCommand.getTitle())) {
            throw new AWSDataAccessException(ErrorMessage.NewsTitleNotBeNull);
        }
        if (StringUtils.isEmpty(newsCommand.getIntroduction())) {
            throw new AWSDataAccessException(ErrorMessage.IntroductionNotBeNull);
        }
        if (StringUtils.isEmpty(newsCommand.getContent())) {
            throw new AWSDataAccessException(ErrorMessage.ContentNotBeNull);
        }
    }
}
