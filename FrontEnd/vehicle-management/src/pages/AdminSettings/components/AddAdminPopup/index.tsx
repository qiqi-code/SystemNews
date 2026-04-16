import { useState, useEffect } from 'react';
import { Popup, SearchBar, List, Checkbox, Button, Toast } from 'antd-mobile';
import { CloseOutline, DownOutline } from 'antd-mobile-icons';
import styles from './index.module.scss';
import { adminApi } from '@/common/api/request/admin';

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

interface AddAdminPopupProps {
  visible: boolean;
  onClose: () => void;
  onConfirm: (selectedIds: string[]) => void;
}

function AddAdminPopup({ visible, onClose, onConfirm }: AddAdminPopupProps) {
  const [searchValue, setSearchValue] = useState('');
  const [selectedIds, setSelectedIds] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [departmentList, setDepartmentList] = useState<DepartmentItem[]>([]);
  const [filteredDepartmentList, setFilteredDepartmentList] = useState<DepartmentItem[]>([]);
  const [expandedDepts, setExpandedDepts] = useState<string[]>([]);

  // 获取人员列表
  const fetchStaffList = async () => {
    try {
      setLoading(true);
      const result = await adminApi.userAll();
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

  // 递归获取所有部门ID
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

  // 处理搜索
  const handleSearch = (value: string) => {
    setSearchValue(value);

    // 当搜索内容为空时，重置为原始数据
    if (!value.trim()) {
      setFilteredDepartmentList([...departmentList]); // 使用展开运算符创建新数组
      setExpandedDepts([]); // 清空展开状态
      return;
    }

    // 递归搜索部门
    const filterDepartment = (dept: DepartmentItem): DepartmentItem | null => {
      // 过滤用户
      const filteredUsers = dept.userDropDowns.filter((user) =>
        user.name.toLowerCase().includes(value.toLowerCase())
      );

      // 递归过滤子部门
      const filteredChildren = dept.children
        .map((child) => filterDepartment(child))
        .filter((child): child is DepartmentItem => child !== null);

      // 如果没有匹配的用户且没有匹配的子部门，返回 null
      if (filteredUsers.length === 0 && filteredChildren.length === 0) {
        return null;
      }

      // 返回新的部门对象，包含过滤后的用户和子部门
      return {
        ...dept,
        userDropDowns: filteredUsers,
        children: filteredChildren
      };
    };

    // 过滤所有部门
    const filtered = departmentList
      .map((dept) => filterDepartment(dept))
      .filter((dept): dept is DepartmentItem => dept !== null);

    setFilteredDepartmentList(filtered);

    // 搜索时展开所有部门
    const allDeptIds = getAllDepartmentIds(filtered);
    setExpandedDepts(allDeptIds);
  };

  useEffect(() => {
    if (visible) {
      fetchStaffList();
    }
  }, [visible]);

  // 处理选择，使用 code 而不是 id
  const handleSelect = (user: UserDropDown) => {
    setSelectedIds((prev) => {
      if (prev.includes(user.code)) {
        return prev.filter((code) => code !== user.code);
      }
      return [...prev, user.code];
    });
  };

  // 处理确认
  const handleConfirm = () => {
    if (selectedIds.length === 0) {
      Toast.show({
        content: '请选择人员'
      });
      return;
    }

    onConfirm(selectedIds);
    // 确认后清空状态
    setSelectedIds([]);
    setSearchValue('');
    setFilteredDepartmentList([...departmentList]);
    setExpandedDepts([]);
  };

  // 处理关闭
  const handleClose = () => {
    setSearchValue('');
    setSelectedIds([]);
    setFilteredDepartmentList([...departmentList]); // 关闭时也重置为原始数据
    setExpandedDepts([]); // 清空展开状态
    onClose();
  };

  // 处理部门展开/收起
  const toggleDepartment = (deptValue: string) => {
    setExpandedDepts((prev) =>
      prev.includes(deptValue) ? prev.filter((v) => v !== deptValue) : [...prev, deptValue]
    );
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
    return allUsers.every((user) => selectedIds.includes(user.code));
  };

  // 检查部门是否部分选中
  const isDepartmentPartiallySelected = (department: DepartmentItem): boolean => {
    const allUsers = getAllUsersInDepartment(department);
    const hasSelected = allUsers.some((user) => selectedIds.includes(user.code));
    return hasSelected && !isDepartmentFullySelected(department);
  };

  // 处理部门选择
  const handleDepartmentSelect = (department: DepartmentItem) => {
    const allUsers = getAllUsersInDepartment(department);

    if (isDepartmentFullySelected(department)) {
      // 如果部门已全选，则取消选择所有用户
      setSelectedIds((prev) => prev.filter((code) => !allUsers.some((user) => user.code === code)));
    } else {
      // 如果部门未全选，则选择所有用户
      setSelectedIds((prev) => {
        const newSelected = [...prev];
        allUsers.forEach((user) => {
          if (!newSelected.includes(user.code)) {
            newSelected.push(user.code);
          }
        });
        return newSelected;
      });
    }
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
          <div
            className={styles.deptTitle}
            onClick={() => toggleDepartment(department.value)}
          >
            <DownOutline className={`${styles.arrow} ${isExpanded ? styles.expanded : ''}`} />
            <span>{department.label}</span>
          </div>
          <Checkbox
            className={styles.deptCheckbox}
            checked={isFullySelected}
            indeterminate={isPartiallySelected}
            onChange={() => handleDepartmentSelect(department)}
          />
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
                    checked={selectedIds.includes(user.code)}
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
        maxHeight: '95vh',
        height: '95vh'
      }}
    >
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.placeholder} />
          <span className={styles.title}>添加管理员</span>
          <CloseOutline
            className={styles.closeIcon}
            onClick={handleClose}
          />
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
            loading={loading}
          >
            确定({selectedIds.length})
          </Button>
        </div>
      </div>
    </Popup>
  );
}

export default AddAdminPopup;
