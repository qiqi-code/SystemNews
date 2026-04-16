import { useState } from 'react';
import { Picker } from 'antd-mobile';
import type { PickerValue } from 'antd-mobile/es/components/picker';
import styles from './index.module.scss';

interface DepartmentSelectProps {
  value?: string;
  onChange?: (value: string) => void;
}

const DepartmentSelect: React.FC<DepartmentSelectProps> = ({ value, onChange }) => {
  const [visible, setVisible] = useState(false);
  const [selectedValue, setSelectedValue] = useState<string>(value || '');

  // 模拟数据，实际应该从接口获取
  const departments = [
    [
      { label: '信息技术事业部', value: '1' },
      { label: '综合管理部', value: '2' },
      { label: '人力资源部', value: '3' }
    ]
  ];

  const handleConfirm = (val: PickerValue[]) => {
    const selected = val[0] as string;
    setSelectedValue(selected);
    onChange?.(selected);
    setVisible(false);
  };

  // 获取显示文本
  const getDisplayText = () => {
    const dept = departments[0].find(item => item.value === selectedValue);
    return dept?.label || '请选择';
  };

  return (
    <>
      <div
        className={styles.selector}
        onClick={() => setVisible(true)}
      >
        {getDisplayText()}
      </div>
      <Picker
        columns={departments}
        visible={visible}
        onClose={() => setVisible(false)}
        value={[selectedValue]}
        onConfirm={handleConfirm}
      />
    </>
  );
};

export default DepartmentSelect; 