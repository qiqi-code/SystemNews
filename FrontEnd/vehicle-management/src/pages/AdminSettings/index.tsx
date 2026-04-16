import { useState, useEffect } from 'react';
import { NavBar, SearchBar, List, Toast, Dialog } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import styles from './index.module.scss';
import AddAdminPopup from './components/AddAdminPopup';
import { adminApi, type AdminItem } from '@/common/api/request/admin';

function AdminSettings() {
  const navigate = useNavigate();
  const [showAddPopup, setShowAddPopup] = useState(false);
  const [searchValue, setSearchValue] = useState('');
  const [adminList, setAdminList] = useState<AdminItem[]>([]);
  const [loading, setLoading] = useState(false);

  // 获取管理员列表
  const fetchAdminList = async () => {
    try {
      setLoading(true);
      const response = await adminApi.queryManager();
      setAdminList(response);
    } catch (error) {
      console.error('Error fetching admin list:', error); // 添加错误日志
      Toast.show({
        icon: 'fail',
        content: '获取管理员列表失败'
      });
    } finally {
      setLoading(false);
    }
  };

  // 添加管理员
  const handleConfirmAdd = async (selectedIds: string[]) => {
    try {
      await adminApi.addManager({ userIds: selectedIds });
      Toast.show({
        icon: 'success',
        content: '添加成功'
      });
      setShowAddPopup(false);
      fetchAdminList(); // 刷新列表
    } catch (error) {
      console.error('添加管理员失败:', error);
      Toast.show({
        icon: 'fail',
        content: String(error)
      });
    }
  };

  // 移除管理员
  const handleRemove = async (admin: AdminItem) => {
    // // 第一次确认
    // const firstConfirm = await Dialog.confirm({
    //   content: `确定要移除管理员 ${admin.managerName} 吗？`,
    //   confirmText: '移除',
    //   cancelText: '取消'
    // });

    // if (!firstConfirm) return;

    // // 第二次确认
    const secondConfirm = await Dialog.confirm({
      content: `确定要移除管理员 ${admin.managerName} 吗？`,
      confirmText: '确定移除',
      cancelText: '取消'
    });

    if (!secondConfirm) return;

    try {
      await adminApi.removeManager(admin.id);
      Toast.show({
        icon: 'success',
        content: '移除成功'
      });
      fetchAdminList(); // 刷新列表
    } catch (error) {
      Toast.show({
        icon: 'fail',
        content: error ? String(error) : '移除失败'
      });
    }
  };

  // 初始加载
  useEffect(() => {
    fetchAdminList();
  }, []);

  // 过滤列表
  const filteredList = adminList.filter((item) =>
    item.managerName.toLowerCase().includes(searchValue.toLowerCase())
  );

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
        管理员设置
      </NavBar>

      <div className={styles.content}>
        <div className={styles.searchWrapper}>
          <SearchBar
            placeholder='请输入管理员名称搜索'
            value={searchValue}
            onChange={setSearchValue}
          />
        </div>
        {loading && <div className={styles.loading}>加载中...</div>}
        <List className={styles.adminList}>
          {filteredList.map((admin) => (
            <List.Item
              key={admin.id}
              className={styles.adminItem}
              extra={
                <span
                  className={styles.removeBtn}
                  onClick={() => handleRemove(admin)}
                >
                  移除
                </span>
              }
            >
              <div className={styles.itemContent}>
                <div className={styles.name}>{admin.managerName}</div>
                {admin.department && <div className={styles.department}>{admin.department}</div>}
              </div>
            </List.Item>
          ))}
        </List>
      </div>
      <AddAdminPopup
        visible={showAddPopup}
        onClose={() => setShowAddPopup(false)}
        onConfirm={handleConfirmAdd}
        key={showAddPopup ? 'open' : 'closed'}
      />
    </div>
  );
}

export default AdminSettings;
