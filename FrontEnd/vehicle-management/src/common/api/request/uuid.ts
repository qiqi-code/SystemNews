import { http } from '../api';
import { basicAuthInfo, globalSessionId } from '../auth';
import url from '../url';

export interface UuidResponse {
  uuid: string;
}

export const uuidApi = {
  // 获取 UUID
  getUuid: () => http.get<string>(url.uuid.uuid(globalSessionId), {}, basicAuthInfo)
};

// 导出 uuid 函数
export async function uuid(): Promise<string | null> {
  try {
    const response = await uuidApi.getUuid();
    return response || '';
  } catch (error) {
    console.error('获取 UUID 失败:', error);
    return null;
  }
}
