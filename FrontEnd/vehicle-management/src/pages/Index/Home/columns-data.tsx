import { useMount } from 'ahooks';
import { globalFunctions } from '@/common/api/auth.ts';
import { useState } from 'react';

export type TabItemProps = {
  key: string;
  title: string;
};

export const hasPermission = (key: string) => {
  const functions = globalFunctions();
  const index = functions.findIndex((fn) => fn.key === key);
  return index > -1;
};

export const UseSubTabItems = (cb?: (data: TabItemProps[]) => void) => {
  const [items, setItems] = useState<Array<TabItemProps>>([]);
  useMount(() => {
    const data: TabItemProps[] = [
      { key: 'VehicleOut', title: '出车记录' },
      { key: 'VehicleService', title: '车务信息' }
    ];
    const functions = globalFunctions();
    const res: TabItemProps[] = [];
    for (const item of data) {
      const { key } = item;
      const index = functions.findIndex((fn) => fn.key === key);
      if (index > -1) {
        res.push(item);
      }
    }
    setItems(res);
    cb && cb(res);
  });
  return items;
};
export const UseTabItems = (cb?: (data: TabItemProps[]) => {}) => {
  const [items, setItems] = useState<Array<TabItemProps>>([]);
  useMount(() => {
    const data: TabItemProps[] = [
      { key: 'VehicleApplication', title: '申请' },
      { key: 'VehicleApproval', title: '审批' },
      { key: 'VehicleDispatch', title: '调度' },
      { key: 'VehicleOut', title: '出车' }
    ];
    const functions = globalFunctions();
    const res: TabItemProps[] = [];
    for (const item of data) {
      const { key } = item;
      const index = functions.findIndex((fn) => fn.key === key);
      if (index > -1) {
        res.push(item);
      }
    }
    setItems(res);
    cb && cb(res);
  });
  return items;
};
