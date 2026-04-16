import { useState, useEffect } from 'react';
import { Popup, Input, Button, Toast, List, Checkbox, Tag, Collapse, SearchBar } from 'antd-mobile';
import { CloseOutline, DownOutline } from 'antd-mobile-icons';
import styles from './index.module.scss';
import { subscriptionApi, type GroupItem } from '@/common/api/request/subscription';
import { adminApi } from '@/common/api/request/admin';
import { newsApi } from '@/common/api/request/news';

interface SubscriptionAccount {
  // 根据实际情况定义 SubscriptionAccount 的结构
  id: string;
  name: string;
}

interface UserDropDown {
  code: string;
  id: string;
  mobile: string;
  name: string;
  no: string;
}

interface DepartmentItem {
  children: DepartmentItem[];
  department: boolean;
  label: string;
  userDropDowns: UserDropDown[];
  value: string;
}

interface AddGroupPopupProps {
  visible: boolean;
  onClose: () => void;
  onSuccess: () => void;
  editData?: GroupItem;
}

function AddGroupPopup({ visible, onClose, onSuccess, editData }: AddGroupPopupProps) {
  const [groupName, setGroupName] = useState('');
  const [selectedSubscriptions, setSelectedSubscriptions] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [subscriptionOptions, setSubscriptionOptions] = useState<SubscriptionAccount[]>([]);
  const [activeKey, setActiveKey] = useState<string[]>([]);
  const [userActiveKey, setUserActiveKey] = useState<string[]>([]);
  const [selectedUsers, setSelectedUsers] = useState<UserDropDown[]>([]);
  const [departmentList, setDepartmentList] = useState<DepartmentItem[]>([]);
  const [filteredDepartmentList, setFilteredDepartmentList] = useState<DepartmentItem[]>([]);
  const [expandedDepts, setExpandedDepts] = useState<string[]>([]);

  // 处理编辑数据
  // ... existing code ...

  // 处理编辑数据
  useEffect(() => {
    if (visible && editData) {
      setGroupName(editData.groupName);
      const subscriptions = editData.subscriptionAccounts?.split(',').filter(Boolean) || [];
      console.log(editData);
      setSelectedSubscriptions(subscriptions);
      setActiveKey(['1']);
      setUserActiveKey(['11']);

      // 处理人员信息回显
      if (editData.subscriberNames) {
        setSelectedUsers(editData.subscriberNames as UserDropDown[]);
      }
    } else if (!visible) {
      setGroupName('');
      setSelectedSubscriptions([]);
      setActiveKey([]);
      setUserActiveKey([]);
      setSelectedUsers([]); // 清空选中人员
    }
  }, [visible, editData]);

  // ... existing code ...

  const fetchStaffList = async (keyword?: string) => {
    try {
      setLoading(true);
      const result = await adminApi.userAll({ keyword });
      setDepartmentList(result || []);
      setFilteredDepartmentList(result || []);
    } catch (error) {
      console.error('获取人员列表失败:', error);
      Toast.show({
        icon: 'fail',
        content: '获取人员列表失败'
      });
    } finally {
      setLoading(false);
    }
  };

  // 获取订阅号列表
  const fetchSubscriptionList = async () => {
    try {
      const accounts = await newsApi.querySubscriptionAccountDropdown();
      // 添加"全部"选项
      setSubscriptionOptions(accounts);
    } catch (error) {
      console.error('获取订阅号列表失败:', error);
    }
  };

  useEffect(() => {
    if (visible) {
      fetchSubscriptionList();
      fetchStaffList();
    }
  }, [visible]);

  const handleOptionSelect = (oid: string) => {
    setSelectedSubscriptions((prev) => {
      if (prev.includes(oid)) {
        return prev.filter((id) => id !== oid);
      }
      return [...prev, oid];
    });
  };

  const handleConfirm = async () => {
    if (!groupName.trim()) {
      Toast.show({
        content: '请输入分组名称'
      });
      return;
    }

    try {
      setLoading(true);
      const params = {
        groupName,
        subscriptionAccounts: selectedSubscriptions.join(','),
        subscribers: selectedUsers.map((user) => user.id).join(',')
      };
      if (editData) {
        await subscriptionApi.updateSubscriptionGroup({
          id: editData.id,
          ...params
        });
      } else {
        await subscriptionApi.createSubscriptionGroup(params);
      }

      Toast.show({
        icon: 'success',
        content: `${editData ? '编辑' : '新增'}成功`
      });
      onSuccess();
      handleClose();
    } catch (error) {
      console.error(error);
      Toast.show({
        icon: 'fail',
        content: `${editData ? '编辑' : '新增'}失败`
      });
    } finally {
      setLoading(false);
    }
  };

  const handleClose = () => {
    onClose();
  };

  // 处理 Collapse 展开/收起
  const handleCollapseChange = (keys: string[]) => {
    setActiveKey(keys);
  };
  const handleUserCollapseChange = (keys: string[]) => {
    setUserActiveKey(keys);
  };

  // 修改渲染选中的标签列表
  const renderSelectedTags = (selectedIds: string[], options: SubscriptionAccount[]) => {
    return (
      selectedIds.length > 0 && (
        <span className={styles.selectedStaff}>
          {selectedIds.map((id) => {
            const item = options.find((s) => s.id === id);
            return (
              <Tag
                key={id}
                className={styles.staffTag}
              >
                {item?.name}
              </Tag>
            );
          })}
        </span>
      )
    );
  };

  // 渲染标题内容
  const renderTitleContent = (type: 'subscription' | 'user') => {
    const isSubscription = type === 'subscription';
    const selectedIds = isSubscription ? selectedSubscriptions : selectedUsers.map((u) => u.id);
    const text = isSubscription ? '订阅号' : '人员';

    return (
      <div className={styles.labels}>
        已选{text}({isSubscription ? selectedIds.length : selectedUsers.length}):
        {isSubscription ? (
          renderSelectedTags(selectedIds, subscriptionOptions)
        ) : (
          <span className={styles.selectedStaff}>
            {selectedUsers.map((user) => (
              <Tag
                key={user.code}
                className={styles.staffTag}
              >
                {user.name}
              </Tag>
            ))}
          </span>
        )}
      </div>
    );
  };

  // 渲染列表项
  const renderListItems = (
    options: { id: string; name: string }[],
    selectedIds: string[],
    onSelect: (id: string) => void
  ) => {
    return options.map((item) => (
      <List.Item
        key={item.id}
        prefix={
          <Checkbox
            checked={selectedIds.includes(item.id)}
            onChange={() => onSelect(item.id)}
          />
        }
        onClick={() => onSelect(item.id)}
      >
        <span className={styles.itemText}>{item.name}</span>
      </List.Item>
    ));
  };

  // 处理搜索功能
  const handleFilterDepartments = (value: string) => {
    if (!value.trim()) {
      setFilteredDepartmentList([...departmentList]);
      return;
    }

    // 递归搜索部门
    const filterDepartment = (dept: DepartmentItem): DepartmentItem | null => {
      const filteredUsers = dept.userDropDowns.filter((user) =>
        user.name.toLowerCase().includes(value.toLowerCase())
      );

      const filteredChildren = dept.children
        .map((child) => filterDepartment(child))
        .filter((child): child is DepartmentItem => child !== null);

      if (filteredUsers.length === 0 && filteredChildren.length === 0) {
        return null;
      }

      return {
        ...dept,
        userDropDowns: filteredUsers,
        children: filteredChildren
      };
    };

    const filtered = departmentList
      .map((dept) => filterDepartment(dept))
      .filter((dept): dept is DepartmentItem => dept !== null);

    setFilteredDepartmentList(filtered);
  };

  // 获取部门下所有用户
  const getAllUsersInDepartment = (department: DepartmentItem): UserDropDown[] => {
    let users: UserDropDown[] = [...department.userDropDowns];
    department.children.forEach((child) => {
      users = [...users, ...getAllUsersInDepartment(child)];
    });
    return users;
  };

  // 检查部门是否全选
  const isDepartmentFullySelected = (department: DepartmentItem): boolean => {
    const allUsers = getAllUsersInDepartment(department);
    return allUsers.every((user) => selectedUsers.some((selected) => selected.id === user.id));
  };

  // 检查部门是否部分选中
  const isDepartmentPartiallySelected = (department: DepartmentItem): boolean => {
    const allUsers = getAllUsersInDepartment(department);
    const hasSelected = allUsers.some((user) =>
      selectedUsers.some((selected) => selected.id === user.id)
    );
    return hasSelected && !isDepartmentFullySelected(department);
  };

  // 处理部门选择
  const handleDepartmentSelect = (department: DepartmentItem) => {
    const allUsers = getAllUsersInDepartment(department);

    if (isDepartmentFullySelected(department)) {
      // 如果部门已全选，则取消选择所有用户
      setSelectedUsers((prev) =>
        prev.filter((selected) => !allUsers.some((user) => user.id === selected.id))
      );
    } else {
      // 如果部门未全选，则选择所有用户
      setSelectedUsers((prev) => {
        const newSelected = [...prev];
        allUsers.forEach((user) => {
          if (!newSelected.some((selected) => selected.id === user.id)) {
            newSelected.push(user);
          }
        });
        return newSelected;
      });
    }
  };

  // 处理选择
  const handleSelect = (user: UserDropDown) => {
    setSelectedUsers((prev) => {
      const exists = prev.find((item) => item.id === user.id);
      if (exists) {
        return prev.filter((item) => item.id !== user.id);
      }
      return [...prev, user];
    });
  };

  // 处理部门展开/收起
  const toggleDepartment = (deptValue: string) => {
    setExpandedDepts((prev) =>
      prev.includes(deptValue) ? prev.filter((v) => v !== deptValue) : [...prev, deptValue]
    );
  };

  // 渲染部门及其用户
  const renderDepartmentUsers = (department: DepartmentItem, level: number = 0) => {
    const isExpanded = expandedDepts.includes(department.value);
    const isFullySelected = isDepartmentFullySelected(department);
    const isPartiallySelected = isDepartmentPartiallySelected(department);

    return (
      <div key={department.value}>
        <div
          className={styles.departmentHeader}
          style={{ paddingLeft: `${16 + level * 20}px` }}
        >
          <Checkbox
            className={styles.deptCheckbox}
            checked={isFullySelected}
            indeterminate={isPartiallySelected}
            onChange={() => handleDepartmentSelect(department)}
          />
          <div
            className={styles.deptTitle}
            onClick={() => toggleDepartment(department.value)}
          >
            <DownOutline className={`${styles.arrow} ${isExpanded ? styles.expanded : ''}`} />
            <span>{department.label}</span>
          </div>
        </div>

        {isExpanded && (
          <div className={styles.departmentContent}>
            {department.userDropDowns.map((user) => (
              <List.Item
                key={user.id}
                className={styles.userItem}
                style={{ paddingLeft: `${32 + level * 20}px` }}
                prefix={
                  <Checkbox
                    checked={selectedUsers.some((item) => item.id === user.id)}
                    onChange={() => handleSelect(user)}
                  />
                }
                onClick={() => handleSelect(user)}
              >
                <div className={styles.staffInfo}>
                  <span className={styles.name}>{user.name}</span>
                  {user.no && <span className={styles.no}>({user.no})</span>}
                </div>
              </List.Item>
            ))}
            {department.children?.map((child) => renderDepartmentUsers(child, level + 1))}
          </div>
        )}
      </div>
    );
  };

  return (
    <Popup
      visible={visible}
      onMaskClick={handleClose}
      bodyStyle={{
        borderTopLeftRadius: '8px',
        borderTopRightRadius: '8px',
        height: '85vh'
      }}
    >
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.placeholder} />
          <span className={styles.title}>{editData ? '编辑分组' : '新增分组'}</span>
          <CloseOutline
            className={styles.closeIcon}
            onClick={handleClose}
          />
        </div>

        <div className={styles.content}>
          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>
              分组名称
            </div>
            <Input
              placeholder='请输入分组名称'
              value={groupName}
              onChange={setGroupName}
              maxLength={50}
            />
          </div>

          <div className={styles.formItem}>
            <div className={styles.label}>
              {/* <span className={styles.required}>*</span> */}
              该分组必须订阅的订阅号
            </div>
            <Collapse
              activeKey={activeKey}
              onChange={handleCollapseChange}
            >
              <Collapse.Panel
                key='1'
                title={renderTitleContent('subscription')}
              >
                <List className={styles.staffList}>
                  {renderListItems(subscriptionOptions, selectedSubscriptions, handleOptionSelect)}
                </List>
              </Collapse.Panel>
            </Collapse>
          </div>

          <div className={styles.formItem}>
            <div className={styles.label}>
              {/* <span className={styles.required}>*</span> */}
              选择人员
            </div>
            <Collapse
              activeKey={userActiveKey}
              onChange={handleUserCollapseChange}
            >
              <Collapse.Panel
                key='11'
                title={renderTitleContent('user')}
              >
                <div className={styles.searchWrapper}>
                  <SearchBar
                    placeholder='请输入姓名搜索'
                    onChange={handleFilterDepartments}
                  />
                </div>
                <List className={styles.staffList}>
                  {filteredDepartmentList.map((department) => renderDepartmentUsers(department))}
                </List>
              </Collapse.Panel>
            </Collapse>
          </div>
        </div>

        <div className={styles.footer}>
          <Button
            block
            color='primary'
            onClick={handleConfirm}
            loading={loading}
          >
            确定
          </Button>
        </div>
      </div>
    </Popup>
  );
}

export default AddGroupPopup;
