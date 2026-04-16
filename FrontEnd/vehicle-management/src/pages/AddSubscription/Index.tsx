import { useEffect, useState } from 'react';
import { NavBar, SearchBar, List, DotLoading, InfiniteScroll } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { RightOutline } from 'antd-mobile-icons';
import styles from './Index.module.scss';
import AddSubscriptionPopup from './components/AddSubscriptionPopup';
import { subscriptionApi, SubscriptionAccount } from '@/common/api/request/subscription';
import Routes from '@/common/router/routes';

function AddSubscription() {
  const navigate = useNavigate();
  const [searchValue, setSearchValue] = useState('');
  const [showAddPopup, setShowAddPopup] = useState(false);
  const [loading, setLoading] = useState(false);
  const [list, setList] = useState<SubscriptionAccount[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 20;
  const [total, setTotal] = useState(0);
  // 获取列表数据
  const fetchList = async (isLoadMore = false) => {
    if (loading) return; // 防止重复请求
    try {
      setLoading(true);

      // 使用传入的页码，而不是状态中的currentPage
      const pageToFetch = isLoadMore ? currentPage + 1 : 1;

      const response = await subscriptionApi.getSubscriptionList({
        currentPage: pageToFetch,
        pageSize,
        search: searchValue
      });
      setTotal(response.total);
      const filteredList = response.list.filter(
        (item) => 'name' in item && 'detail' in item
      ) as SubscriptionAccount[];

      // 根据是否加载更多来更新数据和页码
      if (isLoadMore) {
        setList((prev) => [...prev, ...filteredList]);
        setCurrentPage(pageToFetch);
      } else {
        setList(filteredList);
        setCurrentPage(1);
      }

      setHasMore(filteredList.length === pageSize);
    } catch {
      // 错误处理已经在 http 拦截器中完成
    } finally {
      setLoading(false);
    }
  };

  // 加载更多数据
  const loadMore = async () => {
    if (loading) return;
    if (total <= list.length) {
      setHasMore(false);
      return;
    }
    await fetchList(true);
  };

  // 只在首次加载和搜索条件变化时获取数据
  useEffect(() => {
    fetchList(false);
  }, [searchValue]);

  // 处理列表项点击
  const handleItemClick = (item: SubscriptionAccount) => {
    navigate(Routes.SubscriptionDetail(item.id), {
      state: {
        id: item.id,
        name: item.name,
        detail: item.detail,
        files: item.files,
        icon: item.icon,
        creater: item.creater,
        createDatetime: item.createDatetime,
        groupList: item.groupList
      }
    });
  };

  return (
    <div className={styles.container}>
      <NavBar
        className={styles.navbar}
        onBack={() => navigate(-1)}
        right={
          <span
            className={styles.addBtn}
            onClick={() => setShowAddPopup(true)}
          >
            新增
          </span>
        }
      >
        新增订阅号
      </NavBar>

      <div className={styles.searchWrapper}>
        <SearchBar
          placeholder='请输入关键词信息搜索'
          value={searchValue}
          onChange={setSearchValue}
          className={styles.searchBar}
        />
      </div>

      <div className={styles.listWrapper}>
        <List className={styles.subscriptionList}>
          {list.map((item) => (
            <List.Item
              key={item.id}
              arrow={<RightOutline />}
              onClick={() => handleItemClick(item)}
              className={styles.listItem}
            >
              <div className={styles.itemContent}>
                <div className={styles.mainInfo}>
                  <div className={styles.name}>{item.name}</div>
                </div>
                <div className={styles.meta}>
                  <span className={styles.time}>{item.createDatetime}</span>
                  <span className={styles.publisher}>{item.creater}</span>
                </div>
              </div>
            </List.Item>
          ))}
        </List>

        {loading && list.length === 0 && (
          <div className={styles.loading}>
            <DotLoading />
            <span>加载中...</span>
          </div>
        )}

        <InfiniteScroll
          loadMore={loadMore}
          hasMore={hasMore}
        />
      </div>

      <AddSubscriptionPopup
        visible={showAddPopup}
        onClose={() => setShowAddPopup(false)}
        onSuccess={fetchList}
      />
    </div>
  );
}

export default AddSubscription;
