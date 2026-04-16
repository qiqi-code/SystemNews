import { useState, useEffect } from 'react';
import { NavBar, SearchBar, List, Checkbox, Button, Tabs, DotLoading, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
// import { useDebounce } from 'ahooks';
import { subscriptionApi } from '@/common/api/request/subscription';
import styles from './index.module.scss';
import { newsApi } from '@/common/api/request/news';
import { globalUserId } from '@/common/api/auth';

function SubscriptionApply() {
  const navigate = useNavigate();
  const [activeKey, setActiveKey] = useState('4');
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
        subscriptionStatus: Number(activeKey),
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
  }, [activeKey]);
  const handleSelect = (id: string) => {
    setSelectedIds((prev) => {
      if (prev.includes(id)) {
        return prev.filter((item) => item !== id);
      }
      return [...prev, id];
    });
  };

  const handleSelectAll = () => {
    const currentList = getFilteredList(); // 使用过滤后的列表
    const allSelected = currentList.every((item) => selectedIds.includes(item.accountId));

    if (allSelected) {
      // 如果当前页全选了，则取消全选
      setSelectedIds((prev) =>
        prev.filter((id) => !currentList.some((item) => item.accountId === id))
      );
    } else {
      // 如果没有全选，则全选当前页
      const currentIds = currentList.map((item) => item.accountId);
      setSelectedIds((prev) => {
        const uniqueIds = new Set([...prev, ...currentIds]);
        return Array.from(uniqueIds);
      });
    }
  };

  // 判断当前列表是否全选
  const isAllSelected = () => {
    const currentList = getFilteredList();
    return (
      currentList.length > 0 && currentList.every((item) => selectedIds.includes(item.accountId))
    );
  };

  // const status = [
  //   { id: 0, status: "订阅申请", description: "用户已提交订阅申请" },
  //   { id: 1, status: "已订阅", description: "用户已成功订阅" },
  //   { id: 2, status: "退订申请", description: "用户已提交退订申请" },
  //   { id: 3, status: "已退订", description: "用户已成功退订" },
  //   { id: 4, status: "未订阅", description: "用户未订阅" },
  // ];

  const handleSubscribe = async () => {
    if (selectedIds.length === 0) return;
    try {
      await newsApi.doSubscriptionApply({
        accountId: selectedIds.join(','),
        userId: globalUserId,
        status: 0
      });
      Toast.show({
        icon: 'success',
        content: '订阅成功'
      });
      setSelectedIds([]); // 清空选中状态
      fetchList(); // 刷新列表数据
    } catch (error) {
      Toast.show({
        icon: 'fail',
        content: '订阅失败'
      });
    }
  };

  // 过滤列表数据
  const getFilteredList = () => {
    if (!searchValue) return list;

    return list.filter((item) =>
      item.accountName?.toLowerCase().includes(searchValue.toLowerCase())
    );
  };

  // 渲染列表内容
  const renderListContent = () => {
    return (
      <div className={styles.tabContent}>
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
                  key={item.accountId}
                  prefix={
                    activeKey === '4' && (
                      <Checkbox
                        checked={selectedIds.includes(item.accountId)}
                        onChange={() => handleSelect(item.accountId)}
                      />
                    )
                  }
                  onClick={() => activeKey === '4' && handleSelect(item.accountId)}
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
    );
  };

  return (
    <div className={styles.container}>
      <NavBar
        onBack={() => navigate(-1)}
        right={
          activeKey === '4' ? (
            <span
              className={`${styles.selectAll} ${isAllSelected() ? styles.selected : ''}`}
              onClick={handleSelectAll}
            >
              {isAllSelected() ? '取消全选' : '全选'}
            </span>
          ) : null
        }
      >
        订阅申请
      </NavBar>

      <Tabs
        activeKey={activeKey}
        onChange={setActiveKey}
        className={styles.tabs}
      >
        <Tabs.Tab
          title='未订阅'
          key='4'
        >
          {renderListContent()}
        </Tabs.Tab>

        <Tabs.Tab
          title='已订阅'
          key='1'
        >
          {renderListContent()}
        </Tabs.Tab>

        <Tabs.Tab
          title='预约申请中'
          key='0'
        >
          {renderListContent()}
        </Tabs.Tab>
      </Tabs>

      {activeKey === '4' && selectedIds.length > 0 && (
        <div className={styles.footer}>
          <Button
            block
            color='primary'
            onClick={handleSubscribe}
            className={styles.subscribeBtn}
          >
            订阅({selectedIds.length})
          </Button>
        </div>
      )}
    </div>
  );
}

export default SubscriptionApply;
