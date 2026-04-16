import { http } from '@/common/api/api.ts';
import url from '@/common/api/url.ts';
import { basicAuthInfo, globalSessionId } from '@/common/api/auth.ts';
import { UserInfoResponse } from '@/common/api/types/userInfo.ts';
// import { getCache, removeCache, setCache } from '@/common/api/request/cache.ts';
import { removeCache, setCache } from '@/common/api/request/cache.ts';
export async function userInfo(): Promise<UserInfoResponse | null> {
  const path = url.userInfo.userInfo(globalSessionId);
  try {
    // const cache = await getCache<UserInfoResponse>('UserInfo');
    // if (cache) {
    //   return cache;
    // }
    // // const data: UserInfoResponse = await http.get(path, basicAuthInfo);
    const data: UserInfoResponse = await http.get(path, {}, basicAuthInfo);
    await setCache('UserInfo', data);
    return data;
  } catch (e) {
    await removeCache('UserInfo');
    return null;
  }
}
