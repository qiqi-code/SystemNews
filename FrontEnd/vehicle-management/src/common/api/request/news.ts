import { http } from '../api';
import { basicAuthInfo, globalSessionId } from '../auth';
import url from '../url';

export interface NewsItem {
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
  accountId: string;
  subscription: {
    id: string;
    name: string;
  };
  status: number;
  applyId?: string;
}

export interface NewsListParams {
  currentPage: number;
  pageSize: number;
  search?: string;
  status?: number;
  isSend?: boolean;
}

export interface NewsListResponse {
  list: NewsItem[];
  total: number;
  hasMore: boolean;
}

export interface SubscriptionAccount {
  id: string;
  name: string;
  groupNames?: string;
}

export interface NewsType {
  id: string;
  name: string;
}

export interface QueryNewsParams {
  currentPage: number;
  pageSize: number;
  search: string;
  subscriptionIds: string[];
  publishTime: string;
  publisher: string[];
}

interface QueryNewsResponse {
  list: NewsItem[];
  total: number;
}

export const newsApi = {
  // 获取新闻列表
  getNewsList: (params: NewsListParams) =>
    http.get<NewsListResponse>(url.news.getNewsList(globalSessionId), params, basicAuthInfo),

  // 新增新闻
  addNews: (data: any) => http.post(url.news.addNews(globalSessionId), data, basicAuthInfo),

  // 删除新闻
  deleteNews: (id: string) =>
    http.post<void>(url.news.deleteNews(globalSessionId, id), {}, basicAuthInfo),

  // 首页新闻列表查询
  queryNewsByHomePage: (params: QueryNewsParams) => {
    return http.post<QueryNewsResponse>(
      url.news.queryNewsByHomePage(globalSessionId),
      params,
      basicAuthInfo
    );
  },

  // 获取订阅号下拉列表
  querySubscriptionAccountDropdown: () =>
    http.get<SubscriptionAccount[]>(
      url.news.querySubscriptionAccountDropdown(globalSessionId),
      {},
      basicAuthInfo
    ),
  querySubscriptionGroupDropdown: () =>
    http.get<SubscriptionAccount[]>(
      url.news.querySubscriptionGroupDropdown(globalSessionId),
      {},
      basicAuthInfo
    ),
  // 更新新闻
  updateNews: (data: any) => http.post(url.news.updateNews(globalSessionId), data, basicAuthInfo),
  // 订阅新闻
  doSubscriptionApply: (data: any) =>
    http.post(url.news.doSubscriptionApply(globalSessionId), data, basicAuthInfo),
  queryNewsView: (id: string) =>
    http.get(url.news.queryNewsView(globalSessionId, id), {}, basicAuthInfo),
  // queryNewsTypes: () => http.get<NewsType[]>(url.news.queryNewsTypes(globalSessionId), basicAuthInfo),
};

// export type {
//   QueryNewsParams,
//   QueryNewsResponse,
//   NewsListResponse,
//   SubscriptionAccount,
//   NewsType
// };
