import { baseURL } from '@/common/api/base.ts';
import { isUndefinedOrNull } from '@/common/utils/rule.ts';

const buildQueryString = (params: Record<string, any>): string => {
  const queryString = Object.entries(params)
    .filter(([key, value]) => {
      if (key.startsWith('_')) {
        return false;
      }
      if (isUndefinedOrNull(value)) {
        return false;
      }
      return !(typeof value === 'string' && value.trim().length === 0);
    })
    .map(([key, value]) => `${key}=${value}`)
    .join('&');
  return queryString.length > 0 ? `?${queryString}` : '';
};

export default {
  userInfo: {
    userInfo: (sessionId: string) => `portal/api/snapp/userInfo/${sessionId}`
  },
  uuid: {
    uuid: (sessionId: string) => `portal/api/snapp/queryUuid/${sessionId}`
  },
  file: {
    upload: (
      sessionId: string,
      extParam: {
        fileId: string;
        boId: string;
        boName: string;
        fileName: string;
        orderIndex: string;
      },
      boItemName: string
    ) => {
      // 对象转为json字符串并通过urlendcode编码
      console.log(extParam, boItemName);
      const param = encodeURIComponent(
        JSON.stringify({
          ...extParam,
          boItemName: boItemName
        })
      );
      return `portal/r/uf${buildQueryString({
        sid: sessionId,
        appId: 'com.awspaas.user.apps.systemnews',
        repositoryName: 'snapp',
        groupValue: extParam.boId,
        fileValue: boItemName,
        extParam: param
      })}`;
    },
    viewUrl: (sessionId: string, boId: string, fileName: string, boItemName: string) =>
      `${baseURL}portal/r/df${buildQueryString({
        groupValue: boId,
        fileValue: boItemName,
        sid: sessionId,
        repositoryName: 'snapp',
        appId: 'com.awspaas.user.apps.systemnews',
        attachment: false,
        fileName: fileName
      })}`,
    downloadUrl: (sessionId: string, boId: string, fileName: string, boItemName: string) =>
      `${baseURL}portal/r/df${buildQueryString({
        groupValue: boId,
        fileValue: boItemName,
        sid: sessionId,
        repositoryName: 'snapp',
        appId: 'com.awspaas.user.apps.systemnews',
        attachment: true,
        fileName: fileName
      })}`,
    delete: (sessionId: string, fileId: string) =>
      `portal/api/snapp/deleteFile/${sessionId}${buildQueryString({
        fileId: fileId
      })}`,

    downloadExcelUrl: (path: string) => `${baseURL}portal/r${path}`
  },
  statistics: {
    statisticsByPage: (
      sessionId: string,
      currentPage: number,
      pageSize?: number,
      vehicleSource?: number,
      startTime?: string,
      endTime?: string
    ) =>
      `portal/api/snapp/queryVehicleOutStatisticsByPage/${sessionId}${buildQueryString({
        currentPage: currentPage,
        pageSize: pageSize || 10,
        vehicleSource: vehicleSource,
        startTime: startTime,
        endTime: endTime
      })}`,
    downloadExcelUrl: (
      sessionId: string,
      vehicleSource?: number,
      startTime?: string,
      endTime?: string
    ) =>
      `portal/api/snapp/downloadExcelUrl/${sessionId}${buildQueryString({
        vehicleSource: vehicleSource,
        startTime: startTime,
        endTime: endTime
      })}`,
    vehicleOutStatisticsCount: (sessionId: string, startTime?: string, endTime?: string) =>
      `portal/api/snapp/vehicleOutStatisticsCount/${sessionId}${buildQueryString({
        startTime: startTime,
        endTime: endTime
      })}`
  },
  news: {
    // 获取新闻列表
    getNewsList: (sessionId: string) => `portal/api/snapp/queryNewsByPage/${sessionId}`,
    // 新增新闻
    addNews: (sessionId: string) => `portal/api/snapp/createNews/${sessionId}`,
    // 删除新闻
    deleteNews: (sessionId: string, id: string) => `portal/api/snapp/deleteNews/${sessionId}/${id}`,
    // 新闻详情
    newsDetail: (sessionId: string, id: string) =>
      `portal/api/snapp/news/detail/${sessionId}/${id}`,
    // 更新新闻
    updateNews: (sessionId: string) => `portal/api/snapp/updateNews/${sessionId}`,
    // 首页新闻列表
    queryNewsByHomePage: (sessionId: string) =>
      `/portal/api/snapp/v1/queryNewsByHomePage/${sessionId}`,

    // 获取订阅号下拉列表
    querySubscriptionAccountDropdown: (sessionId: string) =>
      `portal/api/snapp/v1/querySubscriptionAccountDropdown/${sessionId}`,
    querySubscriptionGroupDropdown: (sessionId: string) =>
      `portal/api/snapp/v1/querySubscriptionGroupDropdown/${sessionId}`,
    // 订阅新闻
    doSubscriptionApply: (sessionId: string) =>
      `portal/api/snapp/v1/doSubscriptionApply/${sessionId}`,
    queryNewsView: (sessionId: string, id: string) =>
      `portal/api/snapp/v1/queryNewsView/${sessionId}/${id}`
  },
  admin: {
    // 查询管理员列表
    queryManager: (sessionId: string) => `portal/api/snapp/v1/queryManager/${sessionId}`,
    // 获取所有用户
    userAll: (sessionId: string) => `portal/api/snapp/v1/userAll/${sessionId}`,
    // 添加管理员
    addManager: (sessionId: string) => `portal/api/snapp/v1/createManager/${sessionId}`,
    // 移除管理员
    removeManager: (sessionId: string, id: string) =>
      `portal/api/snapp/v1/deleteManager/${sessionId}/${id}`
  },
  subscription: {
    // 创建订阅号
    createSubscriptionAccount: (sessionId: string) =>
      `portal/api/snapp/v1/createSubscriptionAccount/${sessionId}`,

    // 获取订阅号列表
    getSubscriptionList: (sessionId: string) =>
      `portal/api/snapp/v1/querySubscriptionAccountByPage/${sessionId}`,

    // 删除订阅号
    deleteSubscriptionAccount: (sessionId: string, id: string) =>
      `portal/api/snapp/v1/deleteSubscriptionAccount/${sessionId}/${id}`,

    // 获取订阅号详情
    getSubscriptionDetail: (sessionId: string, id: string) =>
      `portal/api/snapp/v1/getSubscriptionAccountDetail/${sessionId}/${id}`,

    // 更新订阅号
    updateSubscriptionAccount: (sessionId: string) =>
      `portal/api/snapp/v1/updateSubscriptionAccount/${sessionId}`,
    //新建分组
    createSubscriptionGroup: (sessionId: string) =>
      `portal/api/snapp/v1/createSubscriptionGroup/${sessionId}`,
    // 获取分组列表
    querySubscriptionGroupByPage: (sessionId: string) =>
      `portal/api/snapp/v1/querySubscriptionGroupByPage/${sessionId}`,
    // 更新分组
    updateSubscriptionGroup: (sessionId: string) =>
      `portal/api/snapp/v1/updateSubscriptionGroup/${sessionId}`,
    // 删除分组
    deleteSubscriptionGroup: (sessionId: string, id: string) =>
      `portal/api/snapp/v1/deleteSubscriptionGroup/${sessionId}/${id}`,
    subscribed: (sessionId: string) => `portal/api/snapp/v1/subscribed/${sessionId}`,
    // 获取统计数据
    queryStatByPage: (sessionId: string) => `portal/api/snapp/v1/queryStat/${sessionId}`
  },
  ranking: {
    // 获取排名数据
    getRankingData: (sessionId: string) => `portal/api/snapp/v1/ranking/${sessionId}`
  },

  approval: {
    // 获取审批列表
    getApprovalList: (sessionId: string) =>
      `portal/api/snapp/v1/querySubscriptionByPage/${sessionId}`,
    // 审批
    doSubscriptionConfirm: (sessionId: string) =>
      `portal/api/snapp/v1/doSubscriptionConfirm/${sessionId}`
  }
};