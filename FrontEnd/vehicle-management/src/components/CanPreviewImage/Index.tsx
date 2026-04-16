import { Image, ImageViewer } from 'antd-mobile';
import { CSSProperties, memo, useCallback, useState } from 'react';

export type CanPreviewImageProps = {
  src?: string;
  fit?: 'contain' | 'cover' | 'fill' | 'none' | 'scale-down';
  style?: CSSProperties;
};
const CanPreviewImage = ({ src, fit, style }: CanPreviewImageProps) => {
  const [visible, setVisible] = useState(() => false);
  const showImage = useCallback(() => {
    setVisible(true);
  }, []);
  const hideImage = useCallback(() => {
    setVisible(false);
  }, []);
  return (
    <>
      <Image
        lazy
        src={src}
        fit={fit}
        style={style}
        onClick={showImage}
      />
      <ImageViewer
        classNames={{
          mask: 'customize-mask',
          body: 'customize-body'
        }}
        image={src}
        visible={visible}
        onClose={hideImage}
      />
    </>
  );
};

export default memo(CanPreviewImage);
