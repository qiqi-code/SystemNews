import React, { useState, useEffect } from 'react';
import { Tabs, Loading } from 'antd-mobile';

import styles from './RankingPage.module.scss';



// 导入奖杯图片
import first from '../assets/img/rankingPage/first.png';
import second from '../assets/img/rankingPage/second.png';
import third from '../assets/img/rankingPage/third.png';

// 导入 API
import { rankingApi } from '../common/api/request/ranking';

// 排名数据类型
interface RankingItem {
  name: string;
  score: number;
}

const RankingPage: React.FC = () => {
  const [selectedTab, setSelectedTab] = useState('department');
  const [selectedDate, setSelectedDate] = useState('2026年3月');
  const [bottomTab, setBottomTab] = useState('metrics');
  const [departmentData, setDepartmentData] = useState<RankingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const handleDateChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    setSelectedDate(e.target.value);
  };


  // 加载排名数据
  const loadRankingData = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await rankingApi.getRankingData();
      setDepartmentData(data);
    } catch (err) {
      setError('Failed to load ranking data');
      console.error('Error loading ranking data:', err);
    } finally {
      setLoading(false);
    }
  };

  // 组件挂载时加载数据
  useEffect(() => {
    loadRankingData();
  }, []);

  return (
    <div className={styles.rankingPage}>
      {/* 顶部导航栏 */}
      <div className={styles.headerBar}>
        {/* <div className={styles.backButton}>
          <ArrowLeft color="white" />
        </div> */}
        <h1>中航机载仪表盘</h1>
        <div className={styles.placeholder}></div>
      </div>
      
      {/* 页面主体 */}
      <div className={styles.content}>
        <div className={styles.titleSection}>
          <h2>经营指标</h2>
          <div className={styles.dateContainer}>
            <span>{selectedDate}</span>
            <select value={selectedDate} onChange={handleDateChange} className={styles.dateSelect}>
              <option value="2026年3月">2026年3月</option>
              <option value="2026年2月">2026年2月</option>
              <option value="2026年1月">2026年1月</option>
            </select>
          </div>
        </div>
        
        <Tabs activeKey={selectedTab} onChange={setSelectedTab} className={styles.tabs}>
          <Tabs.Tab title="事业部排名" key="department">
            <div className={styles.rankingList}>
              {loading ? (
                <div className={styles.loadingContainer}>
                  <Loading size="large" />
                  <p>Loading ranking data...</p>
                </div>
              ) : error ? (
                <div className={styles.errorContainer}>
                  <p>{error}</p>
                  <button onClick={loadRankingData} className={styles.retryButton}>
                    Retry
                  </button>
                </div>
              ) : (
                <>
                  {/* 前三名阶梯显示 */}
                  <div className={styles.topThree}>
                    {departmentData.length >= 3 ? [1, 0, 2].map((originalIndex) => {
                      const item = departmentData[originalIndex];
                      return (
                        <div key={originalIndex} className={styles[`rank${originalIndex + 1}`]}>
                          <div className={styles.crown}>
                            {originalIndex === 0 && <img src={first} alt="第一名" className={styles.crownImage} />}
                            {originalIndex === 1 && <img src={second} alt="第二名" className={styles.crownImage} />}
                            {originalIndex === 2 && <img src={third} alt="第三名" className={styles.crownImage} />}
                          </div>
                          <h5>{item.name}</h5>
                          <p>{item.score}</p>
                        </div>
                      );
                    }) : (
                      <div className={styles.emptyContent}>No ranking data available</div>
                    )}
                  </div>
                  
                  {/* 排名表头 */}
                  <div className={styles.rankHeader}>
                    <span>名次</span>
                    <span>事业部名称</span>
                    <span>XX月评分</span>
                  </div>
                  
                  {/* 剩余名次列表显示 */}
                  {departmentData.length > 3 ? (
                    <ul className={styles.remainingRanks}>
                      {departmentData.slice(3).map((item, index) => (
                        <li key={index}>
                          <span className={styles.rankNumber}>{index + 4}</span>
                          <span className={styles.rankName}>{item.name}</span>
                          <span className={styles.rankScore}>{item.score}</span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <div className={styles.emptyContent}>No more ranking data available</div>
                  )}
                </>
              )}
            </div>
          </Tabs.Tab>
          <Tabs.Tab title="成员单位排名" key="unit">
            {/* 成员单位排名内容 */}
            <div className={styles.emptyContent}>成员单位排名内容</div>
          </Tabs.Tab>
        </Tabs>
      </div>
      
      {/* 底部导航栏 */}
      <div className={styles.footer}>
        <Tabs activeKey={bottomTab} onChange={setBottomTab} className={styles.bottomTabs}>
          <Tabs.Tab title="经营指标" key="metrics" />
          <Tabs.Tab title="提质增效" key="efficiency" />
        </Tabs>
      </div>
    </div>
  );
};

export default RankingPage;