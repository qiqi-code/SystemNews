import { DropDownInfo } from './dropdown';

export type UserInfoResponse = {
  orgName: string;
  userName: string;
  userNo: string;
  mobile: string;
  departments: string[];
  userPhoto: string;
  userInfo: string;
  driver?: string;
  userDepartments?: DropDownInfo[];
  isManager?: boolean;
};
