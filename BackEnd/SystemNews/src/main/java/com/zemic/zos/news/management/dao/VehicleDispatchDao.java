package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.exception.AWSDataAccessException;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.enums.*;
import com.zemic.zos.news.management.vo.VehicleApplicationDispatchVo;
import com.zemic.zos.news.management.vo.VehicleOutPageVo;
import com.zemic.zos.news.management.vo.VehicleOutStatisticsVo;
import com.zemic.zos.news.management.model.VehicleApplicationModel;
import com.zemic.zos.news.management.model.VehicleDispatchModel;
import com.zemic.zos.news.management.model.VehicleModel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VehicleDispatchDao extends DaoObject<VehicleDispatchModel> {
    @Override
    public int insert(VehicleDispatchModel vehicleDispatch) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public int update(VehicleDispatchModel vehicleDispatch) throws AWSDataAccessException {
        return 0;
    }

    @Override
    public String entityName() {
        return VehicleDispatchModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<VehicleDispatchModel> rowMapper() {
        return new VehicleDispatchDao.VehicleDispatchModelMapper();
    }


    public List<VehicleOutPageVo> queryAllOutVehicle(Integer start, Integer size, String driver, String userId) {
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder();
        if (driver != null) {
            where.append(" AND (Dispatch.DRIVER = ? OR Apply.APPLYUSER = ? OR find_in_set(?, Apply.INTERNALPASSENGER)) ");
            params.add(driver);
            params.add(userId);
            params.add(userId);
        } else {
            where.append(" AND (Apply.APPLYUSER = ? OR find_in_set(?, Apply.INTERNALPASSENGER))");
            params.add(userId);
            params.add(userId);
        }
        where.append(" AND Dispatch.DEPARTURESTATUS <> ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        where.append(" AND Apply.DISPATCHSTATUS = ? ");
        params.add(DispatchStatus.CompleteDispatch.getCode());

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT Dispatch.Id, Apply.Id AS ApplyId, Apply.VEHICLEUSAGETIME, Apply.DESTINATION, Apply.DEPARTURELOCATION, Dispatch.DEPARTURESTATUS, " +
                        " Apply.INTERNALPASSENGER, Apply.PASSENGERINFORMATION, Apply.APPLYUSER, Apply.CONTACTPHONE, Dispatch.DRIVER, Dispatch.USEVEHICLETYPE," +
                        " Apply.EXISTFLIGHT,Apply.FLIGHTNUMBER, Apply.FLIGHTARRIVALTIME " +
                        " FROM BO_EU_VM_VEHICLEDISPATCH AS Dispatch " +
                        " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS Apply  ON Dispatch.APPLICATION = Apply.Id " +
                        " WHERE Apply.STATUS = 1 AND Dispatch.STATUS = 1 ")
                .append(where)
                .append(" ORDER BY Apply.APPLYTIME DESC ")
                .append(" LIMIT ?,? ");
        params.add(start);
        params.add(size);
        return DBSql.query(sql.toString(), new VehicleDispatchDao.VehicleOutPageVoMapper(), params.toArray());
    }

    public Integer queryAllOutVehicleCount(String driver, String userId) {
        List<Object> params = new ArrayList<>();
        StringBuilder where = new StringBuilder();
        if (driver != null) {
            where.append("AND (Dispatch.DRIVER = ? OR Apply.APPLYUSER = ? OR find_in_set(?, Apply.INTERNALPASSENGER)) ");
            params.add(driver);
            params.add(userId);
            params.add(userId);
        } else {
            where.append(" AND (Apply.APPLYUSER = ? OR find_in_set(?, Apply.INTERNALPASSENGER))");
            params.add(userId);
            params.add(userId);
        }
        where.append(" AND Dispatch.DEPARTURESTATUS <> ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        where.append(" AND Apply.DISPATCHSTATUS = ? ");
        params.add(DispatchStatus.CompleteDispatch.getCode());

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(DISTINCT Dispatch.Id) FROM BO_EU_VM_VEHICLEDISPATCH AS Dispatch " +
                        " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS Apply  ON Dispatch.APPLICATION = Apply.Id " +
                        " WHERE Apply.STATUS = 1 AND Dispatch.STATUS = 1 ")
                .append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }


    public List<VehicleDispatchModel> queryVehicleDispatch(String application) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_VM_VEHICLEDISPATCH AS Dispatch  WHERE STATUS = 1 AND APPLICATION = ? ");
        return DBSql.query(sql.toString(), new VehicleDispatchDao.VehicleDispatchModelMapper(), new Object[]{application});
    }

    private static class VehicleOutPageVoMapper implements RowMapper<VehicleOutPageVo> {
        private VehicleOutPageVoMapper() {
        }

        public VehicleOutPageVo mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleOutPageVo model = new VehicleOutPageVo();
            model.setId(rs.getString(VehicleDispatchModel.FIELD_ID));
            model.setApplyId(rs.getString("ApplyId"));
            model.setVehicleUsageTime(rs.getTimestamp(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME));
            model.setDepartureLocation(rs.getString(VehicleApplicationModel.FIELD_DEPARTURELOCATION));
            model.setDestination(rs.getString(VehicleApplicationModel.FIELD_DESTINATION));
            model.setInternalPassenger(rs.getString(VehicleApplicationModel.FIELD_INTERNALPASSENGER));
            model.setPassengerInformation(rs.getString(VehicleApplicationModel.FIELD_PASSENGERINFORMATION));
            model.setApplyUser(rs.getString(VehicleApplicationModel.FIELD_APPLYUSER));
            model.setContactPhone(rs.getString(VehicleApplicationModel.FIELD_CONTACTPHONE));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setDepartureStatus(rs.getInt(VehicleDispatchModel.FIELD_DEPARTURESTATUS));
            model.setUseVehicleType(rs.getInt(VehicleDispatchModel.FIELD_USEVEHICLETYPE));
            model.setExistFlight(rs.getBoolean(VehicleApplicationModel.FIELD_EXISTFLIGHT));
            model.setFlightNumber(rs.getString(VehicleApplicationModel.FIELD_FLIGHTNUMBER));
            model.setFlightArrivalTime(rs.getTimestamp(VehicleApplicationModel.FIELD_FLIGHTARRIVALTIME));
            return model;
        }
    }

    private static class VehicleDispatchModelMapper implements RowMapper<VehicleDispatchModel> {
        private VehicleDispatchModelMapper() {
        }

        public VehicleDispatchModel mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleDispatchModel model = new VehicleDispatchModel();
            model.setId(rs.getString(VehicleDispatchModel.FIELD_ID));
            model.setCreateUser(rs.getString(VehicleDispatchModel.FIELD_CREATEUSER));
            model.setCreateDate(rs.getTimestamp(VehicleDispatchModel.FIELD_CREATEDATE));
            model.setOrgId(rs.getString(VehicleDispatchModel.FIELD_ORGID));
            model.setApplication(rs.getString(VehicleDispatchModel.FIELD_APPLICATION));
            model.setUseVehicleType(rs.getInt(VehicleDispatchModel.FIELD_USEVEHICLETYPE));
            model.setLicensePlateNumber(rs.getString(VehicleDispatchModel.FIELD_LICENSEPLATENUMBER));
            model.setVehicle(rs.getString(VehicleDispatchModel.FIELD_VEHICLE));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setDepartureTime(rs.getTimestamp(VehicleDispatchModel.FIELD_DEPARTURETIME));
            model.setReturnTime(rs.getTimestamp(VehicleDispatchModel.FIELD_RETURNTIME));
            model.setContactPhone(rs.getString(VehicleDispatchModel.FIELD_CONTACTPHONE));
            model.setDepartureStatus(rs.getInt(VehicleDispatchModel.FIELD_DEPARTURESTATUS));
            model.setStatus(rs.getBoolean(VehicleDispatchModel.FIELD_STATUS));
            model.setMessageModelId(rs.getString(VehicleDispatchModel.FIELD_MESSAGEMODELID));
            //对应DevDemoModel类中定义的所有属性
            return model;
        }
    }


    public List<VehicleApplicationDispatchVo> queryUnCompleteDispatch(String application) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(" AND A.DISPATCHSTATUS <> ? ");
        params.add(DispatchStatus.CancelDispatch.getCode());
        where.append(" AND D.DEPARTURESTATUS <> ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        if (!Strings.isBlank(application)) {
            where.append(" AND A.ID = ? ");
            params.add(application);
        }
        sql.append("SELECT D.*, A.VEHICLEUSAGETIME AS APPLYDEPARTURETIME, A.EXPECTEDENDTIME AS APPLYRETURNTIME FROM BO_EU_VM_VEHICLEDISPATCH AS D" +
                        " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS A ON A.ID = D.APPLICATION" +
                        " WHERE A.STATUS = 1 AND D.STATUS = 1 ")
                .append(where);
        return DBSql.query(sql.toString(), new VehicleDispatchDao.VehicleApplicationDispatchVoMapper(), params.toArray());
    }

    private static class VehicleApplicationDispatchVoMapper implements RowMapper<VehicleApplicationDispatchVo> {
        private VehicleApplicationDispatchVoMapper() {
        }

        public VehicleApplicationDispatchVo mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleApplicationDispatchVo model = new VehicleApplicationDispatchVo();
            model.setId(rs.getString(VehicleDispatchModel.FIELD_ID));
            model.setCreateUser(rs.getString(VehicleDispatchModel.FIELD_CREATEUSER));
            model.setCreateDate(rs.getTimestamp(VehicleDispatchModel.FIELD_CREATEDATE));
            model.setOrgId(rs.getString(VehicleDispatchModel.FIELD_ORGID));
            model.setApplication(rs.getString(VehicleDispatchModel.FIELD_APPLICATION));
            model.setUseVehicleType(rs.getInt(VehicleDispatchModel.FIELD_USEVEHICLETYPE));
            model.setLicensePlateNumber(rs.getString(VehicleDispatchModel.FIELD_LICENSEPLATENUMBER));
            model.setVehicle(rs.getString(VehicleDispatchModel.FIELD_VEHICLE));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setDepartureTime(rs.getTimestamp(VehicleDispatchModel.FIELD_DEPARTURETIME));
            model.setReturnTime(rs.getTimestamp(VehicleDispatchModel.FIELD_RETURNTIME));
            model.setContactPhone(rs.getString(VehicleDispatchModel.FIELD_CONTACTPHONE));
            model.setDepartureStatus(rs.getInt(VehicleDispatchModel.FIELD_DEPARTURESTATUS));
            model.setStatus(rs.getBoolean(VehicleDispatchModel.FIELD_STATUS));
            model.setApplyReturnTime(rs.getTimestamp("APPLYRETURNTIME"));
            model.setApplyDepartureTime(rs.getTimestamp("APPLYDEPARTURETIME"));
            //对应DevDemoModel类中定义的所有属性
            return model;
        }
    }

    public List<VehicleOutStatisticsVo> queryVehicleOutStatisticsByPage(List<String> orgIds,
                                                                        Integer start,
                                                                        Integer size,
                                                                        Date startTime,
                                                                        Date endTime,
                                                                        Integer vehicleType) {

        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "Apply"));
        List<Object> params = new ArrayList<>(orgIds);
        if (startTime != null) {
            where.append(" AND Dispatch.DEPARTURETIME >= ? ");
            params.add(startTime);
        }
        if (endTime != null) {
            where.append(" AND Dispatch.DEPARTURETIME <= ? ");
            params.add(endTime);
        }
        if(vehicleType != null){
            if (vehicleType == VehicleSource.Inside.getCode()) {
                where.append(" AND Dispatch.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.Internal.getCode());
            }
            if (vehicleType == VehicleSource.External.getCode()) {
                where.append(" AND Dispatch.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.External.getCode());
            }
            if (vehicleType == 2) {
                where.append(" AND Dispatch.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.Other.getCode());
            }
        }
        where.append(" AND Apply.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND Apply.DISPATCHSTATUS = ? ");
        params.add(DispatchStatus.CompleteDispatch.getCode());

        where.append(" AND Dispatch.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT Dispatch.Id, Dispatch.LICENSEPLATENUMBER, Dispatch.DEPARTURETIME, Dispatch.RETURNTIME, " +
                        " Dispatch.USEVEHICLETYPE, Dispatch.DRIVER, Apply.DESTINATION, Apply.DEPARTURELOCATION, Apply.DEPARTMENT, " +
                        " Apply.APPLYUSER, V.VEHICLESOURCE, V.Id AS VEHICLE " +
                        " FROM BO_EU_VM_VEHICLEDISPATCH AS Dispatch " +
                        " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS Apply ON Dispatch.APPLICATION = Apply.Id " +
                        " LEFT JOIN BO_EU_VEHICLE AS V ON V.Id = Dispatch.VEHICLE " +
                        " WHERE Apply.STATUS = 1 AND Dispatch.STATUS = 1 AND Apply.ISCOMPLETE = 1 ")
                .append(where)
                .append(" ORDER BY Dispatch.DEPARTURETIME DESC ")
                .append(" LIMIT ?,? ");
        params.add(start);
        params.add(size);
        return DBSql.query(sql.toString(), new VehicleDispatchDao.VehicleOutStatisticsVoMapper(), params.toArray());
    }

    public Integer queryVehicleOutStatisticsCount(
            List<String> orgIds,
            Date startTime,
            Date endTime,
            Integer vehicleType) {
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "Apply"));
        List<Object> params = new ArrayList<>(orgIds);
        if (startTime != null) {
            where.append(" AND Dispatch.DEPARTURETIME >= ? ");
            params.add(startTime);
        }
        if (endTime != null) {
            where.append(" AND Dispatch.RETURNTIME <= ? ");
            params.add(endTime);
        }
        if(vehicleType != null){
            if (vehicleType == VehicleSource.Inside.getCode()) {
                where.append(" AND Dispatch.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.Internal.getCode());
            }
            if (vehicleType == VehicleSource.External.getCode()) {
                where.append(" AND Dispatch.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.External.getCode());
            }
            if (vehicleType == 2) {
                where.append(" AND Dispatch.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.Other.getCode());
            }
        }
        where.append(" AND Apply.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND Apply.DISPATCHSTATUS = ? ");
        params.add(DispatchStatus.CompleteDispatch.getCode());

        where.append(" AND Dispatch.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(DISTINCT Dispatch.Id) " +
                        " FROM BO_EU_VM_VEHICLEDISPATCH AS Dispatch " +
                        " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS Apply ON Dispatch.APPLICATION = Apply.Id " +
                        " LEFT JOIN BO_EU_VEHICLE AS V ON V.Id = Dispatch.VEHICLE " +
                        " WHERE Apply.STATUS = 1 AND Dispatch.STATUS = 1 AND Apply.ISCOMPLETE = 1 ")
                .append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }


    private static class VehicleOutStatisticsVoMapper implements RowMapper<VehicleOutStatisticsVo> {
        private VehicleOutStatisticsVoMapper() {
        }

        public VehicleOutStatisticsVo mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleOutStatisticsVo model = new VehicleOutStatisticsVo();
            model.setId(rs.getString(VehicleDispatchModel.FIELD_ID));
            model.setLicensePlateNumber(rs.getString(VehicleDispatchModel.FIELD_LICENSEPLATENUMBER));
            model.setDepartureTime(rs.getTimestamp(VehicleDispatchModel.FIELD_DEPARTURETIME));
            model.setReturnTime(rs.getTimestamp(VehicleDispatchModel.FIELD_RETURNTIME));
            model.setUseVehicleType(rs.getInt(VehicleDispatchModel.FIELD_USEVEHICLETYPE));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setDepartureLocation(rs.getString(VehicleApplicationModel.FIELD_DEPARTURELOCATION));
            model.setDestination(rs.getString(VehicleApplicationModel.FIELD_DESTINATION));
            model.setApplyUser(rs.getString(VehicleApplicationModel.FIELD_APPLYUSER));
            model.setDepartment(rs.getString(VehicleApplicationModel.FIELD_DEPARTMENT));
            model.setVehicleSource(rs.getInt(VehicleModel.FIELD_VEHICLESOURCE));
            model.setVehicle(rs.getString("VEHICLE"));
            return model;
        }
    }
}
