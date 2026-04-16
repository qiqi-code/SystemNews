import { useState, useEffect } from 'react';
import { Popup, SearchBar, List, Checkbox, Button } from 'antd-mobile';
import { CloseOutline, DownOutline } from 'antd-mobile-icons';
import styles from './index.module.scss';
import { adminApi } from '@/common/api/request/admin';
import PropTypes from 'prop-types'; // 导入 PropTypes

interface UserDropDown {
  id: string;
  code?: string;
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

interface ChangeUserProps {
  value?: UserDropDown[];
  onChange?: (value: UserDropDown[]) => void;
}

function ChangeUser({ value = [], onChange }: ChangeUserProps) {
  const [visible, setVisible] = useState(false);
  const [departmentList, setDepartmentList] = useState<DepartmentItem[]>([]);
  const [selectedUsers, setSelectedUsers] = useState<UserDropDown[]>(value);
  const [expandedDepts, setExpandedDepts] = useState<string[]>([]);
  const [searchValue, setSearchValue] = useState('');
  const [filteredDepartmentList, setFilteredDepartmentList] = useState<DepartmentItem[]>([]);

  // 获取人员列表
  const fetchStaffList = async () => {
    try {
      const result = await adminApi.userAll();
      setDepartmentList(result || []);
      setFilteredDepartmentList(result || []);
    } catch (error) {
      console.error('获取人员列表失败:', error);
    }
  };

  useEffect(() => {
    if (visible) {
      fetchStaffList();
    }
  }, [visible]);

  // 监听外部传入的 value 变化
  useEffect(() => {
    if (value?.length) {
      setSelectedUsers(value);
    }
  }, [value]);

  // 处理搜索
  const handleSearch = (value: string) => {
    setSearchValue(value);

    if (!value.trim()) {
      setFilteredDepartmentList([...departmentList]);
      setExpandedDepts([]);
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

    // 搜索时展开所有部门
    const getAllDepartmentIds = (departments: DepartmentItem[]): string[] => {
      let ids: string[] = [];
      departments.forEach((dept) => {
        ids.push(dept.value);
        if (dept.children?.length) {
          ids = [...ids, ...getAllDepartmentIds(dept.children)];
        }
      });
      return ids;
    };

    const allDeptIds = getAllDepartmentIds(filtered);
    setExpandedDepts(allDeptIds);
  };

  // 处理部门展开/收起
  const toggleDepartment = (deptValue: string) => {
    setExpandedDepts((prev) =>
      prev.includes(deptValue) ? prev.filter((v) => v !== deptValue) : [...prev, deptValue]
    );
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

  // 处理确认
  const handleConfirm = () => {
    onChange?.(selectedUsers);
    setVisible(false);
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
    <div>
      <div onClick={() => setVisible(true)}>
        {selectedUsers.length > 0 ? (
          <div className={styles.selectedUsers}>已选择 {selectedUsers.length} 人</div>
        ) : (
          <div className={styles.placeholder}>请选择</div>
        )}
      </div>

      <Popup
        visible={visible}
        onMaskClick={() => setVisible(false)}
        bodyStyle={{
          borderTopLeftRadius: '8px',
          borderTopRightRadius: '8px',
          maxHeight: '95vh',
          height: '95vh'
        }}
      >
        <div className={styles.container}>
          <div className={styles.header}>
            <CloseOutline
              className={styles.closeIcon}
              onClick={() => setVisible(false)}
            />
            <span className={styles.title}>选择人员</span>
            <div className={styles.placeholder} />
          </div>

          <div className={styles.searchWrapper}>
            <SearchBar
              placeholder='请输入姓名搜索'
              value={searchValue}
              onChange={handleSearch}
            />
          </div>

          <List className={styles.staffList}>
            {filteredDepartmentList.map((department) => renderDepartmentUsers(department))}
          </List>

          <div className={styles.footer}>
            <Button
              block
              color='primary'
              onClick={handleConfirm}
            >
              确定({selectedUsers.length})
            </Button>
          </div>
        </div>
      </Popup>
    </div>
  );
}

// 显式添加 propTypes
ChangeUser.propTypes = {
  value: PropTypes.array,
  onChange: PropTypes.func
};

export default ChangeUser;
