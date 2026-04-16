export type OrgInfo = DropDownInfo & {
  children?: Array<OrgInfo>;
  department?: boolean;
};

export type UserInfo = {
  id: string;
  code?: string;
  name: string;
  mobile?: string;
};

export type OrgUserInfo = OrgInfo & {
  userDropDowns?: Array<UserInfo>;
};

export type DropDownInfo = {
  label: string;
  value: string;
  checked?: boolean;
  mobile?: string;
  driver?: string | undefined;
  driverName?: string | undefined;
  driverPhone?: string | undefined;
};

export type DriverInfo = DropDownInfo & {
  driverTime: number | undefined;
  mobile: string | undefined;
};
export type VehicleDropDownInfo = DropDownInfo & {
  brand: string | undefined;
  driver?: string | undefined;
  driverName?: string | undefined;
  driverPhone?: string | undefined;
};
