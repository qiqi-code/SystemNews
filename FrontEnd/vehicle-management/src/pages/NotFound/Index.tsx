import { useNavigate } from 'react-router';
import { useCallback } from 'react';
import { Button, ErrorBlock } from 'antd-mobile';
import styles from './Index.module.scss';

function NotFound() {
  const navigate = useNavigate();
  const backHome = useCallback(() => {
    navigate('/');
  }, [navigate]);
  return (
    <div className={styles.page}>
      <ErrorBlock status='empty' />
      <Button onClick={backHome} className={styles.btn}>
        返回首页
      </Button>
    </div>
  );
}

export default NotFound;
