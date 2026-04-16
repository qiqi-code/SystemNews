import { useState } from 'react';
import { NavBar, Button, Dialog } from 'antd-mobile';
import { useNavigate, useLocation } from 'react-router-dom';
import styles from './Index.module.scss';
import EditSubscriptionPopup from './components/EditSubscriptionPopup/index';
import { subscriptionApi } from '@/common/api/request/subscription';
import { getViewUrl } from '@/common/api/request/file.ts';

interface File {
  fileName: string;
}

interface LocationState {
  id: string;
  name: string;
  detail: string;
  icon?: string;
  files?: File[];
  creater: string;
  createDatetime: string;
  groupList?: { id: string; name: string }[];
}

function SubscriptionDetail() {
  const navigate = useNavigate();
  const location = useLocation();
  const state = location.state as LocationState;
  const [showEditPopup, setShowEditPopup] = useState(false);

  // 处理删除
  const handleDelete = async () => {
    const result = await Dialog.confirm({
      content: '确定要删除该订阅号吗？'
    });

    if (result) {
      try {
        await subscriptionApi.deleteSubscriptionAccount(state.id);
        navigate(-1);
      } catch {
        // 错误处理已经在 http 拦截器中完成
      }
    }
  };

  return (
    <div className={styles.container}>
      <NavBar onBack={() => navigate(-1)}>订阅号详情</NavBar>

      <div className={styles.content}>
        <div className={styles.info}>
          <div className={styles.header}>
            {state.files?.length && state.files[0] && (
              <img
                src={getViewUrl(state.id || '', state.files[0].fileName || '', 'FILES')}
                alt={''}
              />
            )}
            <div className={styles.name}>{state.name}</div>
          </div>
          <div className={styles.detail}>{state.detail}</div>
          <div className={styles.meta}>
            <span>创建人：{state.creater}</span>
            <span>创建时间：{state.createDatetime}</span>
          </div>
        </div>
      </div>

      <div className={styles.footer}>
        <div className={styles.actions}>
          <Button
            className={styles.deleteBtn}
            onClick={handleDelete}
          >
            删除
          </Button>
          <Button
            color='primary'
            className={styles.editBtn}
            onClick={() => setShowEditPopup(true)}
          >
            编辑
          </Button>
        </div>
      </div>

      <EditSubscriptionPopup
        visible={showEditPopup}
        onClose={() => setShowEditPopup(false)}
        onSuccess={() => {
          setShowEditPopup(false);
          navigate(-1);
        }}
        detail={{
          id: state.id,
          name: state.name,
          content: state.detail,
          files: state.files,
          icon: state.icon,
          groupList: state.groupList
        }}
      />
    </div>
  );
}

export default SubscriptionDetail;
