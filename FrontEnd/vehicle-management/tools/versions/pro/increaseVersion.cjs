const fs = require('fs');
const dotenv = require('dotenv');

// 读取 .env 文件
const envConfig = dotenv.parse(fs.readFileSync('.env.production'));

// 获取版本号
let version = envConfig.VITE_VERSION;
let [major, minor] = version.split('.');
major= major.replace('V','');
// 版本号加1
minor = parseInt(minor) + 1;

// 判断是否需要升级主版本号
if (minor > 99) {
    major = parseInt(major) + 1;
    minor = 0;
}

// 更新版本号
const newVersion = `V${major}.${minor}`;
envConfig.VITE_VERSION = newVersion;
let updatedEnvString = '';
for (const key in envConfig) {
    updatedEnvString += `${key}=${envConfig[key]}\n`;
}
// 写入更新后的版本号到 .env 文件
fs.writeFileSync('.env.production', updatedEnvString);

console.log(`版本号已更新为 ${newVersion}`);
