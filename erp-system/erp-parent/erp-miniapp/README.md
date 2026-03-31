# ERP 微信小程序商城

## 开发指南

### 环境准备

1. 安装 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 打开微信开发者工具，导入本项目目录

### 依赖安装

```bash
cd miniprogram
npm install
```

### 构建 NPM（重要）

微信小程序使用 npm 包需要先构建，请按以下步骤操作：

1. 打开微信开发者工具
2. 确保已执行 `npm install` 安装依赖
3. 在开发者工具中点击菜单：**工具 → 构建 npm**
4. 构建完成后，`miniprogram_npm` 目录会自动生成

> **注意**：每次修改 `package.json` 或执行 `npm install` 后，都需要重新构建 npm。

### 项目结构

```
erp-miniapp/
├── miniprogram/           # 小程序源码
│   ├── api/               # API 接口封装
│   ├── assets/            # 静态资源
│   ├── config/            # 配置文件
│   ├── pages/             # 页面组件
│   ├── utils/             # 工具函数
│   ├── package.json       # npm 依赖
│   └── app.json           # 小程序配置
├── typings/               # TypeScript 类型定义
├── project.config.json    # 项目配置
└── tsconfig.json          # TypeScript 配置
```

### 技术栈

- 微信小程序原生框架
- TypeScript
- [Vant Weapp](https://youzan.github.io/vant-weapp/) UI 组件库

### 开发注意事项

1. 修改 API 地址请编辑 `miniprogram/config/index.ts`
2. 新增页面需在 `miniprogram/app.json` 中注册
3. 使用 Vant 组件前，确保已在 `app.json` 中声明 usingComponents
