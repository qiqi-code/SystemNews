import { Fragment } from 'react';
import { RouterProvider } from 'react-router';
import router from '@/common/router/router';
import './App.module.scss';
// import { userInfo } from '@/common/api/request/userInfo.ts';
//import { globalFunctions } from '@/common/api/auth.ts';
// import { clearCache } from '@/common/api/request/cache.ts';

function App() {
  // useEffect(() => {
  //   clearCache();
  //   userInfo().then((res) => {
  //     if (!res) return;

  //     if (!res.driver) return;
  //     const functions = globalFunctions();
  //     functions.push({ key: 'VehicleService', name: '调度', order: 1 });
  //     sessionStorage.setItem('functions', JSON.stringify(functions));
  //   });
  // }, []);
  return (
    <Fragment>
      <RouterProvider router={router} />
    </Fragment>
  );
}

export default App;
