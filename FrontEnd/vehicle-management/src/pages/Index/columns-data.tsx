import home from '@/assets/img/home.svg';
import homes from '@/assets/img/homes.svg';
import workbench from '@/assets/img/workbench.svg';
import workbenchs from '@/assets/img/workbenchs.svg';
import statistics from '@/assets/img/statistics.svg';
import statisticss from '@/assets/img/statisticss.svg';
import Routes from '@/common/router/routes';

export type HomeTabProps = {
  key: string;
  title: string;
  icon: string;
  selectedIcon: string;
  path: string;
};
const tabs = [
  {
    key: 'home',
    title: '快讯首页',
    icon: home,
    selectedIcon: homes,
    path: Routes.Home()
  },
  {
    key: 'workbench',
    title: '管理中心',
    icon: workbench,
    selectedIcon: workbenchs,
    path: Routes.Workbench()
  },
  {
    key: 'statistics',
    title: '我的',
    icon: statistics,
    selectedIcon: statisticss,
    path: Routes.Statistics()
  }
];

export default tabs;
