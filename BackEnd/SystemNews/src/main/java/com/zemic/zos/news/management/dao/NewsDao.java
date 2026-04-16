package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.command.NewsHomeCommand;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.model.NewsModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewsDao extends DaoObject<NewsModel> {

    @Override
    public int insert(NewsModel newsModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(NewsModel newsModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(NewsModel.FIELD_TITLE, newsModel.getTitle());
        paramsMap.put(NewsModel.FIELD_INTRODUCTION, newsModel.getIntroduction());
        paramsMap.put(NewsModel.FIELD_IMAGE, newsModel.getImage());
        paramsMap.put(NewsModel.FIELD_CONTENT, newsModel.getContent());
        paramsMap.put(NewsModel.FIELD_FILES, newsModel.getFiles());
        paramsMap.put(NewsModel.FIELD_PUBLISHER, newsModel.getPublisher());
        paramsMap.put(NewsModel.FIELD_PUBLISHDEP, newsModel.getPublishDep());
        paramsMap.put(NewsModel.FIELD_PUBLISHTIME, newsModel.getPublishTime());
        paramsMap.put(NewsModel.FIELD_PAGEVIEWS, newsModel.getPageViews());
        paramsMap.put(NewsModel.FIELD_ISDELETE, newsModel.getIsDelete());
        paramsMap.put(NewsModel.FIELD_SUBSCRIPTIONID, newsModel.getSubscriptionId());
        paramsMap.put(NewsModel.FIELD_ISSEND, newsModel.getIsSend());
        return super.update(newsModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return NewsModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<NewsModel> rowMapper() {
        return null;
    }

    public NewsModel queryById(String id) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_SYSNEW WHERE ID = ?");
        List<NewsModel> list = DBSql.query(sql.toString(), new NewsDao.NewsModelMapper(), new Object[]{id});
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public List<NewsModel> queryByPage(Integer startNum, Integer endNum, List<String> orgIds, String search, boolean isSend) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(search)) {
            where.append(" AND TITLE LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        where.append(" AND ISSEND = ? ");
        params.add(isSend ? 1 : 0);
        sql.append("SELECT * FROM (" + "SELECT * FROM BO_EU_SYSNEW WHERE ISDELETE = 0 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        return DBSql.query(sql.toString(), new NewsDao.NewsModelMapper(), params.toArray());
    }

    /**
     * 分页数量
     *
     * @return int
     */
    public int queryNewsCount(List<String> orgIds, String search, boolean isSend) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(search)) {
            where.append(" AND TITLE LIKE ? ");
            params.add("%" + search.trim() + "%");
        }
        where.append(" AND ISSEND = ? ");
        params.add(isSend ? 1 : 0);
        sql.append("SELECT COUNT(Id) FROM BO_EU_SYSNEW WHERE ISDELETE = 0 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public List<NewsModel> queryByHomePage(Integer startNum, Integer endNum, List<String> orgIds, NewsHomeCommand command) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(command.getSearch())) {
            where.append(" AND TITLE LIKE ? ");
            params.add("%" + command.getSearch() + "%");
        }
        if (!command.getSubscriptionIds().isEmpty()) {
            where.append(SystemNewsConstant.getByColumnInSql("SUBSCRIPTIONID", command.getSubscriptionIds()));
            params.addAll(command.getSubscriptionIds());
        }
        if (Strings.isNotEmpty(command.getPublishTime())) {
            where.append(" AND DATE(PUBLISHTIME) = ? ");
            params.add(command.getPublishTime());
        }
        if (!command.getPublisher().isEmpty()) {
            where.append(SystemNewsConstant.getByColumnInSql("PUBLISHER", command.getPublisher()));
            params.addAll(command.getPublisher());
        }
        sql.append("SELECT * FROM (" + "SELECT * FROM BO_EU_SYSNEW WHERE ISDELETE = 0 AND ISSEND = 1 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        return DBSql.query(sql.toString(), new NewsDao.NewsModelMapper(), params.toArray());
    }

    public List<NewsModel> queryByHomePagePerson(Integer startNum, Integer endNum, List<String> orgIds, NewsHomeCommand command) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));

        List<Object> params = new ArrayList<>();
        params.add(command.getCurrentUserId());
        params.add(command.getCurrentUserId());
        params.addAll(orgIds);
        if (!Strings.isBlank(command.getSearch())) {
            where.append(" AND TITLE LIKE ? ");
            params.add("%" + command.getSearch() + "%");
        }
        if (!command.getSubscriptionIds().isEmpty()) {
            where.append(SystemNewsConstant.getByColumnInSql("SUBSCRIPTIONID", command.getSubscriptionIds()));
            params.addAll(command.getSubscriptionIds());
        }
        if (Strings.isNotEmpty(command.getPublishTime())) {
            where.append(" AND DATE(PUBLISHTIME) = ? ");
            params.add(command.getPublishTime());
        }
        if (!command.getPublisher().isEmpty()) {
            where.append(SystemNewsConstant.getByColumnInSql("PUBLISHER", command.getPublisher()));
            params.addAll(command.getPublisher());
        }
        sql.append("SELECT * FROM (" + "SELECT * FROM (SELECT NE.* FROM BO_EU_SYSSUBSCRIPTION SU " +
                "                     LEFT JOIN BO_EU_SYSNEW NE ON NE.SUBSCRIPTIONID = SU.ACCOUNTID AND NE.ISDELETE = 0 AND NE.ISSEND = 1 " +
                "                     WHERE SU.ISDELETE = 0 AND SU.USERID = ? AND SU.STATUS = 1 " +
                "                     UNION " +
                "                     SELECT NE.* FROM BO_EU_SYSNEWPUSH NP " +
                "                     LEFT JOIN BO_EU_SYSNEW NE ON NE.ID = NP.NEWID AND NE.ISDELETE = 0 AND NE.ISSEND = 1 " +
                "                     WHERE NP.ISDELETE = 0 AND NP.RECEIVER = ? ) AS N1 WHERE 1 = 1 ")
                .append(where)
                .append(" ORDER BY CREATEDATE DESC ) AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        System.out.println(sql);
        return DBSql.query(sql.toString(), new NewsDao.NewsModelMapper(), params.toArray());
    }

    /**
     * 分页数量
     *
     * @return int
     */
    public int queryNewsHomeCount(List<String> orgIds, NewsHomeCommand command) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        if (!Strings.isBlank(command.getSearch())) {
            where.append(" AND TITLE LIKE ? ");
            params.add("%" + command.getSearch() + "%");
        }
        if (!command.getSubscriptionIds().isEmpty()) {
            where.append(SystemNewsConstant.getByColumnInSql("SUBSCRIPTIONID", command.getSubscriptionIds()));
            params.addAll(command.getSubscriptionIds());
        }
        if (Strings.isNotEmpty(command.getPublishTime())) {
            where.append(" AND DATE(PUBLISHTIME) = ? ");
            params.add(command.getPublishTime());
        }
        if (!command.getPublisher().isEmpty()) {
            where.append(SystemNewsConstant.getByColumnInSql("PUBLISHER", command.getPublisher()));
            params.addAll(command.getPublisher());
        }
        sql.append("SELECT COUNT(ID) FROM BO_EU_SYSNEW WHERE ISDELETE = 0 AND ISSEND = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public List<NewsModel> queryBySubscriptionId(String subId) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_SYSNEW WHERE ISDELETE = 0 AND SUBSCRIPTIONID = ? ");
        return DBSql.query(sql.toString(), new NewsDao.NewsModelMapper(), subId);
    }

    private static class NewsModelMapper implements RowMapper<NewsModel> {
        private NewsModelMapper() {
        }

        public NewsModel mapRow(ResultSet rs, int arg1) throws SQLException {
            NewsModel model = new NewsModel();
            model.setId(rs.getString(NewsModel.FIELD_ID));
            model.setCreateDate(rs.getTimestamp(NewsModel.FIELD_CREATEDATE));
            model.setTitle(rs.getString(NewsModel.FIELD_TITLE));
            model.setIntroduction(rs.getString(NewsModel.FIELD_INTRODUCTION));
            model.setImage(rs.getString(NewsModel.FIELD_IMAGE));
            model.setContent(rs.getString(NewsModel.FIELD_CONTENT));
            model.setFiles(rs.getString(NewsModel.FIELD_FILES));
            model.setPublisher(rs.getString(NewsModel.FIELD_PUBLISHER));
            model.setPublishDep(rs.getString(NewsModel.FIELD_PUBLISHDEP));
            model.setPublishTime(rs.getString(NewsModel.FIELD_PUBLISHTIME));
            model.setPageViews(rs.getInt(NewsModel.FIELD_PAGEVIEWS));
            model.setIsDelete(rs.getInt(NewsModel.FIELD_ISDELETE));
            model.setSubscriptionId(rs.getString(NewsModel.FIELD_SUBSCRIPTIONID));
            model.setIsSend(rs.getInt(NewsModel.FIELD_ISSEND));
            model.setForcePush(rs.getString(NewsModel.FIELD_FORCEPUSH));
            return model;
        }
    }


    public List<NewsModel> queryDeleteDate() {
        String sql = "SELECT * FROM " + NewsModel.DATABASE_ENTITY;
        return DBSql.query(sql, new NewsModelMapper());
    }
}
