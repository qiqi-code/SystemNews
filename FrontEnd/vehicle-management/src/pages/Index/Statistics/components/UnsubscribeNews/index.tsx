import { useState, useEffect } from 'react';
import { NavBar, SearchBar, List, Checkbox, Button, DotLoading, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
// import { useDebounce } from 'ahooks';
import { subscriptionApi } from '@/common/api/request/subscription';
import styles from './index.module.scss';
import { newsApi } from '@/common/api/request/news';
import { globalUserId } from '@/common/api/auth';

function UnsubscribeNews() {
  const navigate = useNavigate();
  // const [activeKey, setActiveKey] = useState('1');
  const [searchValue, setSearchValue] = useState('');
  const [selectedIds, setSelectedIds] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [list, setList] = useState<any[]>([]);

  // 使用 useDebounce 处理搜索关键词
  // const debouncedSearchValue = useDebounce(searchValue, { wait: 500 });

  // 获取列表数据
  const fetchList = async () => {
    try {
      setLoading(true);
      const response = await subscriptionApi.subscribed({
        subscriptionStatus: 1,
        // subscriptionStatus: Number(activeKey),
        search: searchValue
      });
      setList(response);
    } catch (error) {
      console.error('获取列表失败:', error);
    } finally {
      setLoading(false);
    }
  };

  // 监听 tab 切换和搜索值变化
  useEffect(() => {
    fetchList();
    // }, [activeKey, debouncedSearchValue]);
  }, []);

  // 过滤列表数据
  const getFilteredList = () => {
    if (!searchValue) return list;

    return list.filter((item) =>
      item.accountName?.toLowerCase().includes(searchValue.toLowerCase())
    );
  };

  const handleSelect = (id: string) => {
    setSelectedIds((prev) => {
      if (prev.includes(id)) {
        return prev.filter((item) => item !== id);
      }
      return [...prev, id];
    });
  };

  const handleSelectAll = () => {
    const currentList = getFilteredList();
    const allSelected = currentList.every((item) => selectedIds.includes(item.id));

    if (allSelected) {
      setSelectedIds((prev) => prev.filter((id) => !currentList.some((item) => item.id === id)));
    } else {
      const currentIds = currentList.map((item) => item.id);
      setSelectedIds((prev) => {
        const uniqueIds = new Set([...prev, ...currentIds]);
        return Array.from(uniqueIds);
      });
    }
  };

  // 判断当前列表是否全选
  const isAllSelected = () => {
    const currentList = getFilteredList();
    return currentList.length > 0 && currentList.every((item) => selectedIds.includes(item.id));
  };

  //SubscriptionApply(0,"订阅申请"),
  //  Subscription(1,"已订阅"),
  //  UnSubscriptionApply(2,"退订申请"),
  //  UnSubscription(3,"已退订"),
  //  NotSubscription(4,"未订阅")
  const handleUnsubscribe = async () => {
    if (selectedIds.length === 0) return;
    try {
      await newsApi.doSubscriptionApply({
        id: selectedIds.join(','),
        userId: globalUserId,
        status: 2
      });
      Toast.show({
        icon: 'success',
        content: '提交成功'
      });
      setSelectedIds([]); // 清空选中状态
      fetchList(); // 刷新列表数据
    } catch (error) {
      console.error('提交失败:', error);
      Toast.show({
        icon: 'fail',
        content: error ? String(error) : '提交失败'
      });
    }
  };
  return (
    <div className={styles.container}>
      <NavBar
        onBack={() => navigate(-1)}
        right={
          <div>
            {/* {activeKey === '1' ? ( */}
            <span
              className={`${styles.selectAll} ${isAllSelected() ? styles.selected : ''}`}
              onClick={handleSelectAll}
            >
              {isAllSelected() ? '取消全选' : '全选'}
            </span>
            {/* ) : null} */}
          </div>
        }
      >
        取消订阅
      </NavBar>

      {/* <Tabs
        activeKey={activeKey}
        onChange={setActiveKey}
        className={styles.tabs}
      > */}
      {/* <Tabs.Tab
          title='已订阅'
          key='1'
        > */}
      <div className={styles.tabPanel}>
        <div className={styles.searchWrapper}>
          <SearchBar
            placeholder='请输入关键词信息搜索'
            value={searchValue}
            onChange={setSearchValue}
          />
        </div>

        <div className={styles.listWrapper}>
          {loading ? (
            <div className={styles.loading}>
              <span>加载中</span>
              <DotLoading />
            </div>
          ) : (
            <List className={styles.list}>
              {getFilteredList().map((item) => (
                <List.Item
                  key={item.id}
                  prefix={
                    // activeKey === '1' && (
                    <Checkbox
                      checked={selectedIds.includes(item.id)}
                      onChange={() => handleSelect(item.id)}
                    />
                    // )
                  }
                  onClick={() => handleSelect(item.id)}
                >
                  <div className={styles.itemContent}>
                    <div className={styles.title}>{item.accountName}</div>
                    <div className={styles.meta}>
                      <span>发布人</span>
                      <span>{item.accountCreateUserName}</span>
                    </div>
                  </div>
                </List.Item>
              ))}
            </List>
          )}
        </div>
      </div>
      {/* </Tabs.Tab> */}

      {/* <Tabs.Tab
          title='退订申请'
          key='2'
        >
          <div className={styles.tabPanel}>
            <div className={styles.searchWrapper}>
              <SearchBar
                placeholder='请输入关键词信息搜索'
                value={searchValue}
                onChange={setSearchValue}
              />
            </div>

            <div className={styles.listWrapper}>
              {loading ? (
                <div className={styles.loading}>
                  <span>加载中</span>
                  <DotLoading />
                </div>
              ) : (
                <List className={styles.list}>
                  {getFilteredList().map((item) => (
                    <List.Item key={item.id}>
                      <div className={styles.itemContent}>
                        <div className={styles.title}>{item.accountName}</div>
                        <div className={styles.meta}>
                          <span>发布人</span>
                          <span>{item.accountCreateUserName}</span>
                        </div>
                      </div>
                    </List.Item>
                  ))}
                </List>
              )}
            </div>
          </div>
        </Tabs.Tab>
      </Tabs> */}
      {/* {activeKey === '1' &&  */}
      {selectedIds.length > 0 && (
        <div className={styles.footer}>
          <Button
            block
            color='primary'
            onClick={handleUnsubscribe}
            className={styles.unsubscribeBtn}
          >
            退订({selectedIds.length})
          </Button>
        </div>
      )}
    </div>
  );
}

export default UnsubscribeNews;
