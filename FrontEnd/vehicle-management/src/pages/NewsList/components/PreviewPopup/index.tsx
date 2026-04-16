import { Popup } from 'antd-mobile';
import styles from './index.module.scss';
import { getViewUrl } from '@/common/api/request/file.ts';
import { globalBOName } from '@/common/api/auth';
import FileUpload from '@/components/FileUpload/Index';
interface PreviewPopupProps {
  visible: boolean;
  onClose: () => void;
  data: {
    id: string;
    title: string;
    publisherName: string;
    publishTime: string;
    publishDepName: string;
    pageViews: number;
    files: any;
    content: string;
    fileName: string;
    image?: string;
    introduction: string;
    createDate: string;
  };
}

function PreviewPopup({ visible, onClose, data }: PreviewPopupProps) {
  return (
    <Popup
      visible={visible}
      onMaskClick={onClose}
      position='right'
      bodyStyle={{ width: '100vw' }}
    >
      <div className={styles.container}>
        <div className={styles.header}>
          <span
            className={styles.backBtn}
            onClick={onClose}
          >
            退出预览
          </span>
        </div>

        <div className={styles.content}>
          <h1 className={styles.title}>{data.title}</h1>
          <div className={styles.introduction}>{data.introduction}</div>
          <div className={styles.info}>
            <span>{data.publishDepName}</span>
            <span>{data.publisherName}</span>
            <span>{data.publishTime || data.createDate}</span>
            <span>浏览量 {data.pageViews}</span>
          </div>
          <div className={styles.image}>
            <img
              src={getViewUrl(data.id || '', data.fileName || '', 'IMAGE')}
              alt={''}
            />
          </div>
          <div className={styles.body}>
            <p>{data.content}</p>
          </div>

          <div className={styles.attachments}>
            {data.files && data.files.length > 0 && (
              <div className={styles.attachments}>
                <FileUpload
                  boId={data.id}
                  boName={globalBOName.news}
                  files={data.files}
                  maxCount={9}
                  readonly
                  boItemName='FILES'
                />
              </div>
            )}
          </div>
        </div>
      </div>
    </Popup>
  );
}

export default PreviewPopup;
