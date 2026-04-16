import { useState, useEffect, useRef, useCallback } from 'react';
import { NavBar, SearchBar, List, Dialog, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import styles from './Index.module.scss';
import AddGroupPopup from './components/AddGroupPopup';
import { subscriptionApi, type GroupItem } from '@/common/api/request/subscription';
import { useRequest } from 'ahooks';
import { DownOutline, UpOutline } from 'antd-mobile-icons';

function SubscriptionGrouping() {
  const navigate = useNavigate();
  const [searchValue, setSearchValue] = useState('');
  const [showAddPopup, setShowAddPopup] = useState(false);
  // const [pageNum, setPageNum] = useState(1);
  const [groupList, setGroupList] = useState<GroupItem[]>([]);
  const [editingGroup, setEditingGroup] = useState<GroupItem | undefined>();
  const [expandedGroups, setExpandedGroups] = useState<string[]>([]);
  const [overflowGroups, setOverflowGroups] = useState<string[]>([]);
  const contentRefs = useRef<{ [key: string]: HTMLDivElement | null }>({});

  const { run } = useRequest(
    async () => {
      const response = await subscriptionApi.querySubscriptionGroupByPage({
        search: ''
      });
      setGroupList(response);
      return response;
    },
    {
      manual: true,
      debounceWait: 300
    }
  );

  useEffect(() => {
    run();
  }, []);

  const handleSearch = (value: string) => {
    setSearchValue(value);
  };

  const filteredGroupList = groupList.filter(
    (group: GroupItem) =>
      !searchValue.trim() || group.groupName.toLowerCase().includes(searchValue.toLowerCase())
  );

  const refreshList = () => {
    // setPageNum(1);
    run();
  };

  const handleDelete = async (id: string) => {
    const result = await Dialog.confirm({
      content: '确定要删除该分组吗？',
      cancelText: '取消',
      confirmText: '确定'
    });

    if (result) {
      try {
        await subscriptionApi.deleteSubscriptionGroup(id);
        Toast.show({
          icon: 'success',
          content: '删除成功'
        });
        refreshList();
      } catch (error) {
        console.error('删除失败:', error);
        Toast.show({
          icon: 'fail',
          content: '删除失败'
        });
      }
    }
  };

  const toggleExpand = (groupId: string) => {
    setExpandedGroups((prev) =>
      prev.includes(groupId) ? prev.filter((id) => id !== groupId) : [...prev, groupId]
    );
  };

  // 使用 useCallback 包装 checkOverflow
  const checkOverflow = useCallback((groupId: string) => {
    const element = contentRefs.current[groupId];
    if (element) {
      const isOverflowing = element.scrollHeight > element.clientHeight;
      setOverflowGroups((prev) =>
        isOverflowing
          ? prev.includes(groupId)
            ? prev
            : [...prev, groupId]
          : prev.filter((id) => id !== groupId)
      );
    }
  }, []);

  // 使用 useEffect 监听内容变化
  useEffect(() => {
    Object.keys(contentRefs.current).forEach(checkOverflow);
  }, [checkOverflow, groupList]); // 添加 groupList 作为依赖

  // 监听窗口大小变化
  useEffect(() => {
    const handleResize = () => {
      Object.keys(contentRefs.current).forEach(checkOverflow);
    };

    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, [checkOverflow]);

  return (
    <div className={styles.container}>
      <NavBar
        onBack={() => navigate(-1)}
        right={
          <span
            className={styles.addBtn}
            onClick={() => setShowAddPopup(true)}
          >
            新增分组
          </span>
        }
      >
        订阅分组
      </NavBar>

      <div className={styles.searchWrapper}>
        <SearchBar
          placeholder='请输入关键词信息搜索'
          value={searchValue}
          onChange={handleSearch}
        />
      </div>

      <List className={styles.groupList}>
        {filteredGroupList.map((item: GroupItem) => (
          <List.Item
            key={item.id}
            className={styles.groupItem}
          >
            <div className={styles.groupName}>
              <span className={styles.divider} />
              <span>{item.groupName}</span>
            </div>
            <div
              className={`${styles.members} ${expandedGroups.includes(item.id) ? styles.expanded : ''}`}
              onClick={() => overflowGroups.includes(item.id) && toggleExpand(item.id)}
            >
              <div
                ref={(el) => {
                  contentRefs.current[item.id] = el;
                }}
                className={styles.memberContent}
              >
                {item.subscriberNames?.length ? (
                  item.subscriberNames.map((subscriber) => subscriber.name).join('、')
                ) : (
                  <span>无成员</span>
                )}
              </div>
              {overflowGroups.includes(item.id) && (
                <div className={styles.expandIcon}>
                  {expandedGroups.includes(item.id) ? <UpOutline /> : <DownOutline />}
                </div>
              )}
            </div>
            <div className={styles.actions}>
              <span onClick={() => setEditingGroup(item)}>编辑分组</span>
              <span
                className={styles.deleteBtn}
                onClick={() => handleDelete(item.id)}
              >
                删除分组
              </span>
            </div>
          </List.Item>
        ))}
      </List>

      <AddGroupPopup
        visible={showAddPopup || !!editingGroup}
        editData={editingGroup}
        onClose={() => {
          setShowAddPopup(false);
          setEditingGroup(undefined);
        }}
        onSuccess={() => {
          setShowAddPopup(false);
          setEditingGroup(undefined);
          refreshList();
        }}
      />
    </div>
  );
}

export default SubscriptionGrouping;
