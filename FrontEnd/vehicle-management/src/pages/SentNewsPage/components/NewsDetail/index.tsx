import { NavBar, Button, Dialog, Toast } from 'antd-mobile';
import { useNavigate, useLocation } from 'react-router-dom';
import styles from './Index.module.scss';

import { newsApi, type NewsItem } from '@/common/api/request/news';
import { globalBOName } from '@/common/api/auth';
import FileUpload from '@/components/FileUpload/Index';
import { getViewUrl } from '@/common/api/request/file.ts';
function NewsDetail() {
  const navigate = useNavigate();
  const location = useLocation();
  const newsData = location.state as NewsItem;

  const handleDelete = async () => {
    const result = await Dialog.confirm({
      content: '确定删除该快讯吗？',
      confirmText: '删除',
      cancelText: '取消'
    });

    if (result) {
      try {
        await newsApi.deleteNews(newsData.id);
        Toast.show({
          icon: 'success',
          content: '删除成功'
        });
        navigate(-1);
      } catch (error) {
        Toast.show({
          icon: 'fail',
          content: '删除失败'
        });
      }
    }
  };
  return (
    <div className={styles.container}>
      <NavBar onBack={() => navigate(-1)}>快讯详情</NavBar>

      <div className={styles.content}>
        <h1 className={styles.title}>{newsData.title}</h1>
        <div className={styles.introduction}>{newsData.introduction}</div>
        <div className={styles.meta}>
          <span>{newsData.publishDepName}</span>
          <span>{newsData.publisherName}</span>
          <span>{newsData.publishTime}</span>
          <span>浏览量 {newsData.pageViews}</span>
        </div>
        {newsData.images?.length > 0 && (
          <div className={styles.imageWrapper}>
            <img
              src={getViewUrl(newsData.id || '', newsData.images[0].fileName || '', 'IMAGE')}
              alt={''}
            />
          </div>
        )}
        <div className={styles.content}>{newsData.content}</div>
        {newsData.files && newsData.files.length > 0 && (
          <div className={styles.attachments}>
            <FileUpload
              boId={newsData.id}
              boName={globalBOName.news}
              files={newsData.files}
              maxCount={9}
              readonly
              boItemName='FILES'
            />
          </div>
        )}
      </div>

      <div className={styles.actions}>
        <Button
          color='primary'
          onClick={() =>
            navigate('/add-news', {
              state: {
                type: 'edit',
                editData: newsData,
                from: '/sent-news-page'
              }
            })
          }
        >
          编辑
        </Button>
        <Button
          color='danger'
          onClick={handleDelete}
        >
          删除
        </Button>
      </div>
    </div>
  );
}

export default NewsDetail;
