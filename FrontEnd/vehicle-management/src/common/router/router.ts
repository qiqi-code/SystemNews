import { lazy } from 'react';
import { createHashRouter } from 'react-router-dom';

import Root from '@/pages/Root/Index';
import NotFound from '@/pages/NotFound/Index';

import Index from '@/pages/Index/Index';
import Paths from '@/common/router/paths.ts';
import Loaders from '@/common/router/loaders.ts';

const Home = lazy(() => import('@/pages/Index/Home/Index'));
const Workbench = lazy(() => import('@/pages/Index/Workbench/Index'));
const Statistics = lazy(() => import('@/pages/Index/Statistics/Index'));
const NewsDetail = lazy(() => import('@/pages/Index/Home/components/NewsDetail/'));
const AdminSettings = lazy(() => import('@/pages/AdminSettings/'));
const SubscriptionGrouping = lazy(() => import('@/pages/SubscriptionGrouping/'));
const SubscriptionApproval = lazy(() => import('@/pages/SubscriptionApproval/Index'));
const AddSubscription = lazy(() => import('@/pages/AddSubscription/Index'));
const NewsList = lazy(() => import('@/pages/NewsList/Index'));
const AddNews = lazy(() => import('@/pages/NewsList/components/AddNews/Index'));
const SentNewsPage = lazy(() => import('@/pages/SentNewsPage'));
const SubscriptionDetail = lazy(() => import('@/pages/SubscriptionDetail/Index'));
const Unsubscribe = lazy(() => import('@/pages/Index/Statistics/components/UnsubscribeNews/index'));
const SubscriptionApplication = lazy(
  () => import('@/pages/Index/Statistics/components/SubscriptionApply/index')
);
const SentNewsDetail = lazy(() => import('@/pages/SentNewsPage/components/NewsDetail'));
const SubscriptionManagement = lazy(() => import('@/pages/SubscriptionManagement'));
const RankingPage = lazy(() => import('../../pages/RankingPage.tsx'));

const routes = [
  {
    path: Paths.Home,
    Component: Root,
    loader: Loaders.Home,
    children: [
      {
        path: Paths.Empty,
        Component: Index,
        loader: Loaders.Home,
        children: [
          {
            path: Paths.Empty,
            Component: Home,
            loader: Loaders.Home
          },
          {
            path: Paths.Workbench,
            Component: Workbench,
            loader: Loaders.Workbench
          },
          {
            path: Paths.Statistics,
            Component: Statistics,
            loader: Loaders.Statistics
          }
        ]
      },
      {
        path: Paths.NewsDetail,
        Component: NewsDetail,
        loader: Loaders.NewsDetail
      },
      {
        path: Paths.SubscriptionDetail,
        Component: SubscriptionDetail,
        loader: Loaders.SubscriptionDetail
      },
      {
        path: Paths.AdminSettings,
        Component: AdminSettings
      },
      {
        path: Paths.SubscriptionGrouping,
        Component: SubscriptionGrouping,
        loader: Loaders.SubscriptionGrouping
      },
      {
        path: Paths.SubscriptionApproval,
        Component: SubscriptionApproval,
        loader: Loaders.SubscriptionApproval
      },
      {
        path: Paths.AddSubscription,
        Component: AddSubscription,
        loader: Loaders.AddSubscription
      },
      {
        path: Paths.NewsList,
        Component: NewsList,
        loader: Loaders.NewsList
      },
      {
        path: Paths.AddNews,
        Component: AddNews,
        loader: Loaders.AddNews
      },
      {
        path: Paths.SentNewsPage,
        Component: SentNewsPage,
        loader: Loaders.SentNewsPage
      },
      {
        path: Paths.Unsubscribe,
        Component: Unsubscribe,
        loader: Loaders.Unsubscribe
      },
      {
        path: Paths.SubscriptionApplication,
        Component: SubscriptionApplication,
        loader: Loaders.SubscriptionApplication
      },
      {
        path: Paths.SentNewsDetail,
        Component: SentNewsDetail,
        loader: Loaders.SentNewsDetail
      },
      {
        path: Paths.SubscriptionManagement,
        Component: SubscriptionManagement,
        loader: Loaders.SubscriptionManagement
      },
      {
        path: Paths.RankingPage,
        Component: RankingPage
      }
    ]
  },
  {
    path: Paths.NotFound,
    Component: NotFound
  }
];

const router = createHashRouter(routes);

export default router;