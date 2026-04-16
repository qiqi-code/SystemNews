package com.zemic.zos.news.management.plugin;

import com.actionsoft.bpms.bo.engine.BO;
import com.actionsoft.bpms.schedule.IJob;
import com.actionsoft.bpms.util.DBSql;
import com.actionsoft.sdk.local.SDK;
import com.zemic.zos.news.management.dao.VehicleApplicationDao;
import com.zemic.zos.news.management.dao.VehicleDispatchDao;
import com.zemic.zos.news.management.enums.DepartureStatus;
import com.zemic.zos.news.management.enums.UseVehicleType;
import com.zemic.zos.news.management.model.VehicleApplicationModel;
import com.zemic.zos.news.management.vo.VehicleApplicationDispatchVo;
import com.zemic.zos.news.management.model.VehicleDispatchModel;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 半小时：0 0/30 * * * ?
 */
public class ApplicationJob implements IJob {
    VehicleDispatchDao vehicleDispatchDao = new VehicleDispatchDao();
    VehicleApplicationDao vehicleApplicationDao = new VehicleApplicationDao();

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        //所有未完成的调度  包含内部和外部的
        List<VehicleApplicationDispatchVo> allDispatchModels = vehicleDispatchDao.queryUnCompleteDispatch(null);
        //外部车辆的调度信息
        List<VehicleApplicationDispatchVo> dispatchModels
                = allDispatchModels.stream().filter(x -> x.getUseVehicleType() == UseVehicleType.Other.getCode()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(dispatchModels)) {
            return;
        }
        Connection conn = null;
        try {
            conn = DBSql.open();
            Date currentDate = new Date();
            Map<String, List<VehicleApplicationDispatchVo>> applications = dispatchModels.stream().collect(Collectors.groupingBy(VehicleApplicationDispatchVo::getApplication));
            for (Map.Entry<String, List<VehicleApplicationDispatchVo>> application : applications.entrySet()) {
                if (application.getValue().stream().allMatch(x -> currentDate.compareTo(x.getApplyDepartureTime()) < 0)) {
                    //当前时间 没到 出车时间
                    continue;
                }
                //当前时间过了还车时间  订单全部结束

                VehicleApplicationModel vehicleApplicationModel = vehicleApplicationDao.queryById(application.getKey());
                DepartureStatus applyDepartureStatus = DepartureStatus.InDeparture;
                for (VehicleApplicationDispatchVo vehicleApplicationDispatchVo : application.getValue()) {
                    VehicleDispatchModel vehicleDispatchModel = vehicleDispatchDao.queryById(conn, vehicleApplicationDispatchVo.getId());
                    if (vehicleDispatchModel.getDepartureTime() == null) {
                        vehicleDispatchModel.setDepartureTime(vehicleApplicationDispatchVo.getApplyDepartureTime());
                        vehicleDispatchModel.setDepartureStatus(DepartureStatus.InDeparture.getCode());
                    }

                    if (vehicleDispatchModel.getReturnTime() == null
                            && vehicleApplicationDispatchVo.getApplyReturnTime() != null
                            && currentDate.compareTo(vehicleApplicationDispatchVo.getApplyReturnTime()) >= 0) {
                        vehicleDispatchModel.setReturnTime(vehicleApplicationDispatchVo.getApplyReturnTime());
                        vehicleDispatchModel.setDepartureStatus(DepartureStatus.CompleteDeparture.getCode());
                    }
                    List<BO> newDispatch = VehicleDispatchModel.getVehicleDispatchModelBO(Collections.singletonList(vehicleDispatchModel));
                    SDK.getBOAPI().update(VehicleDispatchModel.DATABASE_ENTITY, newDispatch.get(0), conn);
                }
                //所有未完成的调度 都是外部车辆且过了换车时间
                if (allDispatchModels.stream().filter(x -> x.getApplication().equals(application.getKey())).allMatch(x -> x.getUseVehicleType() == UseVehicleType.Other.getCode() && currentDate.compareTo(x.getApplyReturnTime()) >= 0)) {
                    applyDepartureStatus = DepartureStatus.CompleteDeparture;
                }
                vehicleApplicationModel.setDepartureStatus(applyDepartureStatus.getCode());
                vehicleApplicationModel.setIsComplete(applyDepartureStatus == DepartureStatus.CompleteDeparture);
                BO newApply = VehicleApplicationModel.getVehicleApplicationModelBO(vehicleApplicationModel);
                SDK.getBOAPI().update(VehicleApplicationModel.DATABASE_ENTITY, newApply, conn);
            }
        } finally {
            //开启连接后必须关闭数据库连接
            DBSql.close(conn, null, null);
        }
    }
}
