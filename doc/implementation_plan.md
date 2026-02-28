# 前端脚手架代码架构构建方案 (Phase 3)

## 需求分析 (Analyze)
依据 `ARCHITECTURE.md` 规范，前端将抛弃臃肿的单体前端，采用 Vue 3 + TypeScript 构建，UI 层依赖 Element Plus，并要求具备良好的模块化生态（Router, Pinia, Axios）。虽然架构要求了三端分离，但为了代码复用（如题面展示组件、接口请求封装），前期在构建基础框架时，我们会在同一个工程结构目录下（`d:\OJ\frontend`）先统一搭建底层基座，内部通过 Vue Router 与 Layout 布局动态切分用户端、教练端与管理端的视图。

## 方案构思 (Design)

我们将使用极速构建工具 **Vite** 来生成项目骨架，并集成所有基础建设。

### 核心技术栈装配表
- **构建工具**: Vite (极速冷启动，HMR)
- **核心框架**: Vue 3.5+ (Composition API + `<script setup>`)
- **语言**: TypeScript (强类型约束模型接口)
- **状态管理**: Pinia (轻量，完美支持 TS)
- **路由控制**: Vue Router 4 (具备动态路由加载与守卫)
- **UI 库**: Element Plus (提供企业级中后台组件支持)
- **网络层**: Axios (配合请求/响应拦截器封装标准 `Result<T>` 提取)

## Proposed Changes

### [NEW] `d:\OJ\frontend\` 工程初始化
1. 执行 `npm create vite@latest frontend -- --template vue-ts` 创建空壳工程。
2. 配置 `package.json`，安装 `element-plus`, `vue-router`, `pinia`, `axios`, `sass` 及对应的 `@types`。

### [NEW] 核心目录骨架创建
- `frontend/src/api/`: 存放按微服务模块切割的 Axios 请求（如 `problem.ts`, `user.ts`）。引入全局 Axios 拦截器解包后端统一包装的 JSON。
- `frontend/src/router/`: 定义路由表及拦截门禁（如：判断是否登录跳回 `/login`）。
- `frontend/src/store/`: Pinia 集中状态区，保存当前登录的用户信息或基础配置。
- `frontend/src/views/`: 具体页面视图。例如分为 `user/`, `coach/`, `manage/` 子目录。
- `frontend/src/layout/`: 布局组件，顶部导航栏（Navbar）和抽屉菜单。

### [MODIFY] `vite.config.ts`
配置代理（Proxy）：将所有发往 `/api` 的请求自动无缝代理到后端网关监听的 `http://localhost:8080/api`。在此规避由前端直接跨域请求 Nacos 带来的 CORS 阻断。

## User Review Required
> [!IMPORTANT]
> 此阶段我们将先落地工程结构并安装所有核心模块，而不涉及具体的复杂业务展现（例如编辑器与评测图表）。确认的话，我将通过命令行执行环境预置。

## Verification Plan
1. 依赖安装并写入配置后，运行 `npm run dev`。
2. 确保能在本地浏览器无错展示 Vue 启动首页或我们定义的 Layout 壳子基础样式。
3. Vue 后台控制台无警告，TS 编译器检查通过。
