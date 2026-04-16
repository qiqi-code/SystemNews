import { useState, useEffect } from 'react';
import { NavBar, SearchBar, List, InfiniteScroll, DotLoading } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { newsApi, type NewsItem } from '@/common/api/request/news';
import styles from './Index.module.scss';
import { useRequest, useDebounce } from 'ahooks';

function NewsList() {
  const navigate = useNavigate();
  const [searchValue, setSearchValue] = useState('');
  const [loading, setLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [hasMore, setHasMore] = useState(true);
  const [newsList, setNewsList] = useState<NewsItem[]>([]);
  const [total, setTotal] = useState(0);
  const pageSize = 20;

  // 使用 useDebounce 处理搜索关键词
  const debouncedSearchValue = useDebounce(searchValue, { wait: 500 });

  // 使用 useRequest 处理请求
  const { run: fetchList } = useRequest(
    async (isRefresh?: boolean) => {
      if (loading) return; // 防止重复请求
      try {
        setLoading(true);

        // 使用传入的页码，而不是状态中的currentPage
        const pageToFetch = isRefresh ? currentPage + 1 : 1;

        const response = await newsApi.getNewsList({
          currentPage: pageToFetch,
          pageSize,
          search: searchValue,
          isSend: false
        });
        setTotal(response.total);
        const filteredList = response.list.filter(
          (item) => 'title' in item && 'publisher' in item
        ) as NewsItem[];

        // 根据是否加载更多来更新数据和页码
        if (isRefresh) {
          setNewsList((prev) => [...prev, ...filteredList]);
          setCurrentPage(pageToFetch);
        } else {
          setNewsList(filteredList);
          setCurrentPage(1);
        }

        setHasMore(filteredList.length === pageSize);
      } catch {
        // 错误处理已经在 http 拦截器中完成
      } finally {
        setLoading(false);
      }
    },
    {
      manual: true,
      // 添加默认请求
      ready: true,
      defaultParams: [true]
    }
  );

  // 加载更多
  const loadMore = async () => {
    if (loading) return;
    if (total <= newsList.length) {
      setHasMore(false);
      return;
    }
    await fetchList(true);
  };

  // 监听搜索值变化
  useEffect(() => {
    fetchList(false);
  }, [debouncedSearchValue]);

  return (
    <div className={styles.container}>
      <NavBar
        onBack={() => navigate('/workbench')}
        right={
          <span
            className={styles.addBtn}
            onClick={() => navigate('/add-news')}
          >
            新建
          </span>
        }
      >
        暂存快讯
      </NavBar>

      <div className={styles.searchWrapper}>
        <SearchBar
          placeholder='请输入关键词信息搜索'
          value={searchValue}
          onChange={setSearchValue}
          className={styles.searchBar}
        />
      </div>

      <List className={styles.newsList}>
        {newsList.map((item) => (
          <List.Item
            key={item.id}
            onClick={() => {
              navigate('/add-news', {
                state: {
                  type: 'edit',
                  editData: item
                }
              });
            }}
          >
            <div className={styles.itemContent}>
              <div className={styles.mainInfo}>
                <div className={styles.title}>{item.title}</div>
                <div className={styles.meta}>
                  <span className={styles.time}>{item.createDate || '-'}</span>
                  <span className={styles.divider}>|</span>
                  <span className={styles.publisher}>{item.publisherName}</span>
                </div>
              </div>
            </div>
          </List.Item>
        ))}
      </List>

      {loading && newsList.length === 0 && (
        <div className={styles.loading}>
          <DotLoading />
          <span>加载中</span>
        </div>
      )}
      <InfiniteScroll
        loadMore={loadMore}
        hasMore={hasMore}
        threshold={250}
      ></InfiniteScroll>
    </div>
  );
}

export default NewsList;
