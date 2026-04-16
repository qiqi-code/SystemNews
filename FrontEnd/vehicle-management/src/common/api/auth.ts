import { basicAuthPassword, basicAuthUsername } from './base';
export type FunctionItem = {
  key: string;
  // 其他属性可以根据实际需求添加
};
export const basicAuthInfo = {
  auth: {
    username: basicAuthUsername,
    password: basicAuthPassword
  }
};
export const basicFileAuthInfo = {
  auth: {
    username: basicAuthUsername,
    password: basicAuthPassword
  }
};

export const globalBOName = {
  vehicle: 'BO_EU_SYSSUBSCRIPTIONACCOUNT',
  news: 'BO_EU_SYSNEW',
  apply: 'BO_EU_AdminSettings',
  service: 'BO_EU_VM_VEHICLESERVICE',
  out: 'BO_EU_VM_VEHICLEDISPATCH'
};
export const globalSessionId = sessionStorage.getItem('sessionId') || '';
export const globalUserId = sessionStorage.getItem('userId') || '';
export const globalUserCode = sessionStorage.getItem('userCode') || '';
export const globalUserName = sessionStorage.getItem('userName') || '';
export const globalRoleId = sessionStorage.getItem('roleId') || '';
export const globalDeptName = sessionStorage.getItem('deptName') || '';
export const globalDeptId = sessionStorage.getItem('deptId') || '';
export const globalOrgId = sessionStorage.getItem('orgId') || '';

export type Functions = {
  key: string | undefined;
  name: string | undefined;
  order: number | undefined;
};
export const globalFunctions = () => {
  return [{ "key": "AdminSettings", "name": "管理员设置", "order": 1 }, { "key": "SubscriptionGrouping", "name": "订阅分组", "order": 1 }, { "key": "SubscriptionApproval", "name": "订阅审批", "order": 1 }, { "key": "AddSubscription", "name": "新增订阅号", "order": 1 }, { "key": "NewsList", "name": "新增快讯", "order": 1 }, { "key": "SentNewsPage", "name": "已发快讯", "order": 1 }]

  // const functions = sessionStorage.getItem('functions');
  // if (functions) {
  //   return JSON.parse(functions);
  // }
  // return [];
};
// export const globalFunctions = (): Functions[] => {
//   try {
//     return JSON.parse(
//       sessionStorage.getItem('functions') ||
//       '[{"key":"AdminSettings","name":"管理员设置","order":1}]'
//     );
//   } catch (e) {
//     return [
//       {
//         key: 'AdminSettings',
//         name: '管理员设置',
//         order: 1
//       }
//     ];
//   }
// }
