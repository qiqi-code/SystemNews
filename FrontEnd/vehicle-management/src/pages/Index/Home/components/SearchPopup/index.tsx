import { useState, useEffect } from 'react';
import { Popup, Button, DatePicker, Space, Picker, Input } from 'antd-mobile';
import { CloseOutline } from 'antd-mobile-icons';
import dayjs from 'dayjs';
import styles from './index.module.scss';
import { adminApi } from '@/common/api/request/admin';

interface SearchPopupProps {
  visible: boolean;
  onClose: () => void;
  onConfirm: (data: SearchFormData) => void;
}

interface SearchFormData {
  keyword: string;
  publishTime: string;
  publisher: string[];
}

function SearchPopup({ visible, onClose, onConfirm }: SearchPopupProps) {
  const [keyword, setKeyword] = useState('');
  const [publishTime, setPublishTime] = useState('');
  const [showDatePicker, setShowDatePicker] = useState(false);
  const [showPublisherPicker, setShowPublisherPicker] = useState(false);
  const [publisher, setPublisher] = useState('');
  const [publisherOptions, setPublisherOptions] = useState<{ label: string; value: string }[]>([]);

  const fetchPublishers = async () => {
    try {
      const result = await adminApi.queryManager();
      const options = result.map((item) => ({
        label: item.managerName,
        value: item.manager
      }));
      setPublisherOptions(options);
    } catch (error) {
      console.error('获取发布人列表失败:', error);
    }
  };

  useEffect(() => {
    if (visible) {
      fetchPublishers();
    }
  }, [visible]);

  const handleConfirm = () => {
    onConfirm({
      keyword,
      publishTime,
      publisher: publisher ? [publisher] : []
    });
    onClose();
  };

  const handleReset = () => {
    setKeyword('');
    setPublishTime('');
    setPublisher('');
  };

  return (
    <>
      <Popup
        visible={visible}
        onMaskClick={onClose}
        position='bottom'
        bodyStyle={{
          borderTopLeftRadius: '8px',
          borderTopRightRadius: '8px',
          minHeight: '85vh',
          padding: '0'
        }}
      >
        <div className={styles.container}>
          <div className={styles.header}>
            <CloseOutline
              className={styles.closeIcon}
              onClick={onClose}
            />
            <span className={styles.title}>高级查询</span>
            <div className={styles.placeholder}></div>
          </div>

          <div className={styles.content}>
            <div className={styles.formItem}>
              <div className={styles.label}>关键词</div>
              <Input
                placeholder='请输入关键词'
                value={keyword}
                onChange={setKeyword}
                className={styles.input}
              />
            </div>

            <div className={styles.formItem}>
              <div className={styles.label}>发布时间</div>
              <div
                className={styles.dateInput}
                onClick={() => setShowDatePicker(true)}
              >
                {publishTime || '请选择发布时间'}
              </div>
            </div>

            <div className={styles.formItem}>
              <div className={styles.label}>发布人</div>
              <div
                className={styles.pickerInput}
                onClick={() => setShowPublisherPicker(true)}
              >
                {publisher
                  ? publisherOptions.find((item) => item.value === publisher)?.label
                  : '请选择发布人'}
              </div>
            </div>
          </div>

          <div className={styles.footer}>
            <Space
              justify='center'
              block
            >
              <Button
                className={styles.resetBtn}
                onClick={handleReset}
              >
                重置
              </Button>
              <Button
                color='primary'
                onClick={handleConfirm}
              >
                确定
              </Button>
            </Space>
          </div>
        </div>
      </Popup>

      <DatePicker
        visible={showDatePicker}
        onClose={() => setShowDatePicker(false)}
        precision='day'
        onConfirm={(val) => {
          const formattedDate = dayjs(val).format('YYYY-MM-DD');
          setPublishTime(formattedDate);
          setShowDatePicker(false);
        }}
      />

      <Picker
        visible={showPublisherPicker}
        onClose={() => setShowPublisherPicker(false)}
        columns={[publisherOptions]}
        onConfirm={(val) => {
          setPublisher(val[0] as string);
          setShowPublisherPicker(false);
        }}
      />
    </>
  );
}

export default SearchPopup;