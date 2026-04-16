import { useMount } from 'ahooks';
import { ReactNode, useState } from 'react';
import { useNavigate } from 'react-router';
import { GrUserManager } from 'react-icons/gr';
import { MdApproval } from 'react-icons/md';
import { SiGooglemessages } from 'react-icons/si';
import { AiFillProfile } from "react-icons/ai";

import { TbMessageChatbot } from 'react-icons/tb';
import { BiSolidMessageAltCheck } from 'react-icons/bi';
import { MdAddBox } from 'react-icons/md';
import { globalFunctions, FunctionItem } from '@/common/api/auth.ts';

export type WorkbenchItemProps = {
  title: string;
  show: boolean;
  data: Array<WorkbenchItemNavProps>;
};

export type WorkbenchItemNavProps = {
  icon: ReactNode;
  bgColor: string;
  text: string;
  onClick?: () => void;
  show: boolean;
  key: string;
};

export const UseColumnsData = () => {
  const navigator = useNavigate();
  const [items, setItems] = useState<Array<WorkbenchItemProps>>([]);

  useMount(() => {
    const data = [
      {
        title: '订阅管理',
        show: false,
        data: [
          {
            key: 'AdminSettings',
            icon: <GrUserManager />,
            text: '管理员设置',
            bgColor: '#3643f5',
            onClick: () => {
              navigator('/admin-settings');
            },
            show: false
          },
          {
            key: 'SubscriptionGrouping',
            icon: <MdAddBox />,
            text: '订阅分组',
            onClick: () => {
              navigator('/subscription-grouping');
            },
            bgColor: '#ff9903',
            show: true
          },
          {
            key: 'SubscriptionApproval',
            icon: <MdApproval />,
            text: '订阅审批',
            bgColor: '#3643f5',
            onClick: () => {
              navigator('/subscription-approval');
            },
            show: true
          }
        ]
      },
      {
        title: '快讯管理',
        show: false,
        data: [
          {
            key: 'AddSubscription',
            icon: <SiGooglemessages />,
            text: '新增订阅号',
            bgColor: '#ff9903',
            onClick: () => {
              navigator('/add-subscription');
            },
            show: false
          },
          {
            key: 'NewsList',
            icon: <TbMessageChatbot />,
            text: '新增快讯',
            bgColor: '#3643f5',
            onClick: () => {
              navigator('/news-list');
            },
            show: false
          },
          {
            key: 'SentNewsPage',
            icon: <BiSolidMessageAltCheck />,
            text: '已发快讯',
            bgColor: '#0bbb95',
            onClick: () => {
              navigator('/sent-news-page');
            },
            show: false
          }
        ]
      },
      {
        title: '信息管理',
        show: true,
        data: [
          {
            key: 'SubscriptionManagement',
            icon: <AiFillProfile />,
            text: '订阅号管理',
            bgColor: '#ff9903',
            onClick: () => {
              navigator('/subscription-management');
            },
            show: true
          }
          // {
          //   key: 'NewsList',
          //   icon: <TbMessageChatbot />,
          //   text: '新增快讯',
          //   bgColor: '#3643f5',
          //   onClick: () => {
          //     navigator('/news-list');
          //   },
          //   show: false
          // },
          // {
          //   key: 'SentNewsPage',
          //   icon: <BiSolidMessageAltCheck />,
          //   text: '已发快讯',
          //   bgColor: '#0bbb95',
          //   onClick: () => {
          //     navigator('/sent-news-page');
          //   },
          //   show: false
          // }
        ]
      }
    ];

    const functions = globalFunctions();
    // console.log(functions);
    for (const item of data) {
      const { data: navItems } = item;
      for (const nav of navItems) {
        const { key } = nav;
        const index = functions.findIndex((fn: FunctionItem) => fn.key === key);
        if (index > -1) {
          nav.show = true;
        }
      }
      item.show = navItems.some((nav) => nav.show);
    }
    setItems(data);
  });

  return items;
};
