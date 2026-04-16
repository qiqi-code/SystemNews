package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.service.model.UserModel;

public class UserDao extends DaoObject<UserModel> {
    @Override
    public int insert(UserModel userModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(UserModel userModel) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return null;
    }

    @Override
    public RowMapper<UserModel> rowMapper() {
        return null;
    }
}
