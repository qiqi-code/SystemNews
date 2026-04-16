import { isUndefinedOrNull } from '@/common/utils/rule.ts';
import localForage from 'localforage';

const _cache = localForage;
export type CacheKey =
  | 'Org'
  | 'OrgUser'
  | 'LicenseType'
  | 'FuelType'
  | 'FuelGrade'
  | 'VehicleType'
  | 'UseVehicleType'
  | 'RideType'
  | 'UserInfo'
  | 'VehicleServiceType'
  | 'VehicleSource'
  | 'UserDepartments';
export const setCache = async <T>(key: CacheKey, value: T): Promise<void> => {
  if (isUndefinedOrNull(value)) return;
  return new Promise<void>((resolve, reject) => {
    _cache
      .setItem<T>(key, value)
      .then(function () {
        resolve();
      })
      .catch(function (error) {
        reject(error);
      });
  });
};

export const getCache = async <T>(key: CacheKey): Promise<T | null> => {
  return new Promise<T | null>((resolve, reject) => {
    _cache
      .getItem<T | null>(key)
      .then(function (value) {
        resolve(value);
      })
      .catch(function (error) {
        reject(error);
      });
  });
};

export const removeCache = async (key: CacheKey): Promise<void> => {
  return new Promise<void>((resolve, reject) => {
    _cache
      .removeItem(key)
      .then(function () {
        resolve();
      })
      .catch(function (error) {
        reject(error);
      });
  });
};

export const clearCache = async (): Promise<void> => {
  removeCache('Org');
  removeCache('OrgUser');
  removeCache('LicenseType');
  removeCache('FuelType');
  removeCache('FuelGrade');
  removeCache('VehicleType');
  removeCache('UseVehicleType');
  removeCache('RideType');
  removeCache('UserInfo');
  removeCache('VehicleServiceType');
};
