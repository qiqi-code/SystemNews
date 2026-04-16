import { useState, useEffect } from 'react';
import { Popup, List, Button, Toast, Radio } from 'antd-mobile';
import styles from './index.module.scss';
import { newsApi } from '@/common/api/request/news';
import PropTypes from 'prop-types';

interface GroupSelectProps {
  value?: { id: string; name: string }[];
  onChange?: (value: { id: string; name: string }[]) => void;
  multiple?: boolean;
}

const GroupSelect: React.FC<GroupSelectProps> = ({ value = [], onChange, multiple = true }) => {
  const [visible, setVisible] = useState(false);
  const [selectedValue, setSelectedValue] = useState<string[]>(value.map((v) => v.id));
  const [groupOptions, setGroupOptions] = useState<{ id: string; name: string }[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (value) {
      setSelectedValue(value.map((v) => v.id));
    }
  }, [value]);

  const fetchGroupList = async () => {
    try {
      setLoading(true);
      const accounts = await newsApi.querySubscriptionGroupDropdown();
      setGroupOptions(accounts);
    } catch (error) {
      console.error('获取订阅分组列表失败:', error);
      Toast.show({ content: '获取订阅分组列表失败', position: 'bottom' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (visible && !groupOptions.length) {
      fetchGroupList();
    }
  }, [visible]);

  const handleSelect = (id: string) => {
    if (!multiple) {
      setSelectedValue([id]);
      const selected = groupOptions.find((item) => item.id === id);
      if (selected) {
        onChange?.([selected]);
        setVisible(false);
      }
    } else {
      setSelectedValue((prev) => {
        const newValue = prev.includes(id) ? prev.filter((v) => v !== id) : [...prev, id];
        return newValue;
      });
    }
  };

  return (
    <>
      <div
        className={styles.input}
        onClick={() => setVisible(true)}
      >
        <div className={styles.selectedText}>
          {value?.length ? value.map((item) => item.name).join('、') : '请选择'}
        </div>
      </div>
      <Popup
        visible={visible}
        onMaskClick={() => setVisible(false)}
        bodyStyle={{
          height: '70vh',
          borderTopLeftRadius: '8px',
          borderTopRightRadius: '8px'
        }}
      >
        <div className={styles.popupContainer}>
          <div className={styles.popupHeader}>
            <div className={styles.title}>选择分组</div>
            {multiple && (
              <Button
                color='primary'
                fill='none'
                onClick={() => {
                  const selected = selectedValue
                    .map((id) => groupOptions.find((item) => item.id === id))
                    .filter((item): item is { id: string; name: string } => item !== null);
                  onChange?.(selected);
                  setVisible(false);
                }}
              >
                确定
              </Button>
            )}
          </div>
          <div className={styles.popupContent}>
            {loading ? (
              <div className={styles.loading}>加载中...</div>
            ) : (
              <List className={styles.list}>
                {groupOptions.map((option) => (
                  <List.Item
                    key={option.id}
                    onClick={() => handleSelect(option.id)}
                    arrow={false}
                  >
                    <Radio
                      checked={selectedValue.includes(option.id)}
                      style={{
                        '--icon-size': '18px',
                        '--font-size': '14px',
                        '--gap': '6px',
                        marginRight: '6px'
                      }}
                    />
                    {option.name}
                  </List.Item>
                ))}
              </List>
            )}
          </div>
        </div>
      </Popup>
    </>
  );
};

GroupSelect.propTypes = {
  value: PropTypes.array,
  onChange: PropTypes.func,
  multiple: PropTypes.bool
};

export default GroupSelect;
