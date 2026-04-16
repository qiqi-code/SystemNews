import styles from './Index.module.scss';
import { useCallback, useEffect, useRef, useState } from 'react';
import { deleteFile, getViewUrl, upload } from '@/common/api/request/file.ts';
import { IoMdAdd, IoMdClose } from 'react-icons/io';
import CanPreviewImage from '@/components/CanPreviewImage/Index.tsx';
import { Toast } from 'antd-mobile';
import { FileInfo } from '@/common/api/types/file.ts';
import { baseURL } from '@/common/api/base.ts';
import { uuid } from '@/common/api/request/uuid.ts';

export type FileUploadProps = {
  boId: string;
  boName?: string | undefined;
  files?: FileInfo[] | undefined;
  maxCount?: number | undefined;
  onChange?: (files: FileInfo[] | undefined) => void;
  readonly?: boolean;
  deleteFileCallRemote?: boolean;
  boItemName?: string;
};

const Index = ({
  boId,
  files: propFiles,
  boName,
  maxCount: propMaxCount,
  onChange,
  readonly,
  deleteFileCallRemote: propDeleteFileCallRemote,
  boItemName // 添加 boItemName 到解构参数列表
}: FileUploadProps) => {
  const maxCount = useRef(propMaxCount || 10);
  const [files, setFiles] = useState<FileInfo[]>([]);
  const deleteFileCallRemote = propDeleteFileCallRemote ?? false;

  useEffect(() => {
    if (!propFiles) return;
    const mapFiles = propFiles.slice(0, maxCount.current);
    console.log('mapFiles', boItemName);
    setFiles(
      mapFiles.map((file) => {
        return {
          id: file.id,
          fileName: file.fileName,
          fileSize: file.fileSize,
          orderIndex: file.orderIndex,
          url: getViewUrl(boId, file.fileName || '', boItemName || 'FILES')
        };
      })
    );
  }, [boId, propFiles, boItemName]);

  const doUpload = useCallback(
    async (file: File, index: number) => {
      if (files.length >= maxCount.current) {
        Toast.show({
          icon: 'fail',
          content: `最多上传${maxCount.current}个图片`
        });
        return;
      }
      // 创建uuid
      const uuidStr = await uuid();
      if (!uuidStr) return;
      const url = await upload(
        uuidStr,
        file.name,
        boId,
        `${index}`,
        boName || '',
        file,
        boItemName || '' // 使用 boItemName
      );
      if (!url) return;
      const orderIndex = files.length + 1;
      const fileArr = [
        ...files,
        {
          id: uuidStr,
          fileName: file.name,
          fileSize: `${file.size}`,
          orderIndex: orderIndex,
          url:
            baseURL +
            url.replace('./df', 'portal/r/df').replace('&attachment=true', '&attachment=false')
        }
      ];
      setFiles(fileArr);
      onChange && onChange(fileArr);
    },
    [boId, boName, files, onChange, boItemName] // 添加 boItemName 到依赖数组
  );

  const doRemove = useCallback(
    async (fileId: string) => {
      deleteFileCallRemote && fileId && (await deleteFile(fileId));
      const fileArr = files.filter((file) => file.id !== fileId);
      setFiles(fileArr);
      onChange && onChange(fileArr);
    },
    [deleteFileCallRemote, files, onChange]
  );

  const fileInputRef = useRef<HTMLInputElement>(null);

  return (
    <div className={styles.fileWrapper}>
      <div className={styles.fileList}>
        {files.map((file) => {
          return (
            <div
              className={styles.fileItem}
              key={file.id}
            >
              <CanPreviewImage
                src={file.url}
                fit={'cover'}
                style={{
                  width: '100%',
                  height: '100%',
                  borderRadius: '8px'
                }}
              />
              {!readonly && (
                <div
                  className={styles.fileItemRemove}
                  onClick={() => {
                    if (!file.id) return;
                    doRemove(file.id).then();
                  }}
                >
                  <IoMdClose />
                </div>
              )}
            </div>
          );
        })}
        {!readonly && files.length < maxCount.current && (
          <div className={styles.fileItem}>
            <div className={styles.fileItemUpload}>
              <div
                className={styles.fileItemUploadIcon}
                onClick={() => {
                  fileInputRef.current?.click();
                }}
              >
                <IoMdAdd />
              </div>
              <input
                ref={fileInputRef}
                type='file'
                style={{ display: 'none' }}
                accept={'image/jpeg,image/jpg,image/png'}
                onChange={(e) => {
                  const file = e.target.files?.[0];
                  if (!file) {
                    e.target.value = '';
                    return;
                  }
                  if (
                    !file.name.toLowerCase().endsWith('.jpeg') &&
                    !file.name.toLowerCase().endsWith('.jpg') &&
                    !file.name.toLowerCase().endsWith('.png')
                  ) {
                    Toast.show({
                      icon: 'fail',
                      content: '不允许上传该类型图片'
                    });
                    e.target.value = '';
                    return;
                  }

                  // 文件名过长
                  if (file.name.length <= 0) {
                    Toast.show({
                      icon: 'fail',
                      content: '文件名不合法'
                    });
                    e.target.value = '';
                    return;
                  }
                  if (file.name.length > 50) {
                    Toast.show({
                      icon: 'fail',
                      content: '文件名最多是50个字符'
                    });
                    e.target.value = '';
                    return;
                  }
                  // 如果文件名已经存在，不允许上传
                  if (files.some((item) => item.fileName === file.name)) {
                    Toast.show({
                      icon: 'fail',
                      content: '文件名已存在'
                    });
                    e.target.value = '';
                    return;
                  }
                  // 文件大小超过10M
                  if (file.size > 20 * 1024 * 1024) {
                    Toast.show({
                      icon: 'fail',
                      content: '文件大小超过20M'
                    });
                    e.target.value = '';
                    return;
                  }
                  doUpload(file, files.length);
                  e.target.value = '';
                }}
              />
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default Index;