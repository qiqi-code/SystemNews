import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

// ------ custom ------
import path from 'path';
// 打包统计耗时
import progress from 'vite-plugin-progress';
// 压缩
import viteCompression from 'vite-plugin-compression';
// 图片压缩
import viteImagemin from 'vite-plugin-imagemin';
// 浏览器前缀
import autoprefixer from 'autoprefixer';
// ------ custom ------

// https://vitejs.dev/config/
export default defineConfig(({ command, mode }) => {
  const env = loadEnv(mode, process.cwd());

  return {
    server: {
      port: 3000,
      // 跨域
      proxy: {
        '/api': {
          target: 'http://10.10.10.145:8088/',
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api/, '')
        }
      }
    },
    // 打包相对路径
    base: './',
    plugins: [
      react(),
      progress(),
      viteCompression({
        threshold: 102400 // 对大于 100kb 的文件进行压缩
      }),
      viteImagemin({
        gifsicle: {
          optimizationLevel: 7,
          interlaced: false
        },
        optipng: {
          optimizationLevel: 7
        },
        mozjpeg: {
          quality: 20
        },
        pngquant: {
          quality: [0.8, 0.9],
          speed: 4
        },
        svgo: {
          plugins: [
            {
              name: 'removeViewBox'
            },
            {
              name: 'removeEmptyAttrs',
              active: false
            }
          ]
        }
      })
    ],
    resolve: {
      alias: {
        '@': path.join(__dirname, 'src')
      },
      extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json']
    },
    // node_modules 打包为一个文件
    build: {
      rollupOptions: {
        output: {
          manualChunks: {
            'react-vendor': ['react', 'react-dom', 'react-router-dom'], // React 相关
            'antd-mobile': ['antd-mobile', 'antd-mobile-icons'], // UI 组件
            ahooks: ['ahooks'], // Hooks 库
            axios: ['axios'], // 请求库
            dayjs: ['dayjs'], // 日期处理
            lodash: ['lodash-es'], // 工具库
            vendor: [
              // 其他第三方库
              'file-saver',
              'xlsx',
              'universal-cookie',
              'styled-components'
            ]
          }
        }
      },
      // 关闭类型检查
      typescript: {
        noEmit: true,
        ignoreBuildErrors: true
      }
    },
    // 去除 console
    esbuild: {
      // 正式版移除 console 和 debugger 测试版本不去除
      drop: env.VITE_MODE === 'DEV' ? [] : ['console', 'debugger']
    },
    css: {
      modules: {
        localsConvention: 'camelCaseOnly',
        generateScopedName: '[name]_[local]_[hash:base64:5]'
      },
      postcss: {
        plugins: [
          autoprefixer({
            // 指定目标浏览器
            overrideBrowserslist: [
              'Android 4.1',
              'iOS 7.1',
              'Chrome > 31',
              'ff > 31',
              'ie >= 8',
              '> 1%'
            ],
            grid: true
          })
        ]
      }
    }
  };
});
