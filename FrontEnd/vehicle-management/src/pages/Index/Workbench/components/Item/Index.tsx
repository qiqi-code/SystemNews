import { memo } from 'react';
import styles from './Index.module.scss';
import { WorkbenchItemNavProps, WorkbenchItemProps } from '../../columns-data';

function WorkbenchNavItem({ onClick, bgColor, icon, text, show }: WorkbenchItemNavProps) {
  if (!show) return null;
  return (
    <div
      className={styles.navItem}
      onClick={onClick}
    >
      <div
        className={styles.img}
        style={{ backgroundColor: bgColor }}
      >
        {icon}
      </div>
      <span>{text}</span>
    </div>
  );
}

function WorkbenchItem({ title, data, show }: WorkbenchItemProps) {
  if (!show) return null;
  console.log(data);
  return (
    <div className={styles.workbenchItem}>
      <span className={styles.workbenchItemTitle}>{title}</span>
      <br />
      <div className={styles.nav}>
        {data.map((item) => (
          <WorkbenchNavItem
            {...item}
            key={item.key}
          />
        ))}
      </div>
    </div>
  );
}

export default memo(WorkbenchItem);
