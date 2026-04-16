import { http } from '../api';
import { basicAuthInfo, globalSessionId } from '../auth';
import url from '../url';

export interface SubscriptionAccount {
  id: string;
  name: string;
  detail: string;
  icon?: string;
  files?: [];
  createDatetime: string;
  creater: string;
  groupNames?: string;
  groupList?: { id: string; name: string }[];
}
export interface SubscriptionAccountList {
  list: SubscriptionAccount[];
  total: number;
}
export interface QueryStatByPageParams {
  search?: string;
  statDate?: string;
  id?: string;
  name?: string;
  subscribeCount?: number;
  cancelSubscribeCount?: number;
}
export interface SubscriptionListParams {
  currentPage: number;
  pageSize: number;
  search?: string;
}

// 统一的 GroupItem 类型定义
interface GroupItem {
  id: string;
  groupName: string;
  subscribers: string;
  subscriptionAccounts: string;
  subscriberNames: { name: string }[];
  createDatetime: string;
  creater: string;
}

interface SubscriptionListResponse extends Array<GroupItem> {
  list: GroupItem[];
  total: number;
}

export interface CreateSubscriptionAccountParams {
  id?: string;
  name: string;
  detail: string;
  icon?: string;
  groupIds?: string[];
}

interface CreateSubscriptionGroupParams {
  groupName: string;
  subscribers: string;
  subscriptionAccounts: string;
}
interface SubscribedParams {
  search: string;
  subscriptionStatus: number;
}
const subscriptionApi = {
  // 创建订阅号
  createSubscriptionAccount: (params: CreateSubscriptionAccountParams) =>
    http.post<void>(
      url.subscription.createSubscriptionAccount(globalSessionId),
      params,
      basicAuthInfo
    ),

  // 获取订阅号列表
  getSubscriptionList: (params: SubscriptionListParams) =>
    http.get<SubscriptionListResponse>(
      url.subscription.getSubscriptionList(globalSessionId),
      params,
      basicAuthInfo
    ),

  // 删除订阅号
  deleteSubscriptionAccount: (id: string) =>
    http.post<void>(
      url.subscription.deleteSubscriptionAccount(globalSessionId, id),
      {},
      basicAuthInfo
    ),

  // 获取订阅号详情
  getSubscriptionDetail: (id: string) =>
    http.get<SubscriptionAccount>(
      url.subscription.getSubscriptionDetail(globalSessionId, id),
      {},
      basicAuthInfo
    ),

  // 更新订阅号
  updateSubscriptionAccount: (params: { id: string } & Partial<CreateSubscriptionAccountParams>) =>
    http.post<void>(
      url.subscription.updateSubscriptionAccount(globalSessionId),
      params,
      basicAuthInfo
    ),

  // 新建订阅分组
  createSubscriptionGroup: (params: CreateSubscriptionGroupParams) =>
    http.post<void>(
      url.subscription.createSubscriptionGroup(globalSessionId),
      params,
      basicAuthInfo
    ),

  // 获取分组列表
  querySubscriptionGroupByPage: async (params: {
    // currentPage: number;
    // pageSize: number;
    search?: string;
  }): Promise<SubscriptionListResponse> => {
    const response = await http.get<SubscriptionListResponse>(
      url.subscription.querySubscriptionGroupByPage(globalSessionId),
      params,
      basicAuthInfo
    );
    return response;
  },

  updateSubscriptionGroup: (params: { id: string } & Partial<CreateSubscriptionGroupParams>) =>
    http.post<void>(
      url.subscription.updateSubscriptionGroup(globalSessionId),
      params,
      basicAuthInfo
    ),
  // 删除分组
  deleteSubscriptionGroup: (id: string) =>
    http.post<void>(
      url.subscription.deleteSubscriptionGroup(globalSessionId, id),
      {},
      basicAuthInfo
    ),
  // 获取已订阅列表
  subscribed: (params: SubscribedParams) =>
    http.post<SubscriptionListResponse>(
      url.subscription.subscribed(globalSessionId),
      params,
      basicAuthInfo
    ),
  // 获取统计数据
  queryStatByPage: (params: any) =>
    http.get<SubscriptionListResponse>(
      url.subscription.queryStatByPage(globalSessionId),
      params,
      basicAuthInfo
    )
};

// 导出便捷方法
export const createSubscriptionAccount = async (params: CreateSubscriptionAccountParams) => {
  return await subscriptionApi.createSubscriptionAccount(params);
};

export const getSubscriptionList = async (params: SubscriptionListParams) => {
  return await subscriptionApi.getSubscriptionList(params);
};

export const deleteSubscriptionAccount = async (id: string) => {
  return await subscriptionApi.deleteSubscriptionAccount(id);
};

export const getSubscriptionDetail = async (id: string) => {
  return await subscriptionApi.getSubscriptionDetail(id);
};

export const updateSubscriptionAccount = async (
  id: string,
  params: Partial<CreateSubscriptionAccountParams>
) => {
  return await subscriptionApi.updateSubscriptionAccount({ id, ...params });
};

export type { GroupItem, SubscriptionListResponse, CreateSubscriptionGroupParams };
export { subscriptionApi };
