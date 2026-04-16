import { useState, useEffect } from 'react';
import { Picker, Toast } from 'antd-mobile';
import type { PickerValue, PickerColumnItem } from 'antd-mobile/es/components/picker';
import styles from './index.module.scss';
import { newsApi } from '@/common/api/request/news';
import PropTypes from 'prop-types'; // 导入 PropTypes
interface SubscriptionProps {
  value?: string;
  onChange?: (value: string) => void;
}

interface SubscriptionAccount {
  id: string;
  name: string;
  groupNames?: string;
}

const Subscription: React.FC<SubscriptionProps> = ({ value, onChange }) => {
  const [visible, setVisible] = useState(false);
  const [selectedValue, setSelectedValue] = useState<string>('');
  const [subscriptionOptions, setSubscriptionOptions] = useState<SubscriptionAccount[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchSubscriptionList();

    if (value) {
      setSelectedValue(value);
      // if (!subscriptionOptions.length) {
      // }
    }
  }, [value]);

  const fetchSubscriptionList = async () => {
    try {
      setLoading(true);
      const accounts = await newsApi.querySubscriptionAccountDropdown();
      setSubscriptionOptions([...accounts]);
    } catch (error) {
      console.error('获取订阅号列表失败:', error);
      Toast.show({ content: '获取订阅号列表失败', position: 'bottom' });
    } finally {
      setLoading(false);
    }
  };

  const handleConfirm = (val: PickerValue[]) => {
    const selected = val[0] as string;
    setSelectedValue(selected);
    onChange?.(selected);
    setVisible(false);
  };

  // 获取显示文本
  const getDisplayText = () => {
    const dept = subscriptionOptions.find((item) => item.id === selectedValue);
    return dept ? (
      <div className={styles.displayText}>
        <span className={styles.name}>{dept.name}</span>
        {dept.groupNames && <span className={styles.groups}>({dept.groupNames})</span>}
      </div>
    ) : (
      <div className={styles.displayText}>请选择</div>
    );
  };

  // 将 subscriptionOptions 转换为 PickerColumnItem[]
  const pickerColumns: PickerColumnItem[] = subscriptionOptions.map((option) => ({
    label: option.name,
    value: option.id
  }));
  return (
    <>
      <div
        className={styles.selector}
        onClick={() => setVisible(true)}
      >
        {getDisplayText()}
      </div>
      <Picker
        columns={[pickerColumns]}
        visible={visible}
        onClose={() => setVisible(false)}
        value={[selectedValue]}
        onConfirm={handleConfirm}
        loading={loading}
      />
    </>
  );
};
// 显式添加 propTypes
Subscription.propTypes = {
  value: PropTypes.string,
  onChange: PropTypes.func
};
export default Subscription;
