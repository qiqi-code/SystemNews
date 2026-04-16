import './Index.scss';
import { memo } from 'react';

const TabIcon = () => {
  return <div className='tab-icon'></div>;
};

export const TabIconBlue = () => {
  return <div className='tab-icon blue'></div>;
};
export const TabIconOrange = () => {
  return <div className='tab-icon orange'></div>;
};
export const TabIconGreen = () => {
  return <div className='tab-icon green'></div>;
};
export const TabIconPurple = () => {
  return <div className='tab-icon purple'></div>;
};

export default memo(TabIcon);
