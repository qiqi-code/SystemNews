import WorkbenchItem from './components/Item/Index';
import { UseColumnsData } from './columns-data';

function Workbench() {
  const items = UseColumnsData();
  console.log(items);
  return (
    <>
      {items.map((item) => (
        <WorkbenchItem
          title={item.title}
          data={item.data}
          key={item.title}
          show={item.show}
        />
      ))}
    </>
  );
}

export default Workbench;
