import { useEffect, useState } from 'react';
import { useReactive } from 'ahooks';

type BooleanObject<T extends Record<string, boolean>> = T;
export const UseObjectValidate = <T extends Record<string, boolean>>(obj: BooleanObject<T>) => {
  const subValidate = useReactive<T>(obj);
  const [validate, setValidate] = useState(false);
  useEffect(() => {
    for (const val of Object.values(subValidate)) {
      if (!val) {
        setValidate(false);
        return;
      }
    }
    setValidate(true);
  }, [JSON.parse(JSON.stringify(subValidate))]);
  return { validate, subValidate };
};
