// import { QueryOutCommand } from '@/common/api/types/out.ts';
import { FileInfo } from '@/common/api/types/file.ts';

export type CreateServiceCommand = {
  id: string | undefined;
  vehicle: string | undefined;
  vehicleServiceType: number | undefined;
  licensePlateNumber: string | undefined;
  addUser: string | undefined;
  files: string[];
  remark: string | undefined;
  registrationTime: number | undefined;
  repairProject: string | undefined;
  repairDate: string | undefined;
  repairLocation: string | undefined;
  repairCost: number | undefined;
  maintenanceMileage: number | undefined;
  maintenanceStartDate: string | undefined;
  maintenanceEndDate: string | undefined;
  maintenanceCost: number | undefined;
  fuelForm: string | undefined;
  fuelNumber: string | undefined;
  fuelDate: string | undefined;
  fuelCost: number | undefined;
  costProject: string | undefined;
  costDate: string | undefined;
  costAmount: number | undefined;
  status: boolean | undefined;
};
// export type QueryVehicleServiceCommand = QueryOutCommand & {
//   vehicleId: string;
// };
// export type QueryDriverServiceCommand = QueryOutCommand & {
//   driverId: string;
// };
export type QueryVehicleServiceRecordItemResponse = {
  id: string | undefined;
  vehicle: string | undefined;
  vehicleServiceType: number | undefined;
  vehicleServiceTypeStr: string | undefined;
  licensePlateNumber: string | undefined;
  addUser: string | undefined;
  addUserName: string | undefined;
  files: FileInfo[];
  remark: string | undefined;
  registrationTime: number | undefined;
  repairProject: string | undefined;
  repairDate: number | undefined;
  repairLocation: string | undefined;
  repairCost: number | undefined;
  maintenanceMileage: number | undefined;
  maintenanceStartDate: number | undefined;
  maintenanceEndDate: number | undefined;
  maintenanceCost: number | undefined;
  fuelForm: string | undefined;
  fuelFormStr: string | undefined;
  fuelNumber: string | undefined;
  fuelNumberStr: string | undefined;
  fuelDate: number | undefined;
  fuelCost: number | undefined;
  costProject: string | undefined;
  costDate: number | undefined;
  costAmount: number | undefined;
};
export type QueryDriverServiceRecordItemResponse = QueryVehicleServiceRecordItemResponse;

export type QueryVehicleServiceRecordResponse = {
  list: QueryVehicleServiceRecordItemResponse[];
  currentPage: number;
  totalPage: number;
  pageSize: number;
  total: number;
};
export type QueryDriverServiceRecordResponse = {
  list: QueryDriverServiceRecordItemResponse[];
  currentPage: number;
  totalPage: number;
  pageSize: number;
  total: number;
};
