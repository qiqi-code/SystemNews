import { http } from '../api';
import { basicAuthInfo, globalSessionId } from '../auth';
import url from '../url';

export interface ApprovalItem {
  id: string;
  title: string;
  content: string;
  publisher: string;
  publishTime: string;
  image?: string;
  pageViews: number;
  publisherName: string;
  publishDepName: string;
  createDate?: string;
  images?: any;
  files?: any;
  introduction?: string;
  fileName?: string;
  status?: number;
}

export interface ApprovalListParams {
  currentPage: number;
  pageSize: number;
  search?: string;
  status?: number;
  isSend?: boolean;
}
export interface ApprovalAccount {
  id: string;
  accountName: string;
  userName: string;
}
export interface ApprovalListResponse {
  list: ApprovalAccount[];
  total: number;
  hasMore: boolean;
}

export interface SubscriptionAccount {
  id: string;
}
export const approvalApi = {
  // 获取审批列表
  getApprovalList: (params: ApprovalListParams) =>
    http.get<ApprovalListResponse>(
      url.approval.getApprovalList(globalSessionId),
      params,
      basicAuthInfo
    ),
  // 审批
  doSubscriptionConfirm: (params: any) =>
    http.post(url.approval.doSubscriptionConfirm(globalSessionId), params, basicAuthInfo)
};
