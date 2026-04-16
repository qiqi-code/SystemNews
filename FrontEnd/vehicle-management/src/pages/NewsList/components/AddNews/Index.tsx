import { useState, useEffect } from 'react';
import { NavBar, Form, Input, Button, Toast, TextArea } from 'antd-mobile';
import { useNavigate, useLocation } from 'react-router-dom';
import styles from './Index.module.scss';
import PreviewPopup from '../PreviewPopup';
import FileUpload from '@/components/FileUpload/Index.tsx';
import ChangeUser from '@/pages/components/ChangeUser';
import Subscription from '@/pages/components/Subscription';
import { userInfo } from '@/common/api/request/userInfo.ts';
import { useMount, useRequest } from 'ahooks';
import { UserInfoResponse } from '@/common/api/types/userInfo.ts';
import ImageUpload from '@/components/ImageUpload/Index';
import { useLoaderData } from 'react-router';
import { FileInfo } from '@/common/api/types/file';
import { globalBOName } from '@/common/api/auth';
import { newsApi } from '@/common/api/request/news';
import { globalUserId, globalDeptId, globalUserName, globalDeptName } from '@/common/api/auth';

function AddNews() {
  const navigate = useNavigate();
  const location = useLocation();
  const [files, setFiles] = useState<FileInfo[]>([]);
  const [imagefiles, setImageFiles] = useState<FileInfo[]>([]);
  const [showPreview, setShowPreview] = useState(false);
  const [formData, setFormData] = useState<any>({});
  const [form] = Form.useForm();
  const preId = useLoaderData() as string;
  const fromPath = location.state?.from || '/news-list';
  const [userInfoData, setUserInfoData] = useState<UserInfoResponse>({
    userName: '',
    orgName: '',
    userNo: '',
    departments: [],
    userDepartments: [],
    mobile: '',
    userInfo: '',
    userPhoto: ''
  });
  const { run } = useRequest(userInfo, {
    manual: true,
    onSuccess: (res) => {
      if (!res) return;
      setUserInfoData(res);
    }
  });
  const { type, editData } = location.state || {};
  const isEdit = type === 'edit';

  useMount(() => {
    run();
  });

  useEffect(() => {
    if (isEdit && editData) {
      form.setFieldsValue({
        title: editData.title,
        content: editData.content,
        introduction: editData.introduction,
        subscriptionId: editData.subscription.id,
        forcePush: editData.forcePushList,
        image: editData.images[0]?.id
      });
      setFiles(editData.files);

      setImageFiles(editData.images);
    }
  }, [editData]);

  const handleSubmit = async (isSend: boolean, isEdit: boolean) => {
    try {
      const values = await form.validateFields();

      // 处理 forcePush，如果为空则设为空字符串
      const forcePushValue = values.forcePush?.length
        ? values.forcePush.map((item: { id: string }) => item.id)
        : '';

      const submitData = {
        ...values,
        publisher: globalUserId,
        publishDep: globalDeptId,
        image: imagefiles[0]?.id,
        isSend,
        id: isEdit ? editData.id : preId,
        files: files.map((file) => file.id).join(','),
        forcePush: forcePushValue
      };
      console.log('submitData', submitData);
      if (isEdit) {
        await newsApi.updateNews(submitData);
      } else {
        await newsApi.addNews(submitData);
      }

      Toast.show({
        icon: 'success',
        content: isSend ? '发布成功' : '暂存成功'
      });
      navigate(fromPath);
    } catch (error) {
      // 表单验证错误不显示 Toast
      if ('errorFields' in (error as { errorFields?: unknown })) {
        return;
      }
      Toast.show({
        icon: 'fail',
        content: isSend ? '发布失败' : '暂存失败'
      });
    }
  };

  const handleFilesChange = (newFiles: FileInfo[] | undefined) => {
    setImageFiles(newFiles || []);
  };

  const handlePreview = () => {
    form
      .validateFields()
      .then((values) => {
        setFormData({
          ...values,
          publisherName: globalUserName,
          publishDepName: globalDeptName,
          image: imagefiles[0]?.id,
          fileName: imagefiles[0]?.fileName,
          id: isEdit && editData ? editData.id : preId,
          createDate: isEdit && editData ? editData.createDate : '',
          publishTime: isEdit && editData ? editData.publishTime : '',
          pageViews: isEdit && editData ? editData.pageViews : 0,
          files: isEdit && editData ? editData.files : files,
          // forcePush: values.forcePush
          //   ? values.forcePush.map((item: { id: string }) => item.id).join(',')
          //   : ''
          forcePush: values.forcePush
        });
        setShowPreview(true);
      })
      .catch(() => {
        Toast.show({
          content: '请填写必填项'
        });
      });
  };
  const handleSubscriptionChange = (value: string) => {
    console.log('value', value);
  };
  return (
    <div className={styles.container}>
      <NavBar
        onBack={() => navigate(fromPath)}
        right={
          <span
            className={styles.previewBtn}
            onClick={handlePreview}
          >
            预览
          </span>
        }
      >
        {isEdit ? '编辑快讯' : '新建快讯'}
      </NavBar>

      <Form
        form={form}
        layout='horizontal'
        className={styles.form}
        // onFinish={handleSubmit} //isEdit && editData ? onFinish :
        footer={
          <div className={styles.footer}>
            <Button
              className={styles.saveBtn}
              onClick={() => handleSubmit(false, isEdit && editData)}
            >
              暂存
            </Button>
            <Button
              color='primary'
              className={styles.publishBtn}
              onClick={() => handleSubmit(true, isEdit && editData)}
            >
              发布
            </Button>
          </div>
        }
      >
        <Form.Item
          label='发布部门'
          name='department'
          rules={[{ required: false, message: '请选择发布部门' }]}
        >
          {globalDeptName ? globalDeptName : '无部门信息'}
        </Form.Item>

        <Form.Item
          label='发布人'
          name='publisher'
          rules={[{ required: false, message: '请选择发布人' }]}
          dependencies={['department']}
        >
          {userInfoData.userName}
        </Form.Item>

        <Form.Item
          label='订阅号'
          name='subscriptionId'
          rules={[{ required: true, message: '请选择发布范围' }]}
          initialValue={editData?.subscription?.id}
        >
          <Subscription
            onChange={handleSubscriptionChange}
            value={editData?.subscription?.id}
          />
        </Form.Item>

        <Form.Item
          label='推送人员'
          name='forcePush'
          rules={[{ required: false, message: '请选择人员范围' }]}
          initialValue={editData?.forcePushList}
        >
          <ChangeUser value={editData?.forcePushList} />
        </Form.Item>

        <Form.Item
          label='快讯标题'
          name='title'
          rules={[{ required: true, message: '请输入快讯标题' }]}
        >
          <Input
            placeholder='请在此输入快讯标题'
            maxLength={50}
          />
        </Form.Item>

        <Form.Item
          label='封面图片'
          name='image'
          rules={[{ required: true, message: '请上传封面图片' }]}
        >
          <ImageUpload
            boId={isEdit && editData ? editData.id : preId}
            boName={globalBOName.news}
            files={imagefiles}
            maxCount={1}
            onChange={handleFilesChange}
            boItemName='IMAGE'
          />
        </Form.Item>
        <Form.Item
          label='快讯导语'
          name='introduction'
          rules={[{ required: true, message: '请输入快讯导语' }]}
        >
          <Input
            placeholder='请在此输入快讯导语'
            maxLength={50}
          />
        </Form.Item>
        <Form.Item
          label='正文'
          name='content'
          rules={[{ required: true, message: '请输入正文' }]}
        >
          <TextArea
            placeholder='请输入'
            rows={5}
            maxLength={8000}
            showCount
          />
        </Form.Item>
        <Form.Item
          label='附件'
          name='files'
        >
          <FileUpload
            boId={isEdit && editData ? editData.id : preId}
            boName={globalBOName.news}
            files={files}
            maxCount={9}
            boItemName='FILES'
            onChange={(files) => {
              setFiles(files || []);
            }}
          />
        </Form.Item>
      </Form>

      <PreviewPopup
        visible={showPreview}
        onClose={() => setShowPreview(false)}
        data={formData}
      />
    </div>
  );
}

export default AddNews;
