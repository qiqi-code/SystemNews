import styles from './Index.module.scss';
import { Outlet, useNavigate } from 'react-router-dom';
import { Suspense, useEffect, useState } from 'react';
import Loading from '@/components/Loading/Index';
import { NavBar, TabBar } from 'antd-mobile';
import localForage from 'localforage';
import { useMount, useRequest } from 'ahooks';
import tabs, { HomeTabProps } from '@/pages/Index/columns-data.tsx';
import { isDev } from '@/common/api/base.ts';
import { UserInfoResponse } from '@/common/api/types/userInfo.ts';
import { userInfo } from '@/common/api/request/userInfo.ts';

function Index() {
  const navigate = useNavigate();
  const storageKey = 'currentTab';
  const [currentTab, setCurrentTab] = useState<HomeTabProps>(tabs[0]);
  const [userInfoData, setUserInfoData] = useState<UserInfoResponse>({
    userName: '',
    orgName: '',
    userNo: '',
    departments: [],
    mobile: '',
    userInfo: '',
    userPhoto: '',
    isManager: false
  });
  useMount(() => {
    localForage.getItem<HomeTabProps>(storageKey).then((value) => {
      run();
      setCurrentTab(value || tabs[0]);
    });
  });
  const { run } = useRequest(userInfo, {
    manual: true,
    onSuccess: (res) => {
      if (!res) return;
      setUserInfoData(res);
    }
  });

  useEffect(() => {
    localForage.setItem<HomeTabProps>(storageKey, currentTab);
    navigate(currentTab.path);
  }, [currentTab, navigate]);

  const setActiveKey = (key: string) => {
    setCurrentTab(tabs.find((item) => item.key === key) || tabs[0]);
  };
  const filteredTabs = userInfoData.isManager ? tabs : tabs.filter((v) => v.key !== 'workbench');
  return (
    <div className='page'>
      {isDev && (
        <NavBar
          back={currentTab.title}
          backArrow={true}
          className={styles.navBar}
        ></NavBar>
      )}
      <Suspense fallback={<Loading />}>
        <main className={styles.main}>
          <Outlet />
        </main>
      </Suspense>
      <TabBar
        activeKey={currentTab.key}
        onChange={setActiveKey}
        className={styles.tabBar}
      >
        {filteredTabs.map((item) => (
          <TabBar.Item
            key={item.key}
            icon={(active: boolean) => {
              return (
                <img
                  src={active ? item.selectedIcon : item.icon}
                  alt={item.title}
                />
              );
            }}
            title={(active: boolean) => {
              return (
                <span style={{ color: active ? '#165eff' : '#cccccc', fontSize: '12px' }}>
                  {item.title}
                </span>
              );
            }}
          />
        ))}
      </TabBar>
    </div>
  );
}

export default Index;
