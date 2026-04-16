import { http } from '../api';
import { basicAuthInfo, globalSessionId } from '../auth';
import url from '../url';

export interface AdminItem {
  id: string;
  managerName: string;
  department?: string;
  createTime?: string;
  manager: string;
}

export interface AdminListResponse {
  list: AdminItem[];
  total: number;
}
interface UserDropDown {
  code: string;
  id: string;
  mobile: string;
  name: string;
  no: string;
}
interface DepartmentItem {
  children: DepartmentItem[];
  department: boolean;
  label: string;
  userDropDowns: UserDropDown[];
  value: string;
}

export interface AddManagerParams {
  userIds: string[];
}

export const adminApi = {
  // 获取管理员列表
  queryManager: () =>
    http.post<AdminItem[]>(url.admin.queryManager(globalSessionId), {}, basicAuthInfo),

  // 添加管理员
  addManager: (params: AddManagerParams) =>
    http.post<void>(
      url.admin.addManager(globalSessionId),
      { managerIds: params.userIds },
      basicAuthInfo
    ),

  // 移除管理员
  removeManager: (id: string) =>
    http.post<void>(url.admin.removeManager(globalSessionId, id), {}, basicAuthInfo),

  // 获取人员列表
  userAll: (params?: { keyword?: string }) =>
    http.get<DepartmentItem[]>(url.admin.userAll(globalSessionId), params, basicAuthInfo)
};
