import { useState, useEffect } from 'react';
import { NavBar, Toast } from 'antd-mobile';
import { useNavigate, useLocation } from 'react-router-dom';
import styles from './Index.module.scss';
import { NewsItem } from '@/common/api/request/news';
import FileUpload from '@/components/FileUpload/Index';
import { getViewUrl } from '@/common/api/request/file.ts';
import { globalBOName } from '@/common/api/auth';
import { newsApi } from '@/common/api/request/news';
import { globalUserId } from '@/common/api/auth';

function NewsDetail() {
  const navigate = useNavigate();
  const location = useLocation();
  const newsDetail = location.state as NewsItem;
  const [newsView, setNewsView] = useState<any>(null);

  useEffect(() => {
    newsApi.queryNewsView(newsDetail.id).then((res) => {
      setNewsView(res);
    });
  }, [newsDetail]);

  if (!newsView) {
    return (
      <div className={styles.container}>
        <NavBar onBack={() => navigate(-1)}>加载中...</NavBar>
      </div>
    );
  }
  const handleSubscribe = async () => {
    if (newsView.status !== 4 && newsView.status !== 1) {
      return;
    }
    try {
      const state = newsView.status === 4 ? 0 : 2;
      const [id, status] =
        newsView.status === 4 ? ['accountId', newsView.subscription.id] : ['id', newsView.applyId];
      await newsApi.doSubscriptionApply({
        [id]: status,
        userId: globalUserId,
        status: state
      });
      Toast.show({
        icon: 'success',
        content: state === 0 ? '订阅成功' : '取消订阅成功'
      });
      newsApi.queryNewsView(newsDetail.id).then((res) => {
        setNewsView(res);
      });
    } catch (error) {
      Toast.show({
        icon: 'fail',
        content: error ? String(error) : '订阅失败'
      });
    }
  };

  const statusList = {
    0: '订阅申请中',
    1: '取消订阅', //已订阅的
    2: '退订申请中',
    3: '已退订',
    4: '订阅' //'未订阅的'
  };

  // 添加默认状态处理
  const getStatusText = (status: number | undefined): string => {
    if (typeof status !== 'number' || !(status in statusList)) {
      return '未知状态';
    }
    return statusList[status as keyof typeof statusList];
  };
  return (
    <div className={styles.container}>
      <NavBar
        className={styles.navbar}
        onBack={() => navigate(-1)}
        right={
          <span
            className={newsView.status === 4 || newsView.status === 1 ? styles.subscribe : ''}
            onClick={newsView.status === 4 || newsView.status === 1 ? handleSubscribe : undefined}
          >
            {getStatusText(newsView.status)}
          </span>
        }
      >
        {newsView.title}
      </NavBar>
      <div className={styles.content}>
        <h1 className={styles.title}>{newsView.title}</h1>
        <div className={styles.introduction}>{newsView.introduction}</div>
        <div className={styles.meta}>
          <span>{newsView.publishDepName}</span>
          <span>{newsView.publisherName}</span>
          <span>{newsView.publishTime}</span>
          <span>浏览量 {newsView.pageViews}</span>
        </div>
        {newsView.images?.length > 0 && (
          <div className={styles.imageWrapper}>
            <img
              src={getViewUrl(newsView.id || '', newsView.images[0].fileName || '', 'IMAGE')}
              alt={''}
            />
          </div>
        )}
        <div className={styles.content}>{newsView.content}</div>
        {newsView.files && newsView.files.length > 0 && (
          <div className={styles.attachments}>
            <FileUpload
              boId={newsView.id}
              boName={globalBOName.news}
              files={newsView.files}
              maxCount={9}
              readonly
              boItemName='FILES'
            />
          </div>
        )}
      </div>
    </div>
  );
}

export default NewsDetail;
