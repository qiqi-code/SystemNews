package com.zemic.zos.news.management.util;

import com.actionsoft.bpms.org.model.CompanyModel;
import com.actionsoft.bpms.org.model.DepartmentModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.sdk.local.SDK;
import com.zemic.zos.news.management.vo.DepartmentDropDown;
import com.zemic.zos.news.management.vo.UserDropDown;
import com.zemic.zos.news.management.dao.SystemPermissionDao;
import com.zemic.zos.news.management.model.SystemPermissionModel;
import org.bouncycastle.util.Strings;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrgUtil {


    /**
     * 查询单位下所有部门
     *
     * @param containUser containUser
     * @return DepartmentDropDown
     */
    public List<DepartmentDropDown> queryDepartmentList(UserContext userContext, boolean containUser) {
        SystemPermissionDao systemPermissionDao = new SystemPermissionDao();
        SystemPermissionModel systemPermissionModel = systemPermissionDao.queryByOrgId(userContext.getCompanyModel().getId());
        if (systemPermissionModel == null) {
            return getChildDepartmentByOrgId(userContext.getCompanyModel().getId(), containUser);
        }
        String[] orgIds = Strings.split(systemPermissionModel.getAuthorizedOrganization(), ',');
        List<DepartmentDropDown> results = new ArrayList<>();
        for (String orgId : orgIds) {
            CompanyModel company = SDK.getORGAPI().getCompanyById(orgId);
            DepartmentDropDown departmentDropDown = new DepartmentDropDown(company.getName(), company.getId(), false);
            departmentDropDown.setChildren(getChildDepartmentByOrgId(orgId, containUser));
            results.add(departmentDropDown);
        }
        return results;
    }

    private List<DepartmentDropDown> getChildDepartmentByOrgId(String orgId, boolean containUser) {
        List<DepartmentModel> departments = SDK.getORGAPI().getDepartmentsByCompanyId(1, orgId).stream().filter(x -> !x.isClosed()).collect(Collectors.toList());
        List<DepartmentDropDown> results = departments.stream().map(x -> new DepartmentDropDown(x.getName(), x.getId())).collect(Collectors.toList());
        if (!results.isEmpty()) {
            results.forEach(x -> {
                if (containUser) {
                    x.setUserDropDowns(SDK.getORGAPI().getAllUsersByDepartment(
                            x.getValue()).stream().filter(u -> !u.isClosed()).map(user -> new UserDropDown(user.getUniqueId(), user.getUID(), user.getUserName(), user.getUserNo(), user.getMobile())).collect(Collectors.toList()));
                }
                if (SDK.getORGAPI().isExistSubDepartment(x.getValue())) {
                    x.setChildren(queryChildDepartment(x.getValue(), containUser));
                }
            });
        }
        return results;
    }

    private List<DepartmentDropDown> queryChildDepartment(String department, boolean containUser) {
        List<DepartmentModel> departments = SDK.getORGAPI().getSubDepartments(department).stream().filter(x -> !x.isClosed()).collect(Collectors.toList());
        List<DepartmentDropDown> results = departments.stream().map(x -> new DepartmentDropDown(x.getName(), x.getId())).collect(Collectors.toList());
        if (!results.isEmpty()) {
            results.forEach(x -> {
                if (containUser) {
                    x.setUserDropDowns(
                            SDK.getORGAPI().getAllUsersByDepartment(x.getValue()).stream().filter(u -> !u.isClosed())
                                    .map(user -> new UserDropDown(user.getUniqueId(), user.getUID(), user.getUserName(), user.getUserNo(), user.getMobile()))
                                    .collect(Collectors.toList()));
                }
                if (SDK.getORGAPI().isExistSubDepartment(x.getValue())) {
                    List<DepartmentModel> children = SDK.getORGAPI().getSubDepartments(x.getValue()).stream().filter(d -> !d.isClosed()).collect(Collectors.toList());
                    x.setChildren(children.stream().map(c -> new DepartmentDropDown(c.getName(), c.getId())).collect(Collectors.toList()));
                    if (!x.getChildren().isEmpty()) {
                        for (DepartmentDropDown child : x.getChildren()) {
                            if (containUser) {
                                child.setUserDropDowns(
                                        SDK.getORGAPI().getAllUsersByDepartment(child.getValue()).stream().filter(u -> !u.isClosed())
                                                .map(user -> new UserDropDown(user.getUniqueId(), user.getUID(), user.getUserName(), user.getUserNo(), user.getMobile()))
                                                .collect(Collectors.toList()));
                            }
                            child.setChildren(queryChildDepartment(child.getValue(), containUser));
                        }
                    }
                }
            });
        }
        return results;
    }

    /**
     * 查询所有人员
     */
    public List<UserDropDown> queryAllUsers(UserContext userContext) {
        List<UserDropDown> userList = new ArrayList<>();
        List<DepartmentModel> departments = SDK.getORGAPI().getDepartmentsByCompanyId(1, userContext.getCompanyModel().getId()).stream()
                .filter(x -> !x.isClosed()).collect(Collectors.toList());
        List<String> results = departments.stream().map(DepartmentModel::getId).collect(Collectors.toList());
        results.forEach(model -> {
            List<UserDropDown> userDropDowns = SDK.getORGAPI().getAllUsersByDepartment(model).stream().filter(u -> !u.isClosed())
                    .map(user -> new UserDropDown(user.getUniqueId(), user.getUID(), user.getUserName(), user.getUserNo(), user.getMobile()))
                    .collect(Collectors.toList());
            userList.addAll(userDropDowns);
        });
        return userList;
    }

//    SELECT ID,APPLYNO, APPLYUSER,APPLYTIME, DEPARTURELOCATION, DESTINATION, INTERNALPASSENGER, PASSENGERINFORMATION, RIDETYPE,LICENSEPLATENUMBER, USEVEHICLETYPE,
//    DEPARTURETIME, RETURNTIME, MILLAGE, VEHICLESOURCE FROM (
//            SELECT D.ID, A.APPLYNO, A.APPLYUSER, A.APPLYTIME, A.DEPARTURELOCATION, A.DESTINATION, A.INTERNALPASSENGER, A.PASSENGERINFORMATION,
//(CASE A.RIDETYPE WHEN 0 THEN '送到即可' WHEN 1 THEN '全程保障' ELSE '无' END) AS RIDETYPE,
//    D.LICENSEPLATENUMBER,
//            (CASE D.USEVEHICLETYPE WHEN 0 THEN '公司车辆' WHEN 1 THEN '网约车' ELSE '无' END) AS USEVEHICLETYPE,
//    D.DEPARTURETIME, D.RETURNTIME, D.MILLAGE,
//            (CASE V.VEHICLESOURCE WHEN 0 THEN '自有车辆' WHEN 1 THEN '外部租赁' ELSE '无' END) AS VEHICLESOURCE
//    FROM BO_EU_VEHICLEAPPLICATION AS A
//    LEFT JOIN BO_EU_VM_VEHICLEDISPATCH AS D ON A.ID = D.APPLICATION
//    LEFT JOIN BO_EU_VEHICLE AS V ON V.ID = D.VEHICLE AND D.USEVEHICLETYPE = 0
//    WHERE A.APPROVALSTATUS = 3 AND A.DISPATCHSTATUS = 1 AND A.ISCOMPLETE = 1) AS RESULT
}
