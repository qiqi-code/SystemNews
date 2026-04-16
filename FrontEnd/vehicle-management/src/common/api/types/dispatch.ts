import { PageCommand, PageResponse } from '@/common/api/types/common.ts';

export type QueryDispatchCommand = PageCommand;
export type QueryDispatchRecordCommand = PageCommand & {
  startTime?: string | undefined;
  endTime?: string | undefined;
  search: string | undefined;
};

export type QueryDispatchItemResponse = {
  applyDepartment: string | undefined;
  applyNo: string | undefined;
  applyTime: number | undefined;
  applyUser: string | undefined;
  applyUserName: string | undefined;
  approvalStatus: number | undefined;
  approvalStatusStr: string | undefined;
  department: string | undefined;
  departureLocation: string | undefined;
  destination: string | undefined;
  id: string | undefined;
  passenger: string | undefined;
  reason: string | undefined;
  vehicle: string | undefined;
  vehicleUsageTime: number | undefined;
  dispatchStatus: number | undefined;
  dispatchStatusStr: string | undefined;
  displayStatus: number | undefined;
  displayStatusStr: string | undefined;
};
export type QueryDispatchResponse = PageResponse & {
  list: QueryDispatchItemResponse[];
};

export type DispatchCommand = {
  application: string | undefined;
  useVehicleType: number | undefined;
  vehicle: string | undefined;
  licensePlateNumber: string | undefined;
  driver: string | undefined;
  contactPhone: string | undefined;
};
export type EditDispatchCommand = DispatchCommand & {
  id: string | undefined;
};
