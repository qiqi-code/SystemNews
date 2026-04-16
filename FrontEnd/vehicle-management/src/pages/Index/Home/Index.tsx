import { useState, useEffect } from 'react';
import { List, Dropdown, Toast, InfiniteScroll, DotLoading } from 'antd-mobile';
import { SearchOutline } from 'antd-mobile-icons';
import styles from './Index.module.scss';
import { useNavigate } from 'react-router-dom';
import SearchPopup from './components/SearchPopup';
import { getViewUrl } from '@/common/api/request/file.ts';
import {
  newsApi,
  type NewsItem,
  type SubscriptionAccount,
  type QueryNewsParams
} from '@/common/api/request/news';

function Home() {
  const navigate = useNavigate();
  const [showSearch, setShowSearch] = useState(false);
  const [loading, setLoading] = useState(false);
  const [newsList, setNewsList] = useState<NewsItem[]>([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [hasMore, setHasMore] = useState(true);
  const [total, setTotal] = useState(0);
  const [search, setSearchValue] = useState('');
  const [publishTime, setPublishTime] = useState('');
  const [publisher, setPublisher] = useState([]);
  const pageSize = 20;
  const [subscriptionAccounts, setSubscriptionAccounts] = useState<SubscriptionAccount[]>([]);
  const [selectedSubscription, setSelectedSubscription] = useState<{ id: string; name: string }>({
    id: '',
    name: '全部'
  });

  // 获取订阅号列表
  const fetchSubscriptionAccounts = async () => {
    try {
      const accounts = await newsApi.querySubscriptionAccountDropdown();
      // 添加"全部"选项{ id: 'all', name: '全部' },
      setSubscriptionAccounts([...accounts]);
    } catch (error) {
      console.error('获取订阅号列表失败:', error);
    }
  };

  // 获取列表数据
  const fetchList = async (isRefresh = false, id?: string) => {
    console.log(isRefresh, id);
    const subscriptionIds = id ? [id] : [];
    if (loading) return;
    try {
      setLoading(true);
      const pageToFetch = isRefresh ? 1 : currentPage;
      const response = await newsApi.queryNewsByHomePage({
        currentPage: pageToFetch,
        pageSize,
        search: search,
        subscriptionIds,
        publishTime: publishTime,
        publisher: publisher
      });

      const { list, total } = response;

      // 根据是否刷新来更新数据
      if (isRefresh) {
        setNewsList(list);
        setCurrentPage(2);
      } else {
        setNewsList((prev) => [...prev, ...list]);
        setCurrentPage((val) => val + 1);
      }

      setTotal(total);
      setHasMore(list.length === pageSize);
    } catch (error) {
      console.error('获取列表失败:', error);
    } finally {
      setLoading(false);
    }
  };

  // 加载更多
  const loadMore = async () => {
    if (loading) return;
    if (total <= newsList.length) {
      setHasMore(false);
      return;
    }
    await fetchList(false);
  };

  // 初始加载
  useEffect(() => {
    fetchSubscriptionAccounts();
    fetchList(true);
  }, [selectedSubscription]); // 当选中的订阅号变化时重新加载

  // 处理订阅号选择
  const handleSubscriptionSelect = (id: string, name: string) => {
    setSelectedSubscription({ id, name });
    fetchList(true, id); // 选择后重新加载列表
  };

  const handleNewsClick = (news: NewsItem) => {
    navigate(`/news-detail/${news.id}`, {
      state: news // 传递整个新闻数据
    });
  };

  // 处理搜索
  const handleSearch = async (data: any) => {
    try {
      setLoading(true);
      setSearchValue(data.keyword);
      setPublishTime(data.publishTime);
      setPublisher(data.publisher);
      const params: QueryNewsParams = {
        currentPage: 1,
        pageSize: 20,
        search: data.keyword || '',
        subscriptionIds: selectedSubscription.id ? [selectedSubscription.id] : [],
        publishTime: data.publishTime || '',
        publisher: data.publisher || []
      };
      const result = await newsApi.queryNewsByHomePage(params);
      setNewsList(result.list);
    } catch (error) {
      Toast.show({
        icon: 'fail',
        content: '搜索失败'
      });
    } finally {
      setLoading(false);
      setShowSearch(false);
    }
  };

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <Dropdown>
          <Dropdown.Item
            key='subscription'
            title={selectedSubscription.name}
            className={styles.dropdownItem}
          >
            <div>
              <List
                className={styles.subscriptionList}
                style={{
                  maxHeight: '40vh',
                  overflowY: 'auto'
                }}
              >
                <List.Item
                  key='all'
                  onClick={() => handleSubscriptionSelect('', '全部')}
                  className={styles.subscriptionList}
                >
                  全部
                </List.Item>
                {subscriptionAccounts.map((item) => (
                  <List.Item
                    className={styles.subscriptionList}
                    key={item.id}
                    onClick={() => handleSubscriptionSelect(item.id, item.name)}
                  >
                    {item.name}
                  </List.Item>
                ))}
              </List>
            </div>
          </Dropdown.Item>
        </Dropdown>
        <div className={styles.divider}></div>
        <div className={styles.searchBtn}>
          高级查询
          <SearchOutline
            className={styles.searchIcon}
            onClick={() => setShowSearch(true)}
          />
        </div>
      </div>

      <div className={styles.listWrapper}>
        <List className={styles.newsList}>
          {newsList.map((news) => (
            <List.Item
              key={news.id}
              className={styles.newsItem}
              onClick={() => handleNewsClick(news)}
              arrowIcon={false}
            >
              <div className={styles.newsContent}>
                <h3 className={styles.title}>{news.title}</h3>
                <p className={styles.content}>{news.content}</p>
                {news.images.length > 0 && (
                  <div className={styles.imageWrapper}>
                    <img
                      src={getViewUrl(news.id || '', news.images[0].fileName || '', 'IMAGE')}
                      alt={''}
                    />
                  </div>
                )}
                <div className={styles.footer}>
                  <div>
                    <span className={styles.publisher}>{news.publishDepName}</span>
                    <span className={styles.name}>{news.publisherName}</span>
                  </div>
                  <span className={styles.time}>{news.publishTime}</span>
                </div>
              </div>
            </List.Item>
          ))}
        </List>
        {loading && (
          <div className={styles.loading}>
            <span>加载中</span>
            <DotLoading />
          </div>
        )}
        <InfiniteScroll
          loadMore={loadMore}
          hasMore={hasMore}
        ></InfiniteScroll>
      </div>

      <SearchPopup
        visible={showSearch}
        onClose={() => setShowSearch(false)}
        onConfirm={handleSearch}
      />
    </div>
  );
}

export default Home;
