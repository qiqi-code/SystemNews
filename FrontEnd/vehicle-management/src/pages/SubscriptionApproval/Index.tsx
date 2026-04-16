import { useState, useEffect } from 'react';
import {
  NavBar,
  Tabs,
  List,
  Checkbox,
  Button,
  InfiniteScroll,
  DotLoading,
  Toast
} from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import styles from './Index.module.scss';
import { approvalApi } from '@/common/api/request/approval';

function SubscriptionApproval() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('subscribe');
  const [selectedIds, setSelectedIds] = useState<string[]>([]);
  const [approvalList, setApprovalList] = useState<any[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);
  const [pageNo, setPageNo] = useState(1);
  const [total, setTotal] = useState(0);
  const pageSize = 20;
  const [subscribeCount, setSubscribeCount] = useState(0);
  // const [unsubscribeCount, setUnsubscribeCount] = useState(0);

  // 获取列表数据
  const fetchList = async (isRefresh = false, tabKey?: string) => {
    if (loading) return;
    try {
      setLoading(true);
      const status = (tabKey || activeTab) === 'subscribe' ? 0 : 2;
      const currentPage = isRefresh ? 1 : pageNo;

      const res = await approvalApi.getApprovalList({
        currentPage,
        pageSize,
        status
      });

      const { list, total } = res;
      setApprovalList(isRefresh ? list : (val) => [...val, ...list]);
      setTotal(total);
      setHasMore(approvalList.length < total);
      // setHasMore(filteredList.length === pageSize);
      setPageNo(isRefresh ? 2 : currentPage + 1);

      // 更新对应的数量
      if (status === 0) {
        setSubscribeCount(total);
      } else {
        // setUnsubscribeCount(total);
      }
    } catch (error) {
      console.error('获取列表失败:', error);
    } finally {
      setLoading(false);
    }
  };

  // 当切换标签页时，重置数据并重新加载
  const handleTabChange = (key: string) => {
    setActiveTab(key);
    setSelectedIds([]);
    setPageNo(1);
    setApprovalList([]);
    setHasMore(true);
    fetchList(true, key); // 传入新的 tab key
  };

  // 初始加载
  useEffect(() => {
    fetchList(true);
  }, []); // 只在组件挂载时加载一次

  // 初始加载时获取两种状态的数量
  useEffect(() => {
    const fetchCounts = async () => {
      try {
        // 获取订阅申请数量
        const subscribeRes = await approvalApi.getApprovalList({
          currentPage: 1,
          pageSize: 1,
          status: 0
        });
        setSubscribeCount(subscribeRes.total);

        // 获取退订申请数量
        // const unsubscribeRes = await approvalApi.getApprovalList({
        //   currentPage: 1,
        //   pageSize: 1,
        //   status: 2
        // });
        // setUnsubscribeCount(unsubscribeRes.total);
      } catch (error) {
        console.error('获取数量失败:', error);
      }
    };

    fetchCounts();
  }, []);

  const handleSelect = (id: string) => {
    setSelectedIds((prev) => {
      if (prev.includes(id)) {
        return prev.filter((item) => item !== id);
      }
      return [...prev, id];
    });
  };

  const handleSelectAll = () => {
    if (selectedIds.length === approvalList.length) {
      // 如果已经全选，则取消全选
      setSelectedIds([]);
    } else {
      // 否则全选当前tab下的所有项目
      setSelectedIds(approvalList.map((item) => item.id));
    }
  };

  const handleApprove = async () => {
    if (selectedIds.length === 0) return;

    try {
      await approvalApi.doSubscriptionConfirm({
        ids: selectedIds,
        status: activeTab === 'subscribe' ? 0 : 2
      });

      Toast.show({
        icon: 'success',
        content: '审批成功'
      });

      // 成功后再清空选中状态并刷新列表
      setSelectedIds([]);
      fetchList(true);
    } catch (error) {
      Toast.show({
        icon: 'fail',
        content: '审批失败'
      });
    }
  };

  // 检查当前标签页是否全选
  const isAllSelected = approvalList.length > 0 && selectedIds.length === approvalList.length;

  // 加载更多
  const loadMore = async () => {
    if (loading) return;
    if (total <= approvalList.length) {
      setHasMore(false);
      return;
    }
    await fetchList();
  };
  return (
    <div className={styles.container}>
      <NavBar
        className={styles.navbar}
        onBack={() => navigate(-1)}
        right={
          <span
            className={`${styles.selectAll} ${isAllSelected ? styles.selected : ''}`}
            onClick={handleSelectAll}
          >
            {isAllSelected ? '取消全选' : '全选'}
          </span>
        }
      >
        {`订阅申请(${subscribeCount})`}
        {/* 订阅审批 */}
      </NavBar>

      <Tabs
        activeKey={activeTab}
        onChange={handleTabChange}
        className={styles.tabs}
      >
        {/* <Tabs.Tab
          title={`订阅申请(${subscribeCount})`}
          key='subscribe'
        /> */}
        {/* <Tabs.Tab
          title={`退订申请(${unsubscribeCount})`}
          key='unsubscribe'
        /> */}
      </Tabs>
      <div className={styles.listWrapper}>
        <List className={styles.approvalList}>
          {approvalList.map((item) => (
            <List.Item
              key={item.id}
              prefix={
                <Checkbox
                  checked={selectedIds.includes(item.id)}
                  onChange={() => handleSelect(item.id)}
                />
              }
              onClick={() => handleSelect(item.id)}
            >
              <div className={styles.itemContent}>
                <div className={styles.name}>{item.accountName}</div>
                <div className={styles.time}>{item.time}</div>
              </div>
            </List.Item>
          ))}
        </List>

        {selectedIds.length > 0 && (
          <div className={styles.footer}>
            <Button
              block
              color='primary'
              onClick={handleApprove}
              className={styles.approveBtn}
            >
              审批({selectedIds.length})
            </Button>
          </div>
        )}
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
    </div>
  );
}

export default SubscriptionApproval;
