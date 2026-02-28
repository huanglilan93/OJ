# 后端微服务基建联调跑通复盘报告 (Phase 2 Review)

我们在构建以 `oj-gateway` 与 `oj-problem` 为核心集群的首个端到端数据联通试验中，越过了一系列环境和框架变迁留下的拦截障碍，最终取得成功。以下是核心挑战记录与处理方案：

## 1. 环境构建与启动问题排查
1. **多模块打包无法携带运行点**：
   - *问题*: 父级统筹管理的 `spring-boot-maven-plugin` 不会自动被子级别模块感知 `mainClass`，导致 `spring-boot:run` 无法寻址启动抛出异常。
   - *方案*: 为每个应用级模块 (`oj-gateway`, `oj-problem`) 私有化改写 `<build>` 内联 `repackage` 的打包结构进行注入穿透。
2. **Spring Boot 3 + Nacos 新加载规范**：
   - *问题*: Spring Boot 2.4 以后改变了配置树级。直接抛出致命错误 `No spring.config.import property has been defined`。
   - *方案*: 在子系统的 `application.yml` 的顶层定义补充 `spring.config.import: optional:nacos:${spring.application.name}.yml`。由于 YAML 的缩进隐患，一度导致网关模块把其归属到了错误的嵌套树结构并被我通过手动升权检出。
3. **复合主键注解与代码逆向缺陷**：
   - *问题*: MyBatis-Plus 生成器在面对复合主键联合表时粗暴地放置了两个 `@TableId` 引发初始化 Bean 映射异常。
   - *方案*: 人工干预对应逆向生成的实体类 (`ProblemTag.java`, `ReportRecommendation.java`)，保留唯一代理主键将副键褪改为 `@TableField` 并在后续注入对应 `lombok` 等依赖使得 Java 编译成功挂起进程。

## 2. Gateway 路由层排雷
- **`DataSource` 脱敏报错**：由于 `oj-common` 挂载了大量工具组件，网关误继承其 MyBatis 特征引发数据源初始化空指针错误。通过添加 `@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})` 直接解绑其强依赖。
- **动态负载均衡路由 `lb://` 失效抛出 `503`**：虽然 Nacos 显示心跳上架，但是网关直接抛出 HTTP 503 Service Unavailable 拦截。核实发现在随微服务版本变动（从 2020.0 之后移除 Netflix Ribbon）时，必须显式附加 `spring-cloud-starter-loadbalancer` 包体才能生效，填补进网关 POM 后予以解决。

## 3. 结果验证
经过网关的前后缀切片微调（`StripPrefix=2`）和剥线重连，以下 HTTP 协议完全建立：

```powershell
PS> Invoke-RestMethod -Uri "http://localhost:8080/api/problem/problem/list" -Method GET

code message data
---- ------- ----
 200 Success {}
```
微服务集群在 `oj-problem` 8081 端成功接到网关负载下发的 Request 事务。我们的代码引擎彻底拉起了骨架，为未来的智能化分析模型接入和真实代码执行提交流扫清了网络调度障碍！

---

# 前端架构基座初始化报告 (Phase 3 Review)

在后端微服务初步跑通后，我们利用 **Vite + Vue 3 + TypeScript** 迅速构建了前台展现层的工程基建 (`/frontend`)。在这部分工作中，我们确立了以下开发底层设施：

## 1. 核心依赖全量装配
- **UI 呈现组件**：成功挂载了 `Element Plus` 框架与其对应的矢量图标库 `@element-plus/icons-vue`，为之后高度模块化的答题页与教练大屏提供物料保障。
- **状态与路由引擎**：植入了 `Pinia` 作为中心全局状态缓存管理器；完成了 `Vue Router 4` 实例搭建，并编写了涵盖全局导航日志打印的基础前置防线 (`router.beforeEach`)，为安全鉴权预留了探针拦截点。

## 2. 工程化代理与结构规范
- **CORS 本地代理打通**：将 Vite Server 的 `proxy` 项针对 `/api` 前缀做了靶向穿透，使其在开发时能够利用 `changeOrigin` 机制无痛透明地联通本地跑在 8080 端口上的后端 Gateway 微服务集群。这完美规避了各种棘手的跨域资源请求堵塞。
- **全栈目录化分解**：针对架构文档“三端分离式展现”的指引，成功重构了原始框架，抛弃了单纯的 `App.vue` 节点，构建了规范化的 `src/{api, views, router, store, layout}` 基础源码树。实现了支持左侧控制栏与顶端业务控制台的标准化中后台父级路由模板 (`Layout.vue`)。

## 3. 验收结果
前端 Node.js 开发守护进程（`npm run dev`）在 5173 端口正常热起运行。控制台未见任何与 TypeScript 类型、模块挂载（`/*.vue` 声明缺失等）有关的报错拦截。前后端分离基石建设已完美竣工！
