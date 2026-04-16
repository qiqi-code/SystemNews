import styles from './Index.module.scss';
import { baseURL, version } from '@/common/api/base.ts';
// import { hasPermission } from '@/pages/Index/Home/columns-data.tsx';
// import { useNavigate } from 'react-router-dom'
import { useMount, useRequest } from 'ahooks';
import { userInfo } from '@/common/api/request/userInfo.ts';
import { useState } from 'react';
import { UserInfoResponse } from '@/common/api/types/userInfo.ts';
import CanPreviewImage from '@/components/CanPreviewImage/Index.tsx';
import { useNavigate } from 'react-router-dom';
import subscription from '@/assets/img/subscription.png';
import unsubscribe from '@/assets/img/unsubscribe.png';
function Statistics() {
  const navigate = useNavigate();
  const [userInfoData, setUserInfoData] = useState<UserInfoResponse>({
    userName: '',
    orgName: '',
    userNo: '',
    departments: [],
    mobile: '',
    userInfo: '',
    userPhoto: ''
  });
  const { run, loading } = useRequest(userInfo, {
    manual: true,
    onSuccess: (res) => {
      if (!res) return;
      setUserInfoData(res);
    }
  });
  useMount(() => {
    run();
  });
  return (
    <div className={styles.content}>
      <div className={styles.top}>
        <div className={styles.img}>
          <CanPreviewImage src={baseURL + userInfoData.userPhoto.replace('./df', 'portal/r/df')} />
        </div>
        <div className={styles.infoWrapper}>
          <div className={styles.name}>{loading ? '加载中' : userInfoData.userName}</div>
          <div className={styles.info}>{loading ? '加载中' : userInfoData.orgName}</div>
          <div className={styles.info}>
            {loading ? '加载中' : userInfoData.departments.map((item) => item).join('>')}
          </div>
        </div>
      </div>

      <div className={styles.actions}>
        <div className={styles.actionRow}>
          <div
            className={styles.actionItem}
            onClick={() => navigate('/subscription-application')}
          >
            <div className={styles.actionInfo}>
              <div className={styles.title}>订阅申请</div>
              <div className={styles.desc}>申请订阅快讯</div>
            </div>
            <img
              src={subscription}
              alt='订阅'
              className={styles.actionIcon}
            />
          </div>

          <div
            className={styles.actionItem}
            onClick={() => navigate('/unsubscribe')}
          >
            <div className={styles.actionInfo}>
              <div className={styles.title}>取消订阅</div>
              <div className={styles.desc}>退订快讯信息</div>
            </div>
            <img
              src={unsubscribe}
              alt='退订'
              className={styles.actionIcon}
            />
          </div>
        </div>
      </div>

      <div className={styles.version}>
        <div className={styles.name}>当前版本</div>
        <label className={styles.suffix}>{version}</label>
      </div>
    </div>
  );
}

export default Statistics;
