import { useState, useEffect } from 'react';
import { globalBOName } from '@/common/api/auth';
// import { useLoaderData } from 'react-router';
import { Popup, Input, Button, Toast, TextArea } from 'antd-mobile';
import { CloseOutline } from 'antd-mobile-icons';
import styles from './index.module.scss';
import ImageUpload from '@/components/ImageUpload/Index';
import { FileInfo } from '@/common/api/types/file';
import { subscriptionApi } from '@/common/api/request/subscription';
import { uuid } from '@/common/api/request/uuid';
import GroupSelect from '@/pages/components/GroupSelect';

interface AddSubscriptionPopupProps {
  visible: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

function AddSubscriptionPopup({ visible, onClose, onSuccess }: AddSubscriptionPopupProps) {
  const [name, setName] = useState('');
  const [content, setContent] = useState('');
  const [files, setFiles] = useState<FileInfo[]>([]);
  const [loading, setLoading] = useState(false);
  const [preId, setPreId] = useState<string | null>(null); // 默认值为 null
  const [selectedGroups, setSelectedGroups] = useState<{ id: string; name: string }[]>([]);
  // const preId = useLoaderData() as string;

  useEffect(() => {
    async function fetchUuid() {
      const generatedId = await uuid();
      setPreId(generatedId);
    }

    if (visible) {
      fetchUuid();
    }
  }, [visible]);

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
      await subscriptionApi.createSubscriptionAccount({
        name: name.trim(),
        detail: content.trim(),
        icon: files[0].id,
        id: preId || undefined,
        groupIds: selectedGroups.map((group) => group.id)
      });

      Toast.show({
        icon: 'success',
        content: '创建成功'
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
    setFiles(newFiles || []);
  };
  return (
    <Popup
      visible={visible}
      onMaskClick={handleClose}
      position='bottom'
      bodyStyle={{
        height: '85vh',
        borderTopLeftRadius: '8px',
        borderTopRightRadius: '8px'
      }}
    >
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.placeholder}></div>
          <span className={styles.title}>新增订阅号</span>
          <CloseOutline
            className={styles.closeIcon}
            onClick={handleClose}
          />
        </div>

        <div className={styles.content}>
          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>
              <span>标题</span>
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
              {/* <span className={styles.required}>*</span> */}
              <span>分组</span>
            </div>
            <GroupSelect
              value={selectedGroups}
              onChange={setSelectedGroups}
            />
          </div>
          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>
              <span>内容描述</span>
            </div>
            <TextArea
              placeholder='请输入订阅号详细内容'
              value={content}
              onChange={setContent}
              rows={5}
              maxLength={500}
              showCount
            />
          </div>

          <div className={styles.formItem}>
            <div className={styles.label}>
              <span className={styles.required}>*</span>
              <span>图标</span>
            </div>
            <ImageUpload
              boId={preId || ''}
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
            onClick={handleConfirm}
            className={styles.confirmBtn}
            loading={loading}
          >
            确定
          </Button>
        </div>
      </div>
    </Popup>
  );
}

export default AddSubscriptionPopup;
