import { useState, useEffect } from 'react';
import { NavBar, SearchBar, DatePicker } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import styles from './Index.module.scss';
import { subscriptionApi, type QueryStatByPageParams } from '@/common/api/request/subscription';
import { useRequest } from 'ahooks';
import { CalendarOutline } from 'antd-mobile-icons';
import dayjs from 'dayjs';

function SubscriptionManagement() {
  const navigate = useNavigate();
  const [searchValue, setSearchValue] = useState('');
  const [dateVisible, setDateVisible] = useState(false);
  const [selectedDate, setSelectedDate] = useState<Date>();
  const [groupList, setGroupList] = useState<QueryStatByPageParams[]>([]);

  const { run } = useRequest(
    async () => {
      const statDate = selectedDate ? dayjs(selectedDate).format('YYYY-MM') : undefined;
      const response = await subscriptionApi.queryStatByPage({
        search: searchValue,
        statDate
      });
      setGroupList(response);
      return response;
    },
    {
      manual: true,
      debounceWait: 300
    }
  );

  // 监听日期变化
  useEffect(() => {
    run();
  }, [selectedDate]);

  // 处理搜索
  const handleSearch = (value: string) => {
    setSearchValue(value);
    run(); // 搜索时调用接口
  };

  // 处理日期选择
  const handleDateConfirm = (date: Date) => {
    setSelectedDate(date);
    setDateVisible(false);
  };

  return (
    <div className={styles.container}>
      <NavBar
        onBack={() => navigate(-1)}
        right={
          <div
            className={styles.dateSelect}
            onClick={() => setDateVisible(true)}
          >
            <CalendarOutline />
            <span>{selectedDate ? dayjs(selectedDate).format('YYYY年MM月') : '选择月份'}</span>
          </div>
        }
      >
        订阅号管理
      </NavBar>

      <div className={styles.filterBar}>
        <div className={styles.searchWrapper}>
          <SearchBar
            placeholder='搜索订阅号'
            value={searchValue}
            onChange={handleSearch}
          />
        </div>
      </div>

      <div className={styles.subscriptionList}>
        {groupList.map((item: QueryStatByPageParams) => (
          <div
            key={item.id}
            className={styles.subscriptionItem}
          >
            <div className={styles.name}>{item.name}</div>
            <div className={styles.stats}>
              <div className={styles.statItem}>
                <span className={styles.label}>订阅人数</span>
                <span className={`${styles.value} ${styles.highlight}`}>
                  {item.subscribeCount || 0}
                </span>
              </div>
              <div className={styles.statItem}>
                <span className={styles.label}>退订人数</span>
                <span className={styles.value}>{item.cancelSubscribeCount || 0}</span>
              </div>
            </div>
          </div>
        ))}
      </div>

      <DatePicker
        visible={dateVisible}
        onClose={() => setDateVisible(false)}
        precision='month'
        onConfirm={handleDateConfirm}
        max={new Date()}
      />
    </div>
  );
}

export default SubscriptionManagement;
