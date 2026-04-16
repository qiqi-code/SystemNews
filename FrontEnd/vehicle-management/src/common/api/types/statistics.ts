import { PageCommand, PageResponse } from '@/common/api/types/common.ts';

export type QueryStatisticsCommand = PageCommand & {
  vehicleSource?: number | undefined;
  startTime?: string | undefined;
  endTime?: string | undefined;
};
export type VehicleOutStatisticsVoResponse = {
  id: string | undefined;
  licensePlateNumber: string | undefined;
  departureTime: string | undefined;
  returnTime: number | undefined;
  useVehicleType: number | undefined;
  useVehicleTypeStr: string | undefined;
  driver: string | undefined;
  driverName: string | undefined;
  departureLocation: string | undefined;
  destination: string | undefined;
  applyUser: string | undefined;
  applyUserName: string | undefined;
  department: string | undefined;
  applyDepartmentName: string | undefined;
  vehicleSource: number | undefined;
  vehicleSourceStr: string | undefined;
  vehicle: string | undefined;
  vehicleFileName: string | undefined;
};

export type VehicleOutStatisticsResponse = PageResponse & {
  list: VehicleOutStatisticsVoResponse[];
};
