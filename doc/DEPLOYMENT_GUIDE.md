# 本地微服务在线判题系统 (OJ) 保姆级开发环境运行指南

为确保新加入项目组的成员（在仅装有常规 IDE 的情况下）能够毫无阻碍地在本地环境把整套“微服务后端 + Vue3 前端”跑起来，请严格按照以下步骤进行环境配置与工程启动。

---

## 零、 核心技术栈与约定版本一览

在着手系统配置之前，请整体了解本项目（前端、后端微服务、及存储/中间件）所采用的关键技术栈与其匹配的生态版本：

| 技术/组件名称 | 版本要求 | 简介说明 |
| :--- | :--- | :--- |
| **JDK** | 21 | Java 核心运行环境，提供新时代的虚拟线程与模式匹配特性支持。 |
| **Node.js** | 18.20.4 (LTS) | 强劲的 JavaScript 运行时服务器，用于驱动前端的 Vite 编译机制。 |
| **Apache Maven** | 3.9.9 | 负责后端大量多层级的依赖统领与生命周期构建（如打包、排雷）。 |
| **Spring Boot** | 4.0.3 | 新世代后端微服务基础骨架，抛弃了 javax 引入了 jakarta 规范。 |
| **Spring Cloud** | 2025.1.1 | 分布式架构套件，负责服务间通信及负载均衡管控。 |
| **Vue** | 3.5.13 | 基于 Composition API 构建的三端分离响应式前端核心框架。 |
| **Alibaba Nacos** | 2.2.3 | 充当系统的注册中心与动态配置大管家，管理网关到子服务的寻址发现。 |
| **MySQL** | 8.4.8 LTS | 核心结构化持久层关系型数据库，所有业务题面、流水日志的主存储池。 |
| **Redis** | 7.4.2 | 高性能内存数据结构系统，应对赛事数万人高并发排行榜（ZSet）和热点题目缓存。 |
| **RabbitMQ** | 4.2.4 | 可靠的消息异步流转中枢，确保代码提交评测任务在断电异常下零丢失。 |

---

## 一、 必备的基础环境安装

本项目基于较新的技术栈构建，请确保你本地安装了以下软件（推荐配置好环境变量）：

1. **Java Development Kit (JDK) 21**
   - **下载与安装**: 前往 Oracle 官网或 OpenJDK 获取 JDK 21 安装包。
   - **配置**: 配置系统环境变量 `JAVA_HOME` 指向你的 JDK 安装路径，并在 `Path` 中追加 `%JAVA_HOME%\bin`。
   - **验证**: 打开终端执行 `java -version` 和 `javac -version`。

2. **Apache Maven (构建与依赖管理，推荐 3.9.x 版本)**
   - **下载**: 去 [Maven官网](https://maven.apache.org/download.cgi) 下载 zip 包并在除 C 盘外的目录解压。
   - **配置**: 配置环境变量 `MAVEN_HOME`，并在 `Path` 中追加 `%MAVEN_HOME%\bin`。建议将 `conf/settings.xml` 中的镜像源修改为阿里云镜像以加快下载。
   - **验证**: 终端执行 `mvn -v`。

3. **Node.js与 npm (前端运行环境)**
   - **下载**: 访问 Node.js 官网下载 LTS 版本 (建议 v18 或以上)。
   - **验证**: `node -v` 及 `npm -v`。

4. **MySQL 数据库 (建议 8.0 或以上)**
   - 请安装 MySQL 服务，并确保服务在 3306 端口运行。你需要为主库预先创建一个名为 `oj` 的空数据库。

---

## 二、 核心中间件启动 (Alibaba Nacos)

本微服务集群使用 **Alibaba Nacos** 作为统一的服务注册发现与配置中心。**后端代码启动前，Nacos 必须处于运行状态！**

1. 前往 Nacos GitHub Release 页面下载编译好的压缩包 (如 `nacos-server-2.2.3.zip`)。
2. 解压后，进入 `nacos/bin` 目录。
3. **单机模式启动 (关键)**：
   - **Windows**: 打开 CMD 窗口，执行 `startup.cmd -m standalone`
   - **Mac/Linux**: 执行 `sh startup.sh -m standalone`
4. 启动成功后，可在浏览器访问 `http://localhost:8848/nacos`（默认账密皆为 `nacos`），如果能看到控制台，中间件就绪。

---

## 三、 启动后端微服务集群

在 Nacos 与 MySQL 都已启动的前提下，我们就可以启动后端的各个微服务了。项目采取多模块结构，目前你需要启动以下两个核心模块：

### 1. 方式一：使用 IDEA (推荐)
- 用 IDEA 打开项目根目录（选择外层的 `pom.xml` 进行导入），等待 Maven 自动同步下载所有依赖。
- 修改 `oj-problem` 目录下的 `src/main/resources/application.yml`，将里面 MySQL 的连接账号和密码（`username`, `password`）改成你本地的数据库配置。
- 依次点击运行以下两个模块的启动类：
  1. 运行 `ProblemApplication.java` (`oj-problem` 微服务，端口默认 8081)
  2. 运行 `GatewayApplication.java` (`oj-gateway` 网关服务，端口默认 8080)

### 2. 方式二：使用命令行 (如果 IDEA 同步太慢)
打开终端，确保当前路径在项目根目录 `d:\OJ\backend`：
```powershell
# 编译并打包全局公共依赖
mvn clean install -DskipTests

# 启动问题题库模块
cd oj-problem
mvn spring-boot:run

# 开启新终端，启动网关入口
cd ../oj-gateway
mvn spring-boot:run
```

当两个微服务都在控制台输出 `Started xxxApplication in ... seconds` 后，可以去 Nacos 面板的“服务管理 - 服务列表”里查看是否出现了 `oj-problem` 和 `oj-gateway` 的健康实例。

---

## 四、 启动前端基座工程

我们前端使用强劲的 Vite 环境构建，请确保你在第三步的网关层 (`oj-gateway` 的 8080 端口) 处于运行态，否则前端可能会因为代理抓不到后端而抛出 API 请求超时。

1. 打开终端，进入前端目录：
```bash
cd d:\OJ\frontend
```

2. 安装所有前端依赖树 (如果你在拉取代码后第一次运行此项目)：
```bash
npm install
```

3. 启动本地开发热更新服务器：
```bash
npm run dev
```

4. 终端会提示给你一个类似 `http://localhost:5173/` 的本地地址。按住 `Ctrl` 键点击这个地址，能在浏览器看到欢迎页面，且控制台没有任何 `error` 爆红，恭喜你，你的 OJ 二开环境已经全面就绪啦！
