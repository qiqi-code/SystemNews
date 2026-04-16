import { uuid } from '@/common/api/request/uuid';

export default {
  Home: () => {
    document.title = '首页';
    return null;
  },
  Workbench: () => {
    document.title = '工作台';
    return null;
  },
  NewsDetail: () => {
    document.title = '快讯详情';
    return null;
  },
  SubscriptionGrouping: () => {
    document.title = '订阅分组';
    return null;
  },
  SubscriptionApproval: () => {
    document.title = '订阅审批';
    return null;
  },
  AddSubscription: async () => {
    document.title = '新增订阅号';
    const id = await uuid();
    return id || '';
  },
  NewsList: () => {
    document.title = '快讯列表';
    return null;
  },
  AddNews: async () => {
    document.title = '新建快讯';
    const id = await uuid();
    return id || '';
  },
  Statistics: () => {
    document.title = '个人中心';
    return null;
  },
  SentNewsPage: () => {
    document.title = '已发快讯';
    return null;
  },
  SubscriptionDetail: () => {
    document.title = '订阅号详情';
    return null;
  },
  Unsubscribe: () => {
    document.title = '取消订阅';
    return null;
  },
  SubscriptionApplication: () => {
    document.title = '订阅申请';
    return null;
  },
  SentNewsDetail: () => {
    document.title = '快讯详情';
    return null;
  },
  SubscriptionManagement: () => {
    document.title = '订阅号管理';
    return null;
  }
};
