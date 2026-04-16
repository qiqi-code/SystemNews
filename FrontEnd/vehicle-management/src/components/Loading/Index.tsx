import { DotLoading } from 'antd-mobile';
import styles from './Index.module.scss';
import { memo } from 'react';

const PageLoading = () => (
  <div className={styles.page}>
    <DotLoading />
  </div>
);

export default memo(PageLoading);
