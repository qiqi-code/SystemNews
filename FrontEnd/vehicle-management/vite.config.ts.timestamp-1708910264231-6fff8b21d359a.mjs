// vite.config.ts
import { defineConfig, loadEnv } from "file:///C:/ProgramData/VehicleManagement/FrontEnd/vehicle-management/node_modules/_vite@5.0.10@vite/dist/node/index.js";
import react from "file:///C:/ProgramData/VehicleManagement/FrontEnd/vehicle-management/node_modules/_@vitejs_plugin-react@4.2.1@@vitejs/plugin-react/dist/index.mjs";
import path from "path";
import progress from "file:///C:/ProgramData/VehicleManagement/FrontEnd/vehicle-management/node_modules/_vite-plugin-progress@0.0.7@vite-plugin-progress/dist/index.mjs";
import viteCompression from "file:///C:/ProgramData/VehicleManagement/FrontEnd/vehicle-management/node_modules/_vite-plugin-compression@0.5.1@vite-plugin-compression/dist/index.mjs";
import viteImagemin from "file:///C:/ProgramData/VehicleManagement/FrontEnd/vehicle-management/node_modules/_vite-plugin-imagemin@0.6.1@vite-plugin-imagemin/dist/index.mjs";
import autoprefixer from "file:///C:/ProgramData/VehicleManagement/FrontEnd/vehicle-management/node_modules/_autoprefixer@10.4.16@autoprefixer/lib/autoprefixer.js";
var __vite_injected_original_dirname = "C:\\ProgramData\\VehicleManagement\\FrontEnd\\vehicle-management";
var vite_config_default = defineConfig(({ command, mode }) => {
    const env = loadEnv(mode, process.cwd());
    return {
        server: {
            port: 3e3,
            // 跨域
            proxy: {
                "/api": {
                    target: "http://169.254.12.149:10056",
                    changeOrigin: true,
                    rewrite: (path2) => path2.replace(/^\/api/, "")
                }
            }
        },
        // 打包相对路径
        base: "./",
        plugins: [
            react(),
            progress(),
            viteCompression({
                threshold: 102400
                    // 对大于 100kb 的文件进行压缩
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
                    plugins: [{
                            name: "removeViewBox"
                        },
                        {
                            name: "removeEmptyAttrs",
                            active: false
                        }
                    ]
                }
            })
        ],
        resolve: {
            alias: {
                "@": path.join(__vite_injected_original_dirname, "src")
            }
        },
        // node_modules 打包为一个文件
        build: {
            rollupOptions: {
                output: {
                    manualChunks(id) {
                        if (id.includes("node_modules/antd-mobile")) {
                            return "antd-mobile";
                        }
                        if (id.includes("node_modules/react")) {
                            return "react";
                        }
                        if (id.includes("node_modules/ahooks")) {
                            return "ahooks";
                        }
                        if (id.includes("node_modules/axios")) {
                            return "axios";
                        }
                        if (id.includes("node_modules/dayjs")) {
                            return "dayjs";
                        }
                        if (id.includes("node_modules/lodash-es")) {
                            return "lodash";
                        }
                        if (id.includes("node_modules")) {
                            return "vendor";
                        }
                    }
                }
            }
        },
        // 去除 console
        esbuild: {
            // 正式版移除 console 和 debugger 测试版本不去除
            drop: env.VITE_MODE === "DEV" ? [] : ["console", "debugger"]
        },
        css: {
            modules: {
                localsConvention: "camelCaseOnly",
                generateScopedName: "[name]_[local]_[hash:base64:5]"
            },
            postcss: {
                plugins: [
                    autoprefixer({
                        // 指定目标浏览器
                        overrideBrowserslist: ["Android 4.1", "iOS 7.1", "Chrome > 31", "ff > 31", "ie >= 8", "> 1%"],
                        grid: true
                    })
                ]
            }
        }
    };
});
export {
    vite_config_default as
    default
};
//# sourceMappingURL=data:application/json;base64,ewogICJ2ZXJzaW9uIjogMywKICAic291cmNlcyI6IFsidml0ZS5jb25maWcudHMiXSwKICAic291cmNlc0NvbnRlbnQiOiBbImNvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9kaXJuYW1lID0gXCJDOlxcXFxQcm9ncmFtRGF0YVxcXFxWZWhpY2xlTWFuYWdlbWVudFxcXFxGcm9udEVuZFxcXFx2ZWhpY2xlLW1hbmFnZW1lbnRcIjtjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfZmlsZW5hbWUgPSBcIkM6XFxcXFByb2dyYW1EYXRhXFxcXFZlaGljbGVNYW5hZ2VtZW50XFxcXEZyb250RW5kXFxcXHZlaGljbGUtbWFuYWdlbWVudFxcXFx2aXRlLmNvbmZpZy50c1wiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9pbXBvcnRfbWV0YV91cmwgPSBcImZpbGU6Ly8vQzovUHJvZ3JhbURhdGEvVmVoaWNsZU1hbmFnZW1lbnQvRnJvbnRFbmQvdmVoaWNsZS1tYW5hZ2VtZW50L3ZpdGUuY29uZmlnLnRzXCI7aW1wb3J0IHsgZGVmaW5lQ29uZmlnLCBsb2FkRW52IH0gZnJvbSAndml0ZSdcclxuaW1wb3J0IHJlYWN0IGZyb20gJ0B2aXRlanMvcGx1Z2luLXJlYWN0J1xyXG5cclxuLy8gLS0tLS0tIGN1c3RvbSAtLS0tLS1cclxuaW1wb3J0IHBhdGggZnJvbSAncGF0aCdcclxuLy8gXHU2MjUzXHU1MzA1XHU3RURGXHU4QkExXHU4MDE3XHU2NUY2XHJcbmltcG9ydCBwcm9ncmVzcyBmcm9tICd2aXRlLXBsdWdpbi1wcm9ncmVzcydcclxuLy8gXHU1MzhCXHU3RjI5XHJcbmltcG9ydCB2aXRlQ29tcHJlc3Npb24gZnJvbSAndml0ZS1wbHVnaW4tY29tcHJlc3Npb24nXHJcbi8vIFx1NTZGRVx1NzI0N1x1NTM4Qlx1N0YyOVxyXG5pbXBvcnQgdml0ZUltYWdlbWluIGZyb20gJ3ZpdGUtcGx1Z2luLWltYWdlbWluJ1xyXG4vLyBcdTZENEZcdTg5QzhcdTU2NjhcdTUyNERcdTdGMDBcclxuaW1wb3J0IGF1dG9wcmVmaXhlciBmcm9tICdhdXRvcHJlZml4ZXInXHJcbi8vIC0tLS0tLSBjdXN0b20gLS0tLS0tXHJcblxyXG4vLyBodHRwczovL3ZpdGVqcy5kZXYvY29uZmlnL1xyXG5leHBvcnQgZGVmYXVsdCBkZWZpbmVDb25maWcoKHsgY29tbWFuZCwgbW9kZSB9KSA9PiB7XHJcblx0Y29uc3QgZW52ID0gbG9hZEVudihtb2RlLCBwcm9jZXNzLmN3ZCgpKVxyXG5cclxuXHRyZXR1cm4ge1xyXG5cdFx0c2VydmVyOiB7XHJcblx0XHRcdHBvcnQ6IDMwMDAsXHJcblx0XHRcdC8vIFx1OERFOFx1NTdERlxyXG5cdFx0XHRwcm94eToge1xyXG5cdFx0XHRcdCcvYXBpJzoge1xyXG5cdFx0XHRcdFx0dGFyZ2V0OiAnaHR0cDovLzEwLjEwLjY2LjI0NToxMDA1NicsXHJcblx0XHRcdFx0XHRjaGFuZ2VPcmlnaW46IHRydWUsXHJcblx0XHRcdFx0XHRyZXdyaXRlOiAocGF0aCkgPT4gcGF0aC5yZXBsYWNlKC9eXFwvYXBpLywgJycpXHJcblx0XHRcdFx0fVxyXG5cdFx0XHR9XHJcblx0XHR9LFxyXG5cdFx0Ly8gXHU2MjUzXHU1MzA1XHU3NkY4XHU1QkY5XHU4REVGXHU1Rjg0XHJcblx0XHRiYXNlOiAnLi8nLFxyXG5cdFx0cGx1Z2luczogW1xyXG5cdFx0XHRyZWFjdCgpLFxyXG5cdFx0XHRwcm9ncmVzcygpLFxyXG5cdFx0XHR2aXRlQ29tcHJlc3Npb24oe1xyXG5cdFx0XHRcdHRocmVzaG9sZDogMTAyNDAwIC8vIFx1NUJGOVx1NTkyN1x1NEU4RSAxMDBrYiBcdTc2ODRcdTY1ODdcdTRFRjZcdThGREJcdTg4NENcdTUzOEJcdTdGMjlcclxuXHRcdFx0fSksXHJcblx0XHRcdHZpdGVJbWFnZW1pbih7XHJcblx0XHRcdFx0Z2lmc2ljbGU6IHtcclxuXHRcdFx0XHRcdG9wdGltaXphdGlvbkxldmVsOiA3LFxyXG5cdFx0XHRcdFx0aW50ZXJsYWNlZDogZmFsc2VcclxuXHRcdFx0XHR9LFxyXG5cdFx0XHRcdG9wdGlwbmc6IHtcclxuXHRcdFx0XHRcdG9wdGltaXphdGlvbkxldmVsOiA3XHJcblx0XHRcdFx0fSxcclxuXHRcdFx0XHRtb3pqcGVnOiB7XHJcblx0XHRcdFx0XHRxdWFsaXR5OiAyMFxyXG5cdFx0XHRcdH0sXHJcblx0XHRcdFx0cG5ncXVhbnQ6IHtcclxuXHRcdFx0XHRcdHF1YWxpdHk6IFswLjgsIDAuOV0sXHJcblx0XHRcdFx0XHRzcGVlZDogNFxyXG5cdFx0XHRcdH0sXHJcblx0XHRcdFx0c3Znbzoge1xyXG5cdFx0XHRcdFx0cGx1Z2luczogW1xyXG5cdFx0XHRcdFx0XHR7XHJcblx0XHRcdFx0XHRcdFx0bmFtZTogJ3JlbW92ZVZpZXdCb3gnXHJcblx0XHRcdFx0XHRcdH0sXHJcblx0XHRcdFx0XHRcdHtcclxuXHRcdFx0XHRcdFx0XHRuYW1lOiAncmVtb3ZlRW1wdHlBdHRycycsXHJcblx0XHRcdFx0XHRcdFx0YWN0aXZlOiBmYWxzZVxyXG5cdFx0XHRcdFx0XHR9XHJcblx0XHRcdFx0XHRdXHJcblx0XHRcdFx0fVxyXG5cdFx0XHR9KVxyXG5cdFx0XSxcclxuXHRcdHJlc29sdmU6IHtcclxuXHRcdFx0YWxpYXM6IHtcclxuXHRcdFx0XHQnQCc6IHBhdGguam9pbihfX2Rpcm5hbWUsICdzcmMnKVxyXG5cdFx0XHR9XHJcblx0XHR9LFxyXG5cdFx0Ly8gbm9kZV9tb2R1bGVzIFx1NjI1M1x1NTMwNVx1NEUzQVx1NEUwMFx1NEUyQVx1NjU4N1x1NEVGNlxyXG5cdFx0YnVpbGQ6IHtcclxuXHRcdFx0cm9sbHVwT3B0aW9uczoge1xyXG5cdFx0XHRcdG91dHB1dDoge1xyXG5cdFx0XHRcdFx0bWFudWFsQ2h1bmtzKGlkKSB7XHJcblx0XHRcdFx0XHRcdGlmIChpZC5pbmNsdWRlcygnbm9kZV9tb2R1bGVzL2FudGQtbW9iaWxlJykpIHtcclxuXHRcdFx0XHRcdFx0XHRyZXR1cm4gJ2FudGQtbW9iaWxlJ1xyXG5cdFx0XHRcdFx0XHR9XHJcblx0XHRcdFx0XHRcdGlmIChpZC5pbmNsdWRlcygnbm9kZV9tb2R1bGVzL3JlYWN0JykpIHtcclxuXHRcdFx0XHRcdFx0XHRyZXR1cm4gJ3JlYWN0J1xyXG5cdFx0XHRcdFx0XHR9XHJcblx0XHRcdFx0XHRcdGlmIChpZC5pbmNsdWRlcygnbm9kZV9tb2R1bGVzL2Fob29rcycpKSB7XHJcblx0XHRcdFx0XHRcdFx0cmV0dXJuICdhaG9va3MnXHJcblx0XHRcdFx0XHRcdH1cclxuXHRcdFx0XHRcdFx0aWYgKGlkLmluY2x1ZGVzKCdub2RlX21vZHVsZXMvYXhpb3MnKSkge1xyXG5cdFx0XHRcdFx0XHRcdHJldHVybiAnYXhpb3MnXHJcblx0XHRcdFx0XHRcdH1cclxuXHRcdFx0XHRcdFx0aWYgKGlkLmluY2x1ZGVzKCdub2RlX21vZHVsZXMvZGF5anMnKSkge1xyXG5cdFx0XHRcdFx0XHRcdHJldHVybiAnZGF5anMnXHJcblx0XHRcdFx0XHRcdH1cclxuXHRcdFx0XHRcdFx0aWYgKGlkLmluY2x1ZGVzKCdub2RlX21vZHVsZXMvbG9kYXNoLWVzJykpIHtcclxuXHRcdFx0XHRcdFx0XHRyZXR1cm4gJ2xvZGFzaCdcclxuXHRcdFx0XHRcdFx0fVxyXG5cdFx0XHRcdFx0XHRpZiAoaWQuaW5jbHVkZXMoJ25vZGVfbW9kdWxlcycpKSB7XHJcblx0XHRcdFx0XHRcdFx0cmV0dXJuICd2ZW5kb3InXHJcblx0XHRcdFx0XHRcdH1cclxuXHRcdFx0XHRcdH1cclxuXHRcdFx0XHR9XHJcblx0XHRcdH1cclxuXHRcdH0sXHJcblx0XHQvLyBcdTUzQkJcdTk2NjQgY29uc29sZVxyXG5cdFx0ZXNidWlsZDoge1xyXG5cdFx0XHQvLyBcdTZCNjNcdTVGMEZcdTcyNDhcdTc5RkJcdTk2NjQgY29uc29sZSBcdTU0OEMgZGVidWdnZXIgXHU2RDRCXHU4QkQ1XHU3MjQ4XHU2NzJDXHU0RTBEXHU1M0JCXHU5NjY0XHJcblx0XHRcdGRyb3A6IGVudi5WSVRFX01PREUgPT09ICdERVYnID8gW10gOiBbJ2NvbnNvbGUnLCAnZGVidWdnZXInXVxyXG5cdFx0fSxcclxuXHRcdGNzczoge1xyXG5cdFx0XHRtb2R1bGVzOiB7XHJcblx0XHRcdFx0bG9jYWxzQ29udmVudGlvbjogJ2NhbWVsQ2FzZU9ubHknLFxyXG5cdFx0XHRcdGdlbmVyYXRlU2NvcGVkTmFtZTogJ1tuYW1lXV9bbG9jYWxdX1toYXNoOmJhc2U2NDo1XSdcclxuXHRcdFx0fSxcclxuXHRcdFx0cG9zdGNzczoge1xyXG5cdFx0XHRcdHBsdWdpbnM6IFtcclxuXHRcdFx0XHRcdGF1dG9wcmVmaXhlcih7XHJcblx0XHRcdFx0XHRcdC8vIFx1NjMwN1x1NUI5QVx1NzZFRVx1NjgwN1x1NkQ0Rlx1ODlDOFx1NTY2OFxyXG5cdFx0XHRcdFx0XHRvdmVycmlkZUJyb3dzZXJzbGlzdDogWydBbmRyb2lkIDQuMScsICdpT1MgNy4xJywgJ0Nocm9tZSA+IDMxJywgJ2ZmID4gMzEnLCAnaWUgPj0gOCcsICc+IDElJ10sXHJcblx0XHRcdFx0XHRcdGdyaWQ6IHRydWVcclxuXHRcdFx0XHRcdH0pXHJcblx0XHRcdFx0XVxyXG5cdFx0XHR9XHJcblx0XHR9XHJcblx0fVxyXG59KVxyXG4iXSwKICAibWFwcGluZ3MiOiAiO0FBQWdYLFNBQVMsY0FBYyxlQUFlO0FBQ3RaLE9BQU8sV0FBVztBQUdsQixPQUFPLFVBQVU7QUFFakIsT0FBTyxjQUFjO0FBRXJCLE9BQU8scUJBQXFCO0FBRTVCLE9BQU8sa0JBQWtCO0FBRXpCLE9BQU8sa0JBQWtCO0FBWnpCLElBQU0sbUNBQW1DO0FBZ0J6QyxJQUFPLHNCQUFRLGFBQWEsQ0FBQyxFQUFFLFNBQVMsS0FBSyxNQUFNO0FBQ2xELFFBQU0sTUFBTSxRQUFRLE1BQU0sUUFBUSxJQUFJLENBQUM7QUFFdkMsU0FBTztBQUFBLElBQ04sUUFBUTtBQUFBLE1BQ1AsTUFBTTtBQUFBO0FBQUEsTUFFTixPQUFPO0FBQUEsUUFDTixRQUFRO0FBQUEsVUFDUCxRQUFRO0FBQUEsVUFDUixjQUFjO0FBQUEsVUFDZCxTQUFTLENBQUNBLFVBQVNBLE1BQUssUUFBUSxVQUFVLEVBQUU7QUFBQSxRQUM3QztBQUFBLE1BQ0Q7QUFBQSxJQUNEO0FBQUE7QUFBQSxJQUVBLE1BQU07QUFBQSxJQUNOLFNBQVM7QUFBQSxNQUNSLE1BQU07QUFBQSxNQUNOLFNBQVM7QUFBQSxNQUNULGdCQUFnQjtBQUFBLFFBQ2YsV0FBVztBQUFBO0FBQUEsTUFDWixDQUFDO0FBQUEsTUFDRCxhQUFhO0FBQUEsUUFDWixVQUFVO0FBQUEsVUFDVCxtQkFBbUI7QUFBQSxVQUNuQixZQUFZO0FBQUEsUUFDYjtBQUFBLFFBQ0EsU0FBUztBQUFBLFVBQ1IsbUJBQW1CO0FBQUEsUUFDcEI7QUFBQSxRQUNBLFNBQVM7QUFBQSxVQUNSLFNBQVM7QUFBQSxRQUNWO0FBQUEsUUFDQSxVQUFVO0FBQUEsVUFDVCxTQUFTLENBQUMsS0FBSyxHQUFHO0FBQUEsVUFDbEIsT0FBTztBQUFBLFFBQ1I7QUFBQSxRQUNBLE1BQU07QUFBQSxVQUNMLFNBQVM7QUFBQSxZQUNSO0FBQUEsY0FDQyxNQUFNO0FBQUEsWUFDUDtBQUFBLFlBQ0E7QUFBQSxjQUNDLE1BQU07QUFBQSxjQUNOLFFBQVE7QUFBQSxZQUNUO0FBQUEsVUFDRDtBQUFBLFFBQ0Q7QUFBQSxNQUNELENBQUM7QUFBQSxJQUNGO0FBQUEsSUFDQSxTQUFTO0FBQUEsTUFDUixPQUFPO0FBQUEsUUFDTixLQUFLLEtBQUssS0FBSyxrQ0FBVyxLQUFLO0FBQUEsTUFDaEM7QUFBQSxJQUNEO0FBQUE7QUFBQSxJQUVBLE9BQU87QUFBQSxNQUNOLGVBQWU7QUFBQSxRQUNkLFFBQVE7QUFBQSxVQUNQLGFBQWEsSUFBSTtBQUNoQixnQkFBSSxHQUFHLFNBQVMsMEJBQTBCLEdBQUc7QUFDNUMscUJBQU87QUFBQSxZQUNSO0FBQ0EsZ0JBQUksR0FBRyxTQUFTLG9CQUFvQixHQUFHO0FBQ3RDLHFCQUFPO0FBQUEsWUFDUjtBQUNBLGdCQUFJLEdBQUcsU0FBUyxxQkFBcUIsR0FBRztBQUN2QyxxQkFBTztBQUFBLFlBQ1I7QUFDQSxnQkFBSSxHQUFHLFNBQVMsb0JBQW9CLEdBQUc7QUFDdEMscUJBQU87QUFBQSxZQUNSO0FBQ0EsZ0JBQUksR0FBRyxTQUFTLG9CQUFvQixHQUFHO0FBQ3RDLHFCQUFPO0FBQUEsWUFDUjtBQUNBLGdCQUFJLEdBQUcsU0FBUyx3QkFBd0IsR0FBRztBQUMxQyxxQkFBTztBQUFBLFlBQ1I7QUFDQSxnQkFBSSxHQUFHLFNBQVMsY0FBYyxHQUFHO0FBQ2hDLHFCQUFPO0FBQUEsWUFDUjtBQUFBLFVBQ0Q7QUFBQSxRQUNEO0FBQUEsTUFDRDtBQUFBLElBQ0Q7QUFBQTtBQUFBLElBRUEsU0FBUztBQUFBO0FBQUEsTUFFUixNQUFNLElBQUksY0FBYyxRQUFRLENBQUMsSUFBSSxDQUFDLFdBQVcsVUFBVTtBQUFBLElBQzVEO0FBQUEsSUFDQSxLQUFLO0FBQUEsTUFDSixTQUFTO0FBQUEsUUFDUixrQkFBa0I7QUFBQSxRQUNsQixvQkFBb0I7QUFBQSxNQUNyQjtBQUFBLE1BQ0EsU0FBUztBQUFBLFFBQ1IsU0FBUztBQUFBLFVBQ1IsYUFBYTtBQUFBO0FBQUEsWUFFWixzQkFBc0IsQ0FBQyxlQUFlLFdBQVcsZUFBZSxXQUFXLFdBQVcsTUFBTTtBQUFBLFlBQzVGLE1BQU07QUFBQSxVQUNQLENBQUM7QUFBQSxRQUNGO0FBQUEsTUFDRDtBQUFBLElBQ0Q7QUFBQSxFQUNEO0FBQ0QsQ0FBQzsiLAogICJuYW1lcyI6IFsicGF0aCJdCn0K