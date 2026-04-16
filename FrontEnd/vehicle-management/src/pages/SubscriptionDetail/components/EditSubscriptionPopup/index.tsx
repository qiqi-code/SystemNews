import { useState, useEffect } from 'react';
import { globalBOName } from '@/common/api/auth';
// import { useLoaderData } from 'react-router';
import { Popup, Input, Button, Toast, TextArea } from 'antd-mobile';
import { CloseOutline } from 'antd-mobile-icons';
import styles from './index.module.scss';
import ImageUpload from '@/components/ImageUpload/Index';
import { FileInfo } from '@/common/api/types/file';
import { subscriptionApi } from '@/common/api/request/subscription';
import GroupSelect from '@/pages/components/GroupSelect';
// import { baseURL } from '@/common/api/base.ts';
interface EditSubscriptionPopupProps {
  visible: boolean;
  onClose: () => void;
  onSuccess: () => void;
  detail: {
    id: string;
    name: string;
    content: string;
    icon?: string;
    files?: any;
    groupList?: { id: string; name: string }[];
  };
}

interface FileItem extends FileInfo {
  id: string;
  url: string;
}

function EditSubscriptionPopup({
  visible,
  onClose,
  onSuccess,
  detail
}: EditSubscriptionPopupProps) {
  const [name, setName] = useState('');
  const [content, setContent] = useState('');
  const [files, setFiles] = useState<FileItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [selectedGroups, setSelectedGroups] = useState<{ id: string; name: string }[]>([]);
  // const preId = useLoaderData() as string;

  useEffect(() => {
    if (visible) {
      setName(detail.name);
      setContent(detail.content);
      setFiles(detail.files || []);
      setSelectedGroups(detail.groupList || []);
    }
  }, [visible, detail]);

  const handleConfirm = async () => {
    if (!name.trim()) {
      Toast.show({
        content: '请输入标题'
      });
      return;
    }
    if (!content.trim()) {
      Toast.show({
        content: '请输入内容描述'
      });
      return;
    }
    if (files.length === 0) {
      Toast.show({
        content: '请上传图标'
      });
      return;
    }

    try {
      setLoading(true);
      await subscriptionApi.updateSubscriptionAccount({
        id: detail.id,
        name: name.trim(),
        detail: content.trim(),
        icon: files[0].id,
        groupIds: selectedGroups.map((group) => group.id)
      });

      Toast.show({
        icon: 'success',
        content: '更新成功'
      });

      handleClose();
      onSuccess();
    } catch {
      // 错误处理已经在 http 拦截器中完成
    } finally {
      setLoading(false);
    }
  };

  const handleClose = () => {
    onClose();
    setName('');
    setContent('');
    setFiles([]);
    setSelectedGroups([]);
  };
  // 处理图片变化
  const handleFilesChange = (newFiles: FileInfo[] | undefined) => {
    if (!newFiles) {
      setFiles([]);
      return;
    }

    const convertedFiles: FileItem[] = newFiles.map((file) => ({
      ...file,
      id: file.id || '',
      url: file.url || '',
      fileName: file.fileName,
      fileSize: file.fileSize
    }));

    setFiles(convertedFiles);
  };
  console.log(selectedGroups);
  return (
    <Popup
      visible={visible}
      onMaskClick={handleClose}
      bodyStyle={{
        borderTopLeftRadius: '8px',
        borderTopRightRadius: '8px',
        maxHeight: '80vh'
      }}
    >
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.placeholder} />
          <span className={styles.title}>编辑订阅号</span>
          <CloseOutline
            className={styles.closeIcon}
            onClick={handleClose}
          />
        </div>

        <div className={styles.content}>
          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>标题
            </div>
            <Input
              placeholder='请输入标题'
              value={name}
              onChange={setName}
              maxLength={50}
            />
          </div>

          <div className={styles.formItem}>
            <div className={styles.label}>
              分组
              {/* <span className={styles.required}>*</span>*/}
            </div>
            <GroupSelect
              value={selectedGroups}
              onChange={setSelectedGroups}
            />
          </div>

          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>内容描述
            </div>
            <TextArea
              placeholder='请输入内容描述'
              value={content}
              onChange={setContent}
              maxLength={500}
              showCount
              rows={4}
            />
          </div>

          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>图标
            </div>
            <ImageUpload
              boId={detail.id}
              boName={globalBOName.vehicle}
              files={files}
              maxCount={1}
              onChange={handleFilesChange}
              boItemName='FILES'
            />
          </div>
        </div>

        <div className={styles.footer}>
          <Button
            block
            color='primary'
            className={styles.confirmBtn}
            onClick={handleConfirm}
            loading={loading}
          >
            确定
          </Button>
        </div>
      </div>
    </Popup>
  );
}

export default EditSubscriptionPopup;
