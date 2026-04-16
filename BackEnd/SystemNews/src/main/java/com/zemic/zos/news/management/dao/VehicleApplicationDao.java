package com.zemic.zos.news.management.dao;

import com.actionsoft.bpms.commons.database.RowMapper;
import com.actionsoft.bpms.commons.mvc.dao.DaoObject;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.bpms.util.UtilDate;
import com.actionsoft.exception.AWSDataAccessException;
import com.alibaba.fastjson.JSON;
import com.alipay.remoting.util.StringUtils;
import com.rometools.utils.Strings;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.enums.*;
import com.zemic.zos.news.management.vo.DepartureCalendarVo;
import com.zemic.zos.news.management.vo.ExportDataVo;
import com.zemic.zos.news.management.vo.VehicleOutRecordVo;
import com.zemic.zos.news.management.model.ApprovalAuthorityModel;
import com.zemic.zos.news.management.model.VehicleApplicationModel;
import com.zemic.zos.news.management.model.VehicleDispatchModel;
import com.zemic.zos.news.management.model.VehicleModel;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

public class VehicleApplicationDao extends DaoObject<VehicleApplicationModel> {


    public VehicleApplicationModel queryById(String id) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM BO_EU_VEHICLEAPPLICATION WHERE ID = ?");
        List<VehicleApplicationModel> list = DBSql.query(sql.toString(), new VehicleApplicationDao.VehicleApplicationModelMapper(),
                new Object[]{id});
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public int insert(VehicleApplicationModel vehicleApplicationModel) throws AWSDataAccessException {
        vehicleApplicationModel.setId(UUIDGener.getUUID());
        Map<String, Object> paramsMap = new HashMap();
        if (vehicleApplicationModel.getId() == null) {
            paramsMap.put(VehicleApplicationModel.FIELD_ID, UUIDGener.getUUID());
        } else {
            paramsMap.put(VehicleApplicationModel.FIELD_ID, vehicleApplicationModel.getId());
        }
        paramsMap.put(VehicleApplicationModel.FIELD_ORGID, vehicleApplicationModel.getOrgId());
        paramsMap.put(VehicleApplicationModel.FIELD_CREATEDATE, vehicleApplicationModel.getCreateDate());
        paramsMap.put(VehicleApplicationModel.FIELD_CREATEUSER, vehicleApplicationModel.getCreateUser());

        System.out.println("paramsMap" + JSON.toJSONString(paramsMap));
        paramsMap.put(VehicleApplicationModel.FIELD_ISEND, vehicleApplicationModel.getIsEnd() != null && vehicleApplicationModel.getIsEnd() == 1);
        paramsMap.put(VehicleApplicationModel.FIELD_APPLYNO, vehicleApplicationModel.getApplyNo());
        paramsMap.put(VehicleApplicationModel.FIELD_APPLYUSER, vehicleApplicationModel.getApplyUser());
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME, vehicleApplicationModel.getVehicleUsageTime());
        paramsMap.put(VehicleApplicationModel.FIELD_DESTINATION, vehicleApplicationModel.getDestination());
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLE, vehicleApplicationModel.getVehicle());
        paramsMap.put(VehicleApplicationModel.FIELD_REASON, vehicleApplicationModel.getReason());
        paramsMap.put(VehicleApplicationModel.FIELD_APPROVALSTATUS, vehicleApplicationModel.getApprovalStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_APPLYTIME, vehicleApplicationModel.getApplyTime());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTMENT, vehicleApplicationModel.getDepartment());
        paramsMap.put(VehicleApplicationModel.FIELD_APPROVALLEVEL, vehicleApplicationModel.getApprovalLevel());
        paramsMap.put(VehicleApplicationModel.FIELD_FILES, vehicleApplicationModel.getFiles());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTURETIME, vehicleApplicationModel.getDepartureTime());
        paramsMap.put(VehicleApplicationModel.FIELD_RETURNTIME, vehicleApplicationModel.getReturnTime());
        paramsMap.put(VehicleApplicationModel.FIELD_CONTACTPHONE, vehicleApplicationModel.getContactPhone());

        paramsMap.put(VehicleApplicationModel.FIELD_PASSENGERNUMBER, vehicleApplicationModel.getPassengerNumber());
        paramsMap.put(VehicleApplicationModel.FIELD_PASSENGERINFORMATION, vehicleApplicationModel.getPassengerInformation());
        paramsMap.put(VehicleApplicationModel.FIELD_RIDETYPE, vehicleApplicationModel.getRideType());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTURELOCATION, vehicleApplicationModel.getDepartureLocation());
        paramsMap.put(VehicleApplicationModel.FIELD_DISPATCHSTATUS, vehicleApplicationModel.getDispatchStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLENUMBER, vehicleApplicationModel.getVehicleNumber());
        paramsMap.put(VehicleApplicationModel.FIELD_INTERNALPASSENGER, vehicleApplicationModel.getInternalPassenger());
        paramsMap.put(VehicleApplicationModel.FIELD_EXPECTEDENDTIME, vehicleApplicationModel.getExpectedEndTime());
        System.out.println("getExpectedEndTime---" + vehicleApplicationModel.getExpectedEndTime());
        paramsMap.put(VehicleApplicationModel.FIELD_STATUS, vehicleApplicationModel.getStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTURESTATUS, vehicleApplicationModel.getDepartureStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_DISPATCHUSER, vehicleApplicationModel.getDispatchUser());
        paramsMap.put(VehicleApplicationModel.FIELD_DISPATCHTIME, vehicleApplicationModel.getDispatchTime());

        paramsMap.put(VehicleApplicationModel.FIELD_ISCOMPLETE, vehicleApplicationModel.getIsComplete());

        if (vehicleApplicationModel.getMessageModelId() == null) {
            paramsMap.put(VehicleApplicationModel.FIELD_MESSAGEMODELID, UUIDGener.getUUID());
        } else {
            paramsMap.put(VehicleApplicationModel.FIELD_MESSAGEMODELID, vehicleApplicationModel.getMessageModelId());
        }
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLETYPE, vehicleApplicationModel.getVehicleType());
        paramsMap.put(VehicleApplicationModel.FIELD_EXISTFLIGHT, vehicleApplicationModel.isExistFlight());
        paramsMap.put(VehicleApplicationModel.FIELD_FLIGHTNUMBER, vehicleApplicationModel.getFlightNumber());
        paramsMap.put(VehicleApplicationModel.FIELD_FLIGHTARRIVALTIME, vehicleApplicationModel.getFlightArrivalTime());
        paramsMap.put(VehicleApplicationModel.FIELD_FOLLOWCAR, vehicleApplicationModel.isFollowCar());
        paramsMap.put(VehicleApplicationModel.FIELD_FOLLOWCARUSER, vehicleApplicationModel.getFollowCarUser());
        paramsMap.put(VehicleApplicationModel.FIELD_FOLLOWPHONE, vehicleApplicationModel.getFollowPhone());
        paramsMap.put(VehicleApplicationModel.FIELD_USEVEHICLEREASON, vehicleApplicationModel.getUseVehicleReason());
        paramsMap.put(VehicleApplicationModel.FIELD_OFFCITYVEHICLE, vehicleApplicationModel.isOffCityVehicle());
        //其他字段参考以上代码进行编写
        return DBSql.update(DBSql.getInsertStatement(VehicleApplicationModel.DATABASE_ENTITY, paramsMap), paramsMap);
    }

    @Override
    public int update(VehicleApplicationModel vehicleApplicationModel) throws AWSDataAccessException {
        Map<String, Object> paramsMap = new HashMap();
        paramsMap.put(VehicleApplicationModel.FIELD_ORGID, vehicleApplicationModel.getOrgId());
        paramsMap.put(VehicleApplicationModel.FIELD_UPDATEDATE, vehicleApplicationModel.getUpdateDate());
        paramsMap.put(VehicleApplicationModel.FIELD_UPDATEUSER, vehicleApplicationModel.getUpdateUser());
        paramsMap.put(VehicleApplicationModel.FIELD_ISEND, vehicleApplicationModel.getIsEnd() != null && vehicleApplicationModel.getIsEnd() == 1);
        paramsMap.put(VehicleApplicationModel.FIELD_APPLYNO, vehicleApplicationModel.getApplyNo());
        paramsMap.put(VehicleApplicationModel.FIELD_APPLYUSER, vehicleApplicationModel.getApplyUser());
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME, vehicleApplicationModel.getVehicleUsageTime());
        paramsMap.put(VehicleApplicationModel.FIELD_DESTINATION, vehicleApplicationModel.getDestination());
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLE, vehicleApplicationModel.getVehicle());
        paramsMap.put(VehicleApplicationModel.FIELD_REASON, vehicleApplicationModel.getReason());
        paramsMap.put(VehicleApplicationModel.FIELD_APPROVALSTATUS, vehicleApplicationModel.getApprovalStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_APPLYTIME, vehicleApplicationModel.getApplyTime());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTMENT, vehicleApplicationModel.getDepartment());
        paramsMap.put(VehicleApplicationModel.FIELD_APPROVALLEVEL, vehicleApplicationModel.getApprovalLevel());
        paramsMap.put(VehicleApplicationModel.FIELD_FILES, vehicleApplicationModel.getFiles());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTURETIME, vehicleApplicationModel.getDepartureTime());
        paramsMap.put(VehicleApplicationModel.FIELD_RETURNTIME, vehicleApplicationModel.getReturnTime());
        paramsMap.put(VehicleApplicationModel.FIELD_CONTACTPHONE, vehicleApplicationModel.getContactPhone());

        paramsMap.put(VehicleApplicationModel.FIELD_PASSENGERNUMBER, vehicleApplicationModel.getPassengerNumber());
        paramsMap.put(VehicleApplicationModel.FIELD_PASSENGERINFORMATION, vehicleApplicationModel.getPassengerInformation());
        paramsMap.put(VehicleApplicationModel.FIELD_RIDETYPE, vehicleApplicationModel.getRideType());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTURELOCATION, vehicleApplicationModel.getDepartureLocation());
        paramsMap.put(VehicleApplicationModel.FIELD_DISPATCHSTATUS, vehicleApplicationModel.getDispatchStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLENUMBER, vehicleApplicationModel.getVehicleNumber());
        paramsMap.put(VehicleApplicationModel.FIELD_INTERNALPASSENGER, vehicleApplicationModel.getInternalPassenger());
        paramsMap.put(VehicleApplicationModel.FIELD_EXPECTEDENDTIME, vehicleApplicationModel.getExpectedEndTime());
        paramsMap.put(VehicleApplicationModel.FIELD_STATUS, vehicleApplicationModel.getStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_DEPARTURESTATUS, vehicleApplicationModel.getDepartureStatus());
        paramsMap.put(VehicleApplicationModel.FIELD_DISPATCHUSER, vehicleApplicationModel.getDispatchUser());
        paramsMap.put(VehicleApplicationModel.FIELD_DISPATCHTIME, vehicleApplicationModel.getDispatchTime());

        paramsMap.put(VehicleApplicationModel.FIELD_ISCOMPLETE, vehicleApplicationModel.getIsComplete());

        if (vehicleApplicationModel.getMessageModelId() == null) {
            paramsMap.put(VehicleApplicationModel.FIELD_MESSAGEMODELID, UUIDGener.getUUID());
        } else {
            paramsMap.put(VehicleApplicationModel.FIELD_MESSAGEMODELID, vehicleApplicationModel.getMessageModelId());
        }
        paramsMap.put(VehicleApplicationModel.FIELD_VEHICLETYPE, vehicleApplicationModel.getVehicleType());
        paramsMap.put(VehicleApplicationModel.FIELD_EXISTFLIGHT, vehicleApplicationModel.isExistFlight());
        paramsMap.put(VehicleApplicationModel.FIELD_FLIGHTNUMBER, vehicleApplicationModel.getFlightNumber());
        paramsMap.put(VehicleApplicationModel.FIELD_FLIGHTARRIVALTIME, vehicleApplicationModel.getFlightArrivalTime());
        paramsMap.put(VehicleApplicationModel.FIELD_FOLLOWCAR, vehicleApplicationModel.isFollowCar());
        paramsMap.put(VehicleApplicationModel.FIELD_FOLLOWCARUSER, vehicleApplicationModel.getFollowCarUser());
        paramsMap.put(VehicleApplicationModel.FIELD_FOLLOWPHONE, vehicleApplicationModel.getFollowPhone());
        paramsMap.put(VehicleApplicationModel.FIELD_USEVEHICLEREASON, vehicleApplicationModel.getUseVehicleReason());
        paramsMap.put(VehicleApplicationModel.FIELD_OFFCITYVEHICLE, vehicleApplicationModel.isOffCityVehicle());
        return super.update(vehicleApplicationModel.getId(), paramsMap);
    }

    @Override
    public String entityName() {
        return VehicleApplicationModel.DATABASE_ENTITY;
    }

    @Override
    public RowMapper<VehicleApplicationModel> rowMapper() {
        return null;
    }

    public List<VehicleApplicationModel> queryAllNotApproval(List<String> orgIds,
                                                             List<ApprovalAuthorityModel> approvalLevels,
                                                             Integer startNum,
                                                             Integer size) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND APPROVALSTATUS IN (1,2) ");
        if (!CollectionUtils.isEmpty(approvalLevels)) {
            List<String> sqlLevel = new ArrayList<>();
            for (ApprovalAuthorityModel approvalLevel : approvalLevels) {
                if (Strings.isEmpty(approvalLevel.getDepartment())) {
                    sqlLevel.add("APPROVALLEVEL = ? ");
                    params.add(approvalLevel.getApprovalLevel());
                } else {
                    sqlLevel.add(" (APPROVALLEVEL = ? AND find_in_set(DEPARTMENT,?) > 0 ) ");
                    params.add(approvalLevel.getApprovalLevel());
                    params.add(approvalLevel.getDepartment());
                }
            }
            where.append(" AND ( ");
            where.append(String.join(" OR ", sqlLevel));
            where.append(")");
        }
        sql.append("SELECT * FROM (" +
                        "SELECT * FROM BO_EU_VEHICLEAPPLICATION WHERE STATUS=1 ")
                .append(where).append(" ORDER BY CREATEDATE DESC ")
                .append(
                        ") AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(size);
        return DBSql.query(sql.toString(), new VehicleApplicationDao.VehicleApplicationModelMapper(), params.toArray());
    }

    public Integer queryUnApprovalCount(List<String> orgIds,
                                        List<ApprovalAuthorityModel> approvalLevels) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND APPROVALSTATUS IN (1,2) ");
        if (!CollectionUtils.isEmpty(approvalLevels)) {
            List<String> sqlLevel = new ArrayList<>();
            for (ApprovalAuthorityModel approvalLevel : approvalLevels) {
                if (Strings.isEmpty(approvalLevel.getDepartment())) {
                    sqlLevel.add("APPROVALLEVEL = ? ");
                    params.add(approvalLevel.getApprovalLevel());
                } else {
                    sqlLevel.add(" ( APPROVALLEVEL = ? AND find_in_set(DEPARTMENT,?) > 0 ) ");
                    params.add(approvalLevel.getApprovalLevel());
                    params.add(approvalLevel.getDepartment());
                }
            }
            where.append(" AND ( ");
            where.append(String.join(" OR ", sqlLevel));
            where.append(")");
        }
        sql.append("SELECT COUNT(Id) FROM BO_EU_VEHICLEAPPLICATION WHERE STATUS = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }


    public List<VehicleApplicationModel> queryApproval(List<String> orgIds,
                                                       String userId,
                                                       Integer startNum,
                                                       Integer endNum, Date startDate, Date endDate) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "Apply"));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND APPROVALUSER = ? ");
        params.add(userId);
        if (startDate != null) {
            where.append(" AND APPLYTIME >= ? ");
            params.add(startDate);
        }
        if (startDate != null) {
            where.append(" AND APPLYTIME <= ? ");
            params.add(endDate);
        }
        sql.append("SELECT DISTINCT Apply.* FROM  BO_EU_VEHICLEAPPLICATION AS Apply " +
                        " LEFT JOIN BO_EU_APPROVALRECORD AS Record ON Apply.Id = Record.APPLICATIONID WHERE Apply.STATUS=1 ")
                .append(where).append(" ORDER BY Apply.CREATEDATE DESC ")
                .append(" LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        return DBSql.query(sql.toString(), new VehicleApplicationDao.VehicleApplicationModelMapper(), params.toArray());
    }

    public Integer queryApprovalCount(List<String> orgIds, String userId, Date startDate, Date endDate) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "Apply"));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND APPROVALUSER = ? ");
        params.add(userId);
        if (startDate != null) {
            where.append(" AND APPLYTIME >= ? ");
            params.add(startDate);
        }
        if (startDate != null) {
            where.append(" AND APPLYTIME <= ? ");
            params.add(endDate);
        }
        sql.append("SELECT COUNT(DISTINCT Apply.Id) FROM  BO_EU_VEHICLEAPPLICATION AS Apply " +
                        " LEFT JOIN BO_EU_APPROVALRECORD AS Record ON Apply.Id = Record.APPLICATIONID WHERE Apply.STATUS=1 ")
                .append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public int queryDriverCount(String userId) {
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT COUNT(Id) FROM BO_EU_VEHICLEAPPLICATION WHERE STATUS = 1 AND APPLYUSER = ?");
        return DBSql.getInt(sql.toString(), new Object[]{userId});
    }

    public int queryVehicleCount(String vehicle) {
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT COUNT(Id) FROM BO_EU_VEHICLEAPPLICATION WHERE VEHICLE = ?");
        return DBSql.getInt(sql.toString(), new Object[]{vehicle});
    }


    /**
     * @param startNum
     * @param endNum
     * @param isComplete 是否结束
     * @param uid
     * @param orgId
     * @return
     */
    public List<VehicleApplicationModel> queryByPage(Integer startNum, Integer endNum, boolean isComplete, String uid, String orgId, Date startDate, Date endDate) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(" AND ISCOMPLETE = ? ");
        params.add(isComplete);
        if (startDate != null) {
            where.append(" AND APPLYTIME >= ? ");
            params.add(startDate);
        }
        if (endDate != null) {
            where.append(" AND APPLYTIME <= ? ");
            params.add(endDate);
        }

        where.append(" AND APPLYUSER = ? ");
        params.add(uid);
        sql.append("SELECT * FROM (" +
                        "SELECT * FROM BO_EU_VEHICLEAPPLICATION WHERE STATUS=1 ")
                .append(where).append(" ORDER BY CREATEDATE DESC ")
                .append(
                        ") AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        return DBSql.query(sql.toString(), new VehicleApplicationDao.VehicleApplicationModelMapper(), params.toArray());
    }

    public Integer queryCount(boolean isComplete, String uid, String orgId, Date startDate, Date endDate) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();

        where.append(" AND ISCOMPLETE = ? ");
        params.add(isComplete);

        if (startDate != null) {
            where.append(" AND APPLYTIME >= ? ");
            params.add(startDate);
        }
        if (endDate != null) {
            where.append(" AND APPLYTIME <= ? ");
            params.add(endDate);
        }
        where.append(" AND APPLYUSER = ? ");
        params.add(uid);
        sql.append("SELECT COUNT(Id) FROM BO_EU_VEHICLEAPPLICATION WHERE STATUS = 1").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public List<VehicleOutRecordVo> vehicleOutRecordByPage(List<String> orgIds,
                                                           String vehicleId,
                                                           String driverId,
                                                           Integer startNum,
                                                           Integer endNum) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "Apply"));
        List<Object> params = new ArrayList<>(orgIds);

        where.append(" AND V.USEVEHICLETYPE <> ? ");
        params.add(UseVehicleType.Other.getCode());
        where.append(" AND Apply.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND V.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());

        if (StringUtils.isNotEmpty(vehicleId)) {
            where.append(" AND V.VEHICLE = ? ");
            params.add(vehicleId);
        }
        if (StringUtils.isNotEmpty(driverId)) {
            where.append(" AND V.DRIVER = ? ");
            params.add(driverId);
        }
        sql.append(" SELECT * FROM (" +
                        " SELECT DISTINCT Apply.DEPARTURELOCATION,Apply.DESTINATION,Apply.VEHICLEUSAGETIME, " +
                        " Apply.INTERNALPASSENGER, Apply.PASSENGERINFORMATION, Apply.APPLYUSER, " +
                        " Apply.REASON, V.Id, V.DRIVER,  V.DEPARTURETIME,V.MILLAGE, V.FILES" +
                        " FROM BO_EU_VEHICLEAPPLICATION AS Apply " +
                        " LEFT JOIN BO_EU_VM_VEHICLEDISPATCH AS V ON Apply.ID = V.APPLICATION " +
                        " WHERE Apply.STATUS = 1 AND V.Status = 1")
                .append(where)
                .append(" ORDER BY DEPARTURETIME DESC ) AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(endNum);
        return DBSql.query(sql.toString(), new VehicleApplicationDao.VehicleOutRecordVoMapper(), params.toArray());
    }

    public Integer vehicleOutRecordCount(List<String> orgIds, String vehicleId, String driverId) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "Apply"));
        List<Object> params = new ArrayList<>(orgIds);

        where.append(" AND V.USEVEHICLETYPE <> ? ");
        params.add(UseVehicleType.Other.getCode());
        where.append(" AND Apply.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND V.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        if (StringUtils.isNotEmpty(vehicleId)) {
            where.append(" AND V.VEHICLE = ? ");
            params.add(vehicleId);
        }
        if (StringUtils.isNotEmpty(driverId)) {
            where.append(" AND V.DRIVER = ? ");
            params.add(driverId);
        }

        sql.append("SELECT COUNT(DISTINCT(V.Id)) FROM BO_EU_VEHICLEAPPLICATION AS Apply " +
                        " LEFT JOIN BO_EU_VM_VEHICLEDISPATCH AS V ON Apply.ID = V.APPLICATION " +
                        " WHERE Apply.STATUS = 1 AND V.Status = 1")
                .append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }


    public List<String> departureCalendar(List<String> orgIds, Date firstDay, Date endDay) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "A"));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND A.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND D.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        if (firstDay != null) {
            where.append(" AND D.DEPARTURETIME >= ? ");
            params.add(firstDay);
        }
        if (endDay != null) {
            where.append(" AND D.DEPARTURETIME < ? ");
            params.add(endDay);
        }

        sql.append(" SELECT DISTINCT RE.Result FROM ( " +
                " SELECT DATE_FORMAT(D.DEPARTURETIME,'%Y-%m-%d') as Result, D.DEPARTURETIME  " +
                " FROM BO_EU_VM_VEHICLEDISPATCH AS D" +
                " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS A ON A.ID = D.APPLICATION " +
                " WHERE A.STATUS = 1 AND D.STATUS = 1 ").append(where).append(" ORDER BY D.DEPARTURETIME ASC) AS RE ");
        return DBSql.getList(sql.toString(), String.class, params.toArray());
    }

    public List<DepartureCalendarVo> departureCalendarList(List<String> orgIds, Date firstDay, Date endDay, Integer startNum, Integer size) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "A"));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND A.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND D.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        if (firstDay != null) {
            where.append(" AND D.DEPARTURETIME >= ? ");
            params.add(firstDay);
        }
        if (endDay != null) {
            where.append(" AND D.DEPARTURETIME < ? ");
            params.add(endDay);
        }

        where.append("ORDER BY D.DEPARTURETIME ASC ");

        where.append(" ) AS RE LIMIT ?,? ");
        params.add(startNum);
        params.add(size);

        sql.append(" SELECT DISTINCT RE.* FROM ( " +
                " SELECT D.ID, A.Id AS APPLYID,A.APPLYNO,A.INTERNALPASSENGER,A.PASSENGERINFORMATION," +
                " A.DEPARTURELOCATION,A.DESTINATION, A.REASON, A.APPLYUSER,A.APPLYTIME, A.VEHICLEUSAGETIME, " +
                " D.DRIVER, D.VEHICLE, D.LICENSEPLATENUMBER, D.USEVEHICLETYPE, D.CONTACTPHONE AS DRIVERCONTACTPHONE, D.DEPARTURESTATUS, D.MILLAGE, D.FILES " +
                " FROM BO_EU_VM_VEHICLEDISPATCH AS D " +
                " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS A ON A.ID = D.APPLICATION " +
                " WHERE A.STATUS = 1 AND D.STATUS = 1 ").append(where);
        return DBSql.query(sql.toString(), new VehicleApplicationDao.DepartureCalendarVoMapper(), params.toArray());
    }

    public Integer departureCalendarCount(List<String> orgIds, Date firstDay, Date endDay) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "A"));
        List<Object> params = new ArrayList<>(orgIds);
        where.append(" AND A.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND D.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());
        if (firstDay != null) {
            where.append(" AND D.DEPARTURETIME >= ? ");
            params.add(firstDay);
        }
        if (endDay != null) {
            where.append(" AND D.DEPARTURETIME < ? ");
            params.add(endDay);
        }

        sql.append(
                " SELECT COUNT(DISTINCT D.ID) " +
                        " FROM BO_EU_VM_VEHICLEDISPATCH AS D " +
                        " LEFT JOIN BO_EU_VEHICLEAPPLICATION AS A ON A.ID = D.APPLICATION " +
                        " WHERE A.STATUS = 1 AND D.STATUS = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public List<VehicleApplicationModel> queryDispatchByPage(List<String> orgIds,
                                                             Integer startNum,
                                                             Integer size,
                                                             Date startDate,
                                                             Date endDate,
                                                             boolean isCompleted,
                                                             String dispatchUser, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);

        where.append(" AND A.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        if (isCompleted) {
            //我的调度页面
            where.append(" AND (A.DispatchStatus = ? OR A.DispatchStatus = ? ) ");
            params.add(DispatchStatus.CompleteDispatch.getCode());
            params.add(DispatchStatus.CancelDispatch.getCode());
        } else {
            where.append(" AND (A.DispatchStatus = ? OR (A.DispatchStatus = ? AND A.DepartureStatus = ?))");
            params.add(DispatchStatus.UnDispatch.getCode());
            params.add(DispatchStatus.CompleteDispatch.getCode());
            params.add(DepartureStatus.UnDeparture.getCode());
        }
        if (!Strings.isEmpty(dispatchUser)) {
            where.append(" AND A.DISPATCHUSER = ? ");
            params.add(dispatchUser);
        }
        if (startDate != null) {
            where.append(" AND A.DISPATCHTIME >= ? ");
            params.add(startDate);
        }
        if (endDate != null) {
            where.append(" AND A.DISPATCHTIME <= ? ");
            params.add(endDate);
        }
        if (!Strings.isBlank(search)) {
            where.append(" AND ( A.APPLYNO LIKE ? OR U.USERNAME LIKE ?) ");
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT * FROM (" +
                        " SELECT A.* FROM BO_EU_VEHICLEAPPLICATION AS A " +
                        " INNER JOIN ORGUSER AS U ON A.APPLYUSER = U.Id" +
                        " WHERE A.STATUS = 1 ")
                .append(where).append(" ORDER BY A.CREATEDATE DESC ")
                .append(" ) AS RESULT LIMIT ?, ? ");
        params.add(startNum);
        params.add(size);
        System.out.println(sql);
        return DBSql.query(sql.toString(), new VehicleApplicationDao.VehicleApplicationModelMapper(), params.toArray());
    }

    public Integer queryDispatchCount(List<String> orgIds,
                                      Date startDate,
                                      Date endDate,
                                      boolean isCompleted, String dispatchUser, String search) {
        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds));
        List<Object> params = new ArrayList<>(orgIds);

        where.append(" AND APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        if (isCompleted) {
            //我的调度页面
            where.append(" AND (A.DispatchStatus = ? OR A.DispatchStatus = ? ) ");
            params.add(DispatchStatus.CompleteDispatch.getCode());
            params.add(DispatchStatus.CancelDispatch.getCode());
        } else {
            where.append(" AND (A.DispatchStatus = ? OR (A.DispatchStatus = ? AND A.DepartureStatus = ?))");
            params.add(DispatchStatus.UnDispatch.getCode());
            params.add(DispatchStatus.CompleteDispatch.getCode());
            params.add(DepartureStatus.UnDeparture.getCode());
        }
        if (!Strings.isEmpty(dispatchUser)) {
            where.append(" AND A.DISPATCHUSER = ? ");
            params.add(dispatchUser);
        }
        if (startDate != null) {
            where.append(" AND A.DISPATCHTIME >= ? ");
            params.add(startDate);
        }
        if (endDate != null) {
            where.append(" AND A.DISPATCHTIME <= ? ");
            params.add(endDate);
        }
        if (!Strings.isBlank(search)) {
            where.append(" AND ( A.APPLYNO LIKE ? OR U.USERNAME LIKE ?) ");
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim() + "%");
        }
        sql.append("SELECT COUNT(A.Id) FROM BO_EU_VEHICLEAPPLICATION AS A " +
                " INNER JOIN ORGUSER AS U ON A.APPLYUSER = U.Id " +
                "WHERE A.STATUS = 1 ").append(where);
        return DBSql.getInt(sql.toString(), params.toArray());
    }

    public String queryMaxApplyNo() {
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = UtilDate.parseTsFromDate(dayFormat.format(new Date()));
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT APPLYNO FROM BO_EU_VEHICLEAPPLICATION WHERE CREATEDATE >= ? ORDER BY CREATEDATE DESC limit 1");
        return DBSql.getString(sql.toString(), new Object[]{date});
    }


    private static class VehicleApplicationModelMapper implements RowMapper<VehicleApplicationModel> {
        private VehicleApplicationModelMapper() {
        }

        public VehicleApplicationModel mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleApplicationModel model = new VehicleApplicationModel();
            model.setId(rs.getString(VehicleApplicationModel.FIELD_ID));
            model.setApplyNo(rs.getString(VehicleApplicationModel.FIELD_APPLYNO));
            model.setApplyUser(rs.getString(VehicleApplicationModel.FIELD_APPLYUSER));
            model.setVehicleUsageTime(rs.getTimestamp(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME));
            model.setDestination(rs.getString(VehicleApplicationModel.FIELD_DESTINATION));
            model.setVehicle(rs.getString(VehicleApplicationModel.FIELD_VEHICLE));
            model.setReason(rs.getString(VehicleApplicationModel.FIELD_REASON));
            model.setApprovalStatus(rs.getInt(VehicleApplicationModel.FIELD_APPROVALSTATUS));
            model.setApplyTime(rs.getTimestamp(VehicleApplicationModel.FIELD_APPLYTIME));
            model.setDepartment(rs.getString(VehicleApplicationModel.FIELD_DEPARTMENT));
            model.setApprovalLevel(rs.getInt(VehicleApplicationModel.FIELD_APPROVALLEVEL));
            model.setFiles(rs.getString(VehicleApplicationModel.FIELD_FILES));
            model.setDepartureTime(rs.getTimestamp(VehicleApplicationModel.FIELD_DEPARTURETIME));
            model.setReturnTime(rs.getTimestamp(VehicleApplicationModel.FIELD_RETURNTIME));
            model.setContactPhone(rs.getString(VehicleApplicationModel.FIELD_CONTACTPHONE));
            model.setPassengerNumber(rs.getInt(VehicleApplicationModel.FIELD_PASSENGERNUMBER));
            model.setPassengerInformation(rs.getString(VehicleApplicationModel.FIELD_PASSENGERINFORMATION));
            model.setRideType(rs.getInt(VehicleApplicationModel.FIELD_RIDETYPE));

            model.setDepartureLocation(rs.getString(VehicleApplicationModel.FIELD_DEPARTURELOCATION));
            model.setDispatchUser(rs.getString(VehicleApplicationModel.FIELD_DISPATCHUSER));
            model.setDispatchTime(rs.getTimestamp(VehicleApplicationModel.FIELD_DISPATCHTIME));
            model.setDispatchStatus(rs.getInt(VehicleApplicationModel.FIELD_DISPATCHSTATUS));
            model.setDepartureStatus(rs.getInt(VehicleApplicationModel.FIELD_DEPARTURESTATUS));
            model.setVehicleNumber(rs.getInt(VehicleApplicationModel.FIELD_VEHICLENUMBER));
            model.setInternalPassenger(rs.getString(VehicleApplicationModel.FIELD_INTERNALPASSENGER));
            model.setExpectedEndTime(rs.getTimestamp(VehicleApplicationModel.FIELD_EXPECTEDENDTIME));
            model.setStatus(rs.getBoolean(VehicleApplicationModel.FIELD_STATUS));
            model.setIsComplete(rs.getBoolean(VehicleApplicationModel.FIELD_ISCOMPLETE));
            model.setMessageModelId(rs.getString(VehicleApplicationModel.FIELD_MESSAGEMODELID));

            model.setVehicleType(rs.getInt(VehicleApplicationModel.FIELD_VEHICLETYPE));
            model.setExistFlight(rs.getBoolean(VehicleApplicationModel.FIELD_EXISTFLIGHT));
            model.setFlightNumber(rs.getString(VehicleApplicationModel.FIELD_FLIGHTNUMBER));
            model.setFlightArrivalTime(rs.getTimestamp(VehicleApplicationModel.FIELD_FLIGHTARRIVALTIME));
            model.setFollowCar(rs.getBoolean(VehicleApplicationModel.FIELD_FOLLOWCAR));
            model.setFollowCarUser(rs.getString(VehicleApplicationModel.FIELD_FOLLOWCARUSER));
            model.setFollowPhone(rs.getString(VehicleApplicationModel.FIELD_FOLLOWPHONE));
            model.setUseVehicleReason(rs.getString(VehicleApplicationModel.FIELD_USEVEHICLEREASON));
            model.setOffCityVehicle(rs.getBoolean(VehicleApplicationModel.FIELD_OFFCITYVEHICLE));
            return model;
        }
    }

    private static class VehicleOutRecordVoMapper implements RowMapper<VehicleOutRecordVo> {
        private VehicleOutRecordVoMapper() {
        }

        public VehicleOutRecordVo mapRow(ResultSet rs, int arg1) throws SQLException {
            VehicleOutRecordVo model = new VehicleOutRecordVo();
            model.setId(rs.getString(VehicleApplicationModel.FIELD_ID));
            model.setDepartureLocation(rs.getString(VehicleApplicationModel.FIELD_DEPARTURELOCATION));
            model.setDestination(rs.getString(VehicleApplicationModel.FIELD_DESTINATION));
            model.setVehicleUsageTime(rs.getTimestamp(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME));
            model.setPassengerInformation(rs.getString(VehicleApplicationModel.FIELD_PASSENGERINFORMATION));
            model.setInternalPassenger(rs.getString(VehicleApplicationModel.FIELD_INTERNALPASSENGER));
            model.setApplyUser(rs.getString(VehicleApplicationModel.FIELD_APPLYUSER));
            model.setReason(rs.getString(VehicleApplicationModel.FIELD_REASON));
            model.setDepartureTime(rs.getTimestamp(VehicleDispatchModel.FIELD_DEPARTURETIME));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setMillage(rs.getInt(VehicleDispatchModel.FIELD_MILLAGE));
            model.setFiles(rs.getString(VehicleDispatchModel.FIELD_FILES));
            return model;
        }
    }

    private static class DepartureCalendarVoMapper implements RowMapper<DepartureCalendarVo> {
        private DepartureCalendarVoMapper() {
        }

        public DepartureCalendarVo mapRow(ResultSet rs, int arg1) throws SQLException {
            DepartureCalendarVo model = new DepartureCalendarVo();
            model.setId(rs.getString(VehicleApplicationModel.FIELD_ID));
            model.setApplyId(rs.getString("APPLYID"));
            model.setApplyNo(rs.getString(VehicleApplicationModel.FIELD_APPLYNO));
            model.setApplyUser(rs.getString(VehicleApplicationModel.FIELD_APPLYUSER));
            model.setApplyTime(rs.getTimestamp(VehicleApplicationModel.FIELD_APPLYTIME));
            model.setVehicleUsageTime(rs.getTimestamp(VehicleApplicationModel.FIELD_VEHICLEUSAGETIME));
            model.setDepartureLocation(rs.getString(VehicleApplicationModel.FIELD_DEPARTURELOCATION));
            model.setDestination(rs.getString(VehicleApplicationModel.FIELD_DESTINATION));
            model.setReason(rs.getString(VehicleApplicationModel.FIELD_REASON));
            model.setInternalPassenger(rs.getString(VehicleApplicationModel.FIELD_INTERNALPASSENGER));
            model.setPassengerInformation(rs.getString(VehicleApplicationModel.FIELD_PASSENGERINFORMATION));
            model.setDepartureStatus(rs.getInt(VehicleDispatchModel.FIELD_DEPARTURESTATUS));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setVehicle(rs.getString(VehicleDispatchModel.FIELD_VEHICLE));
            model.setLicensePlateNumber(rs.getString(VehicleDispatchModel.FIELD_LICENSEPLATENUMBER));
            model.setUseVehicleType(rs.getInt(VehicleDispatchModel.FIELD_USEVEHICLETYPE));
            model.setDriverContactPhone(rs.getString("DRIVERCONTACTPHONE"));
            model.setMillage(rs.getInt(VehicleDispatchModel.FIELD_MILLAGE));
            model.setFiles(rs.getString(VehicleDispatchModel.FIELD_FILES));
            return model;
        }
    }

    public List<ExportDataVo> queryDownloadData(List<String> orgIds, Date startDate, Date endDate, Integer vehicleType) {

        StringBuilder sql = new StringBuilder();
        StringBuilder where = new StringBuilder();
        where.append(SystemNewsConstant.GetOrgFilterSql(orgIds, "A"));
        List<Object> params = new ArrayList<>(orgIds);
        if (startDate != null) {
            where.append(" AND D.DEPARTURETIME >= ? ");
            params.add(startDate);
        }
        if (endDate != null) {
            where.append(" AND D.DEPARTURETIME <= ? ");
            params.add(endDate);
        }
        if (vehicleType != null) {
            if (vehicleType == VehicleSource.Inside.getCode()) {
                where.append(" AND D.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.Internal.getCode());
            }
            if (vehicleType == VehicleSource.External.getCode()) {
                where.append(" AND D.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.External.getCode());
            }
            if (vehicleType == 2) {
                where.append(" AND D.USEVEHICLETYPE = ? ");
                params.add(UseVehicleType.Other.getCode());
            }
        }
        where.append(" AND A.APPROVALSTATUS = ? ");
        params.add(ApprovalStatus.ApprovalPass.getCode());
        where.append(" AND A.DISPATCHSTATUS = ? ");
        params.add(DispatchStatus.CompleteDispatch.getCode());

        where.append(" AND D.DEPARTURESTATUS = ? ");
        params.add(DepartureStatus.CompleteDeparture.getCode());


        where.append(" ORDER BY A.ApplyNo ASC, D.DEPARTURETIME ASC ");
        sql.append("SELECT D.ID, A.APPLYNO, A.APPLYUSER, A.APPLYTIME, A.DEPARTURELOCATION, A.DESTINATION," +
                        " A.INTERNALPASSENGER, A.PASSENGERINFORMATION, " +
                        "    D.LICENSEPLATENUMBER, D.USEVEHICLETYPE, " +
                        "    D.DEPARTURETIME, D.RETURNTIME, D.MILLAGE, V.VEHICLESOURCE,D.DRIVER, D.CONTACTPHONE " +
                        "    FROM BO_EU_VEHICLEAPPLICATION AS A " +
                        "    LEFT JOIN BO_EU_VM_VEHICLEDISPATCH AS D ON A.ID = D.APPLICATION " +
                        "    LEFT JOIN BO_EU_VEHICLE AS V ON V.ID = D.VEHICLE " +
                        "    WHERE A.STATUS = 1 AND D.STATUS = 1 AND A.ISCOMPLETE = 1")
                .append(where);

        return DBSql.query(sql.toString(), new VehicleApplicationDao.ExportDataVoMapper(), params.toArray());
    }


    private static class ExportDataVoMapper implements RowMapper<ExportDataVo> {
        private ExportDataVoMapper() {
        }

        public ExportDataVo mapRow(ResultSet rs, int arg1) throws SQLException {
            ExportDataVo model = new ExportDataVo();
            model.setApplyNo(rs.getString(VehicleApplicationModel.FIELD_APPLYNO));
            model.setApplyUser(rs.getString(VehicleApplicationModel.FIELD_APPLYUSER));
            model.setApplyTime(rs.getTimestamp(VehicleApplicationModel.FIELD_APPLYTIME));
            model.setDepartureLocation(rs.getString(VehicleApplicationModel.FIELD_DEPARTURELOCATION));
            model.setDestination(rs.getString(VehicleApplicationModel.FIELD_DESTINATION));
            model.setInternalPassenger(rs.getString(VehicleApplicationModel.FIELD_INTERNALPASSENGER));
            model.setPassengerInformation(rs.getString(VehicleApplicationModel.FIELD_PASSENGERINFORMATION));
            model.setLicensePlateNumber(rs.getString(VehicleDispatchModel.FIELD_LICENSEPLATENUMBER));
            model.setDepartureTime(rs.getTimestamp(VehicleDispatchModel.FIELD_DEPARTURETIME));
            model.setReturnTime(rs.getTimestamp(VehicleDispatchModel.FIELD_RETURNTIME));
            model.setMillage(rs.getString(VehicleDispatchModel.FIELD_MILLAGE));
            model.setVehicleSource(rs.getInt(VehicleModel.FIELD_VEHICLESOURCE));
            model.setUseVehicleType(rs.getInt(VehicleDispatchModel.FIELD_USEVEHICLETYPE));
            model.setDriver(rs.getString(VehicleDispatchModel.FIELD_DRIVER));
            model.setDriverMobile(rs.getString(VehicleDispatchModel.FIELD_CONTACTPHONE));
            return model;
        }
    }

}
