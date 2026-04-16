import { http, uploadHttp } from '@/common/api/api';
import url from '@/common/api/url';
import { basicAuthInfo, basicFileAuthInfo, globalSessionId } from '@/common/api/auth';

export async function upload(
  fileId: string,
  fileName: string,
  boId: string,
  orderIndex: string,
  boName: string,
  file: File,
  boItemName: string
): Promise<string | null> {
  const formData = new FormData();
  formData.append('file', file);
  try {
    return await uploadHttp(
      url.file.upload(
        globalSessionId,
        {
          fileId,
          boId,
          boName,
          fileName,
          orderIndex
        },
        boItemName
      ),
      formData,
      basicFileAuthInfo
    );
  } catch (e) {
    return null;
  }
}

export async function deleteFile(fileId: string): Promise<void | null> {
  await http.post(url.file.delete(globalSessionId, fileId), {}, basicAuthInfo);
}

export function getDownloadFileUrl(boId: string, fileName: string, boItemName: string): string {
  return url.file.downloadUrl(globalSessionId, boId, fileName, boItemName);
}

export function getViewUrl(boId: string, fileName: string, boItemName: string): string {
  return url.file.viewUrl(globalSessionId, boId, fileName, boItemName);
}

export function downloadExcel(path: string): string {
  return url.file.downloadExcelUrl(path);
}
