import styles from './Index.module.scss';
import { useCallback, useEffect, useRef, useState } from 'react';
import { deleteFile, getViewUrl, upload } from '@/common/api/request/file.ts';
import { IoMdAddCircleOutline } from 'react-icons/io';
import { FaFilePdf } from 'react-icons/fa';
import { RiDeleteBin6Fill } from 'react-icons/ri';
import { Toast, Modal, Button } from 'antd-mobile';
import { FileInfo } from '@/common/api/types/file.ts';
import { getStrByFileSize } from '@/components/utils.ts';
import { baseURL } from '@/common/api/base.ts';
import { uuid } from '@/common/api/request/uuid.ts';
import PDFObject from 'pdfobject';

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
  const [files, setFiles] = useState<FileInfo[]>(() => []);
  const deleteFileCallRemote = propDeleteFileCallRemote ?? false;
  const [previewFile, setPreviewFile] = useState<FileInfo | null>(null);
  const [showPreview, setShowPreview] = useState(false);
  const pdfContainerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!propFiles) return;
    const mapFiles = propFiles.slice(0, maxCount.current);
    setFiles(
      mapFiles.map((file) => {
        return {
          id: file.id || '',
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
          content: `最多上传${maxCount.current}个附件`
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
        boItemName || ''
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
          url: baseURL + url.replace('./df', 'portal/r/df')
        }
      ];
      setFiles(fileArr);
      onChange && onChange(fileArr);
    },
    [boId, boName, files, onChange]
  );

  const doRemove = useCallback(
    async (fileId: string) => {
      deleteFileCallRemote && (await deleteFile(fileId));
      const fileArr = files.filter((file) => file.id !== fileId);
      setFiles(fileArr);
      onChange && onChange(fileArr);
    },
    [files, onChange]
  );

  const fileInputRef = useRef<HTMLInputElement>(null);

  // 处理 PDF 预览
  const handlePDFPreview = useCallback((url: string) => {
    if (pdfContainerRef.current) {
      PDFObject.embed(url, pdfContainerRef.current, {
        height: '80vh',
        fallbackLink:
          '<p>您的浏览器不支持预览 PDF，<a href="[url]" target="_blank">点击下载</a></p>'
      });
    }
  }, []);

  // 获取文件类型
  const getFileType = (fileName: string) => {
    const ext = fileName.split('.').pop()?.toLowerCase() || '';
    if (['jpg', 'jpeg', 'png', 'gif'].includes(ext)) return 'image';
    if (ext === 'pdf') return 'pdf';
    return 'other';
  };

  // 检测是否是移动设备
  const isMobile = useCallback(() => {
    return /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(
      navigator.userAgent
    );
  }, []);

  // 处理预览
  // 处理预览
  const handlePreview = (file: FileInfo) => {
    const fileType = getFileType(file.fileName || '');

    // 如果是移动设备
    if (isMobile()) {
      // 图片直接预览，其他类型直接下载
      if (fileType === 'image') {
        setPreviewFile(file);
        setShowPreview(true);
      } else {
        // 移动端直接打开新窗口
        window.open(file.url, '_blank');
      }
      return;
    }

    // PC端使用Modal预览
    setPreviewFile(file);
    setShowPreview(true);

    if (fileType === 'pdf') {
      setTimeout(() => {
        handlePDFPreview(file.url || '');
      }, 100);
    }
  };

  // 渲染预览内容
  const renderPreviewContent = (file: FileInfo) => {
    const fileType = getFileType(file.fileName || '');

    switch (fileType) {
      case 'image':
        return (
          <img
            src={file.url}
            alt={file.fileName}
            style={{ maxWidth: '100%', maxHeight: '80vh' }}
          />
        );
      case 'pdf':
        // 移动端显示下载按钮
        if (isMobile()) {
          return (
            <div className={styles.noPreview}>
              <p>移动端暂不支持 PDF 预览</p>
              <Button
                color='primary'
                onClick={() => {
                  window.open(file.url, '_blank');
                  return undefined; // 确保返回 void
                }}
              >
                在新窗口打开
              </Button>
            </div>
          );
        }
        // PC端使用PDFObject
        return (
          <div
            ref={pdfContainerRef}
            style={{ width: '100%', height: '80vh' }}
          />
        );
      default:
        return (
          <div className={styles.noPreview}>
            <p>该文件类型暂不支持预览</p>
            <Button
              color='primary'
              onClick={() => {
                window.open(file.url, '_blank');
                return undefined; // 确保返回 void
              }}
            >
              在新窗口打开
            </Button>
          </div>
        );
    }
  };



  return (
    <div className={styles.fileWrapper}>
      <div className={styles.fileHead}>
        {!readonly && (
          <div
            className={styles.fileHeadUpload}
            onClick={() => {
              fileInputRef.current?.click();
            }}
          >
            <IoMdAddCircleOutline />
            <input
              ref={fileInputRef}
              type='file'
              style={{ display: 'none' }}
              // 不允许exe等可执行文件上传
              accept='image/*,.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt'
              onChange={(e) => {
                const file = e.target.files?.[0];
                if (!file) {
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
        )}
      </div>
      <div className={styles.fileList}>
        {files.map((file) => {
          return (
            <div
              className={styles.fileItem}
              key={file.id}
            >
              <div className={styles.fileItemIcon}>
                <FaFilePdf />
              </div>
              <div
                className={styles.fileItemInfo}
                onClick={() => handlePreview(file)}
              >
                <div className={styles.fileItemName}>{file.fileName || ''}</div>
                <div className={styles.fileItemSize}>{getStrByFileSize(file.fileSize || '')}</div>
              </div>
              {!readonly && (
                <div
                  className={styles.fileItemRemove}
                  onClick={() => {
                    if (!file.id) return;
                    doRemove(file.id).then();
                  }}
                >
                  <RiDeleteBin6Fill />
                </div>
              )}
            </div>
          );
        })}
      </div>

      <Modal
        visible={showPreview}
        content={previewFile && renderPreviewContent(previewFile)}
        closeOnMaskClick
        onClose={() => {
          setShowPreview(false);
          setPreviewFile(null);
        }}
        bodyStyle={{
          height: '90vh',
          width: '90vw',
          maxWidth: '1200px',
          overflow: 'hidden'
        }}
        bodyClassName={styles.previewModal}
      />
    </div>
  );
};
export default Index;
