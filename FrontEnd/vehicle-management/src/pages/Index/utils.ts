import { isUndefinedOrNull } from '@/common/utils/rule.ts';

export const getStatusColor = (displayStatus: number | undefined) => {
  // 0 已取消 1 待审批 2 审批中 3 审批通过 4 审批驳回 5 待调度 6 待出车 7 出车中 8 出车完成 9 调终止度
  if (isUndefinedOrNull(displayStatus)) return '#999999';
  if (displayStatus === 0) return '#999999';
  if (displayStatus === 1) return '#722ED1';
  if (displayStatus === 2) return '#FF7D00';
  if (displayStatus === 3) return '#165DFF';
  if (displayStatus === 4) return '#F53F3F';
  if (displayStatus === 5) return '#722ED1';
  if (displayStatus === 6) return '#14C9C9';
  if (displayStatus === 7) return '#FF7D00';
  if (displayStatus === 8) return '#165DFF';
  if (displayStatus === 9) return '#999999';
  return '#165DFF';
};

export const getButtonColor = (status: number | undefined) => {
  // status 0:待出车 1:出车中 2:出车完成
  if (status === 0) return '#165DFF';
  if (status === 1) return '#00B42A';
  return 'transparent';
};
