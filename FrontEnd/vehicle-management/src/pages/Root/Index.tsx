import styles from './Index.module.scss';
import { Outlet } from 'react-router-dom';
import { Suspense } from 'react';
import Loading from '@/components/Loading/Index';

function Root() {
  // const navigate = useNavigate();

  // useEffect(() => {
  //   // 获取queryParam
  //   const searchParams = new URLSearchParams(window.location.search);
  //   const type = searchParams.get('type');
  //   const id = searchParams.get('id');
  //   if (type && id) {
  //     searchParams.delete('type');
  //     searchParams.delete('id');
  //     window.history.replaceState(null, '', `${window.location.pathname}`);
  //     navigate(`/${type}/${id}`);
  //   }
  // }, [navigate]);
  return (
    <Suspense fallback={<Loading />}>
      <main className={styles.main}>
        <Outlet />
      </main>
    </Suspense>
  );
}

export default Root;
