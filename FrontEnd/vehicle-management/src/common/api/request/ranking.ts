import request from '../api';
import URL from '../url';
import { http } from '../api';
import url from '../url';

import { basicAuthInfo, globalSessionId } from '../auth';

// 排名数据类型
export interface RankingItem {
  name: string;
  score: number;
}

// 获取排名数据
// export const getRankingData = () => {
//   return request<RankingItem[]>({
//     url: URL.ranking.getRankingData(globalSessionId),
//     method: 'get'
//   });
// };

export const rankingApi ={
  getRankingData: () =>
      http.get<RankingItem>(url.ranking.getRankingData(globalSessionId), {}, basicAuthInfo)
};