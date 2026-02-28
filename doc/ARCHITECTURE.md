# 面向中国算法竞赛环境的微服务在线判题系统（OJ）架构与设计文档

## 1. 领域背景与在线判题系统的演进脉络
随着中国计算机学会（CCF）主办的全国青少年信息学奥林匹克联赛（NOIP）、非专业级软件能力认证（CSP-J/S）以及全国信息学奥林匹克竞赛（NOI）的体系不断完善，算法竞赛在中国的普及度与参与人数呈现出指数级别的增长。在这一宏观背景下，传统的单体架构在线判题系统（Online Judge, OJ）已逐渐暴露出其在架构弹性、资源隔离、以及多角色协同等方面的严重局限性。传统单体系统在面对诸如全省选拔赛、百校联考或校级大型模拟赛等高并发提交场景时，常因远程代码执行引擎（Remote Code Execution, RCE）的资源耗尽而导致整体系统的雪崩与崩溃。

在算法竞赛环境中，代码执行的不可预见性是系统架构设计面临的最大挑战。参赛选手提交的源代码可能包含死循环、超大内存分配、甚至针对宿主机的恶意系统调用。若采用传统单体架构，沙箱环境与业务逻辑通常运行在同一宿主机甚至同一进程空间内，这不仅极易引发安全穿透，还会导致单个恶意提交耗尽整体服务器算力，进而引发大面积的服务拒绝。因此，构建一个具备高度模块化、可扩展性、灵活性以及严格安全隔离机制的远程代码执行引擎与配套业务平台，已成为当前算法教育领域的核心诉求。

本报告基于当前主流的云原生开发标准与微服务架构规范，深入剖析并设计了一套针对中国算法竞赛环境量身定制的在线判题系统需求与架构蓝图。该系统底层依托Java生态中的Spring Boot与Spring Cloud微服务框架，前端采用Vue、TypeScript与Element Plus构建响应式用户界面，并深度整合了RabbitMQ、Redis、Elasticsearch、Alibaba Nacos与Sentinel等多种企业级高性能中间件，旨在实现全栈的模块化与极致的高可用性。为了充分满足日常算法教学、省市级模拟赛事以及全生命周期管控的多维度需求，本系统在架构与业务逻辑上被严格划分为了三个独立互不干扰的端点：用户端（面向参赛选手）、教练端（面向指导教师与机构）与管理员端（面向系统运维与赛务统筹）。这种三端分离的设计范式，不仅确保了权限边界的绝对清晰，更为后续各个业务域的独立水平扩展奠定了坚实的基础。

## 2. 核心架构设计与微服务领域模型
在线判题系统的业务逻辑异常繁杂，涵盖了用户会话管理、题库检索、赛事调度、代码提交流转、分布式判题以及实时结果推送等多个维度。为了彻底解决单体架构的痛点，本系统全面拥抱微服务架构（Microservices Architecture）理念，并依据领域驱动设计（Domain-Driven Design, DDD）的指导原则，将系统划分为多个高内聚、低耦合的独立微服务集群。这种架构设计确保了各个服务能够依据自身的资源消耗特征进行独立的部署与动态扩缩容。

在上述微服务矩阵中，基础设施层的支撑起到了决定性的作用。系统采用Alibaba Nacos作为全局的服务注册与动态配置中心，这使得开发与运维团队能够在不重启任何微服务实例的情况下，实时动态调整诸如数据库连接池大小、RabbitMQ队列权重等关键配置参数。服务间的同步通信则依托OpenFeign声明式客户端完成，同时结合负载均衡策略，确保流量在多个实例间均匀分布。

为应对复杂的分布式环境带来的运维挑战，系统深度集成了全栈可观测性（Full-Stack Observability）架构。具体而言，采用Apache SkyWalking进行分布式链路追踪，一旦发生前端接口响应缓慢的异常，运维人员可通过SkyWalking的拓扑图精准定位性能瓶颈是源于Gateway的转发延迟、某个微服务的内部运算阻塞，还是底层MySQL的慢查询。与此同时，Prometheus被引入用于实时抓取各微服务的JVM指标与自定义业务Metrics，并结合Grafana呈现可视化监控大屏，而Loki则负责对分布在多个Docker容器中的应用日志进行全局聚合与检索。这种全方位的监控体系，确保了系统在面对数十万并发访问时，依然能够维持极高的透明度与可控性。

## 3. 高并发流量治理与分布式调度策略
在大型算法竞赛（如省级NOIP模拟赛）的开赛瞬间，系统会面临极端的高并发读写流量。数以千计的选手会在同一秒内刷新页面获取题目描述，并在随后的短时间内频繁提交代码。若缺乏有效的流量治理与异步调度机制，底层数据库将在瞬间被击穿。

### 3.1 异步消息驱动与评测任务调度
为确保系统在极限并发场景下的非阻塞运行，核心代码提交流程采用了基于RabbitMQ的事件驱动架构（Event-Driven Architecture）。具体而言，当Submission Service接收到前端的代码提交请求后，它仅会在数据库中插入一条状态为“待评测（Pending）”的记录，随后立刻将包含源代码、题目ID、语言类型及时空限制的元数据封装为消息，发送至RabbitMQ特定的Exchange中，并向前端返回提交成功的响应。此举将原本可能耗时数秒乃至数十秒的同步等待时间压缩至几十毫秒。

后端的Judge Node集群作为消息的消费者，依据自身的算力负载情况，以异步拉取（Pull）或预取（Prefetch）的方式获取评测任务。然而，在分布式微服务架构中，如果工作节点（Worker）在获取消息后立即发送确认（ACK）信号并开始处理代码，一旦该节点在代码编译或运行期间发生服务器崩溃或内存溢出宕机，该条评测任务将永久丢失，导致用户端永远停留在“待评测”状态。为规避这一重大风险，系统在RabbitMQ的消费端强制关闭了自动确认机制，转而采用手动确认（Manual ACK）策略。只有当Judge Node在沙箱中完成代码运行、比对完所有测试用例输出，并将最终结果成功回写至MySQL数据库后，才会向RabbitMQ发送ACK信号。若节点意外中断连接，RabbitMQ会自动将未被ACK的消息重新入队，并路由至其他存活的健康节点，从而保证了评测任务的绝对可靠性与零丢失率。

### 3.2 数据库轮询补偿与一致性保障
尽管RabbitMQ提供了高度的可靠性，但在极端灾难场景下（例如消息队列集群整体不可用，或网络分区导致的脑裂现象），完全依赖消息中间件仍可能带来系统的单点脆弱性。为进一步提升架构的容错上限，系统设计了一套基于数据库的异步兜底补偿机制。

借鉴业界针对长耗时任务调度的架构演进思路，系统在数据库层面维护了每条提交记录的处理状态。一个具备弹性伸缩能力的补偿工作服务（Worker Service）会定期扫描数据库，寻找那些长时间停留在“处理中”状态且已超时的僵尸记录。为解决多个补偿节点同时轮询数据库可能引发的并发竞态条件与资源争抢问题，该模块采用了高级的SQL语法 `SELECT FOR UPDATE SKIP LOCKED`。这种基于拉取（Pull）模型的悲观锁机制，允许不同的Worker节点在查询时自动跳过已被其他节点锁定的行，从而高效、无冲突地并行拉取待处理记录。

### 3.3 三级缓存体系与实时通信机制
为应对高频率的读取请求（如获取题目详情、实时刷新赛事排行榜），系统构建了精密的三级缓存架构。第一级缓存（L1）采用Caffeine作为JVM进程内本地缓存，用于存储极度热点且变更频率极低的数据（如题目正文内容），此举直接消除了网络I/O开销；第二级缓存（L2）采用Redis作为分布式缓存集群，存储用户会话状态、赛事配置及排行榜数据，并通过布隆过滤器（Bloom Filter）与空值缓存策略有效防范缓存穿透攻击；第三级（L3）则为MySQL持久层，仅处理低频写入与缓存未命中时的查询请求。

在结果反馈机制上，本系统全面引入了基于WebSocket（或Socket.IO）的双向实时通信协议。当评测引擎得出最终结果并完成持久化后，会通过RabbitMQ的发布/订阅（Pub/Sub）模型，将结果广播至所有的WebSocket汇聚节点。相关节点会精准识别与该用户关联的TCP长连接，并将评测结果实时推送到前端Vue组件中，实现了页面无刷新的即时状态反转。

## 4. 判题引擎（RCE）与底层沙箱安全架构
在线判题系统的技术壁垒主要集中在远程代码执行引擎（RCE Engine）的设计上。系统必须在确保评测高效性的同时，建立起坚不可摧的安全防御体系，以防范任何企图破坏宿主机的操作。

### 4.1 基于Docker容器化的隔离机制
传统OJ沙箱多依赖基于 `ptrace` 系统调用的进程跟踪技术。然而，`ptrace` 效率较低，且难以防范利用某些特殊系统调用组合进行的内核级提权攻击。本系统采用基于Docker容器化的沙箱隔离方案，为代码的编译与运行提供一个完全独立、瞬态的执行环境。为了精确控制选手代码的资源消耗并防止其对宿主机造成影响，系统深入利用了Linux内核的核心特性：

1. **Cgroups (Control Groups)**：严格限制容器进程可使用的物理内存上限与CPU时间配额。当选手代码试图无限制申请内存时，Cgroups会在内核层面精准触发OOM强杀进程。
2. **Namespaces**：实现网络、进程号（PID）、挂载点与进程间通信的全面隔离。特别是网络隔离机制，确保了选手代码无法主动发起对外网络请求，彻底杜绝了反弹Shell的风险。
3. **Seccomp (Secure Computing Mode)**：系统在启动沙箱时会挂载严格的Seccomp BPF过滤器白名单，直接在内核态层面拦截如 `execve`, `clone` 等高危系统调用，仅放行 `read`, `write`, `exit` 等无害操作。任何企图创建子进程的行为都会被内核直接拒绝。

## 5. 赛事与训练分离架构及深度定制化赛制（ACM/IOI/OI）
为契合算法教育的真实场景，系统在架构设计上对“赛事（Contest）”与“训练（Training）”进行了严格的业务分离。训练模块注重日常的知识点巩固、随时提交与即时反馈，没有时间限制；而赛事模块则具有严格的生命周期管控，并且深度定制了三种核心赛制的判题与计分规则。

### 5.1 三大核心赛制（ACM, IOI, OI）规则深度适配
不同类型的比赛对评测反馈、子任务处理和最终排名的计算规则有着本质的区别，系统对这三种主流赛制提供了底层状态机的完整支持：

1. **ACM 赛制（ICP/CCPC 标准）**：
   - **评测反馈**：提交后立即返回完整结果（如 AC, WA, TLE 等）。没有“部分分”概念，题目只有通过（Accept）或未通过两种状态。
   - **计分与排名**：排名依据为“通过的题目总数”。在通过题数相同的情况下，依据“罚时（Penalty Time）”进行排序。每次错误的提交（如 WA, TLE）都会增加一定的罚时（通常为20分钟），且只有最终通过该题，该题的罚时才会计入总罚时中。
2. **OI 赛制（NOIP/CSP 标准）**：
   - **评测反馈**：比赛期间通常为“盲交模式（Blind）”，选手提交代码后仅能看到编译结果，无法获知测试点的通过情况和当前得分。所有提交将在比赛结束后统一并发评测。
   - **计分与排名**：强调“部分分（Partial Score）”机制。即使选手代码无法通过全部测试点，系统也会继续执行并累加通过测试点的分数。对于单道题目，最终得分通常以选手的最后一次有效提交为准。
3. **IOI 赛制（国际信息学奥林匹克标准）**：
   - **评测反馈**：结合了ACM的实时反馈与OI的部分分机制。选手提交后可以立即看到各个测试点和子任务的得分情况。
   - **计分与排名**：最终得分基于各个子任务（Subtask）的独立聚合。一个题目如果包含多个子任务，系统会跨越该选手对该题的所有提交历史，提取每个子任务获得的最高历史分数（Maximum Score across all submissions），并将这些最高分累加作为该题的最终得分。

### 5.2 子任务（Subtask）机制与依赖评测优化
近年来，NOI与CSP-J/S乃至IOI的考试题目广泛采用了Subtask（子任务）机制。竞赛规则严格规定：只有当某个子任务内包含的所有测试点全部正确通过时，选手才能获得该子任务对应的全部分数；若其中任意一个测试点失败，该子任务得分为0。

进一步地，系统实现了高级的“子任务依赖（Subtask Dependency）”评测优化算法。在实际竞赛中，子任务B的数据规模往往大于并包含子任务A。若选手代码无法通过子任务A，则其必然无法通过子任务B。系统支持设定依赖关系。当评测引擎检测到前置子任务失败时，会直接跳过后续关联子任务的运行，这一机制在大规模并发评测中极大地提升了吞吐量。

### 5.3 赛事评级基准线与算法化分析支持
作为面向中国竞赛环境的专业系统，平台内置了与CCF官方政策高度一致的数据分析引擎。依据CCF CSP-J/S技术委员会公布的评级规则，系统在教练端深度整合了配额计算模型。结合历史基准线与比例因子，科学预估出具备冲击“省一”潜力的核心选手名单。

### 5.4 题库生态：对标洛谷的难度评定体系
为了降低教练布置日常训练单的认知成本，并使学生能够直观地评估自身的算法水平，本系统的底层题库架构（Problem Domain）在难度定级上全面对标“洛谷（Luogu）”题库的经典难度分类标准。

平台不再使用含糊的“简单/中等/困难”三级划分，而是细化为与 CSP/NOIP 赛制学习路径高度吻合的 0~7 级难度阶梯。这套细化体系不仅可以帮助算法初学者从“入门”题目稳步过渡，也能为备战省队选拔（省选）及国家队选拔（NOI）的高阶选手提供精确的靶向训练题库。该难度值将直接体现在题库搜索、教练筛选组卷以及用户个人的能力雷达图中。

### 5.5 AI 诊断与智能调板推荐引擎 (AI-Powered Diagnostic & Recommender)
结合最新大语言模型（LLM）能力，平台在教练端与选手端均引入深度“学情提纯”与“智能题目召回”机制。由于平台直接调用公有云强大的 API（如 ChatGPT, 通义千问等），系统专门设计了轻量的 AI 防腐层与 Prompt 编排引擎，而不必在本地承受训练庞大模型的算力开销。

1.  **认知切片与易错点挖掘 (Pitfall Extraction)**：系统将选手最近时间段（教练可自定义，例如“过去两周”或“过去20次提交”）的代码（包含 AC 的低效解与 WA/TLE/RE 的失败代码）进行组装。借由预设好的 Few-Shot Prompt，指示大模型分析其失败的通用范式（例如：“状态转移方程边界溢出”、“指针越界”、“缺少记忆化搜索”）。
2.  **生成学习雷达图与诊断报告**：提取出来的结论会直接形成用户结构化的阶段性学情卡片，供教练端一目了然地定位每位特定学生的算法盲区，甚至提供“他哪里没听懂”的教学抓手。
3.  **基于细粒度标签的习题召回与推荐**：诊断结束的同时，系统会在题库内依循（多维知识点 + 难易舒适区 + 特定易错点标签）三组维度进行布尔检索与向量召回（Recall），精准推送 3~5 道“最值得练习的填缝类（Gap-filling）题目”给该名学生，构筑**测评->诊断->反馈->定推靶向训练**的极效闭环。
4.  **教练端：生成式 AI 辅助命题与自动打标**：当教练/管理员在系统后台录入或导入新题时，可以同时填写该题的**题解讲义 (Editorial Markdown)** 与**正解演示标程 (STD Code)**。录入保存前，教练可点击【AI 智能分析预打标】按钮。底层 `oj-ai` 会提取刚刚生成的题面、题解思路及正解逻辑，通过提示词工程喂给大语言模型。大模型不会直接写入数据库，而是自动吐出一组适配系统现有 `biz_tag` 知识树的标签 ID 数组。前端接收到该数组后，会在题目的**“知识点/易错点选取”下拉多选框（选项池）**中，将这些预判标签**自动高亮/选定为 Tag 药丸**。最终由教练肉眼审核（可随意拔除不严谨的误判标签或手动补充遗漏的候选标签）后统一采纳并入库，既避免了随意生成不受控的脏数据文本，又极大地降低了题库初始化的心智成本与重复劳动。

## 6. 系统概要设计 (High-Level Design)
本章节定义了整个OJ系统的宏观技术蓝图，明确软件架构风格及各领域模块的划分，并严格约束技术栈组件的发布版本，以确保在生产环境中的兼容性与稳定性。

### 6.1 软件架构与精确组件版本选型
系统采用典型的前后端分离与分布式微服务架构，确保各业务域的独立迭代与弹性扩容：
- **前端展示层**：基于 Vue 3.5.13 + TypeScript 5.7 构建。抛弃臃肿的单体前端，严格剥离为三个独立运行的SPA应用：用户端、教练端、管理端。使用 Element Plus 2.9 搭建企业级中后台界面，集成 Monaco Editor 0.52.0 (VS Code内核) 提供顶级代码编写体验。
- **网关与接入层**：使用 Spring Cloud Gateway 4.2.0 负责统一路由转发与全局JWT鉴权，结合 Alibaba Sentinel 1.8.8 实现接口维度的动态限流与熔断降级。
- **微服务业务层**：基于 Java 21 + Spring Boot 4.0.3 开发。严格遵循领域驱动设计(DDD)，配合 Spring Cloud 2025.1.1 拆解为多个高内聚微服务。
- **数据持久与缓存层**：MySQL 8.4.8 LTS 负责核心结构化数据存储，依靠MyBatis-Plus 3.5.9提供ORM支持；Redis 7.4.2 作为热点缓存与排行榜计算引擎；Elasticsearch 8.15.0 提供题目的全文高亮检索。
- **异步调度与消息层**：RabbitMQ 4.2.4 承担核心的判题请求削峰填谷与状态广播任务；XXL-JOB 2.4.2 负责定时结算竞赛结果与僵尸记录清理。

### 6.2 核心模块（微服务）划分

| 服务名称 (Service) | 功能边界与职责描述 |
| --- | --- |
| `oj-gateway` | 统一入口，负责HTTP协议转换、全局Token校验、防XSS过滤、跨域处理（CORS）与速率限制。 |
| `oj-user` | 处理选手端高并发业务，含注册登录（OTP校验）、个人主页、学情分析及错题本归档。 |
| `oj-manage` | 面向管理员与教练，提供多租户隔离的班级管理、批量导入、题库资产增删改查。 |
| `oj-problem` | 提供题面描述、测试数据包（Testcases）的上传解析，以及基于IK分词器的题目快速检索。 |
| `oj-training` | 负责无时间限制的日常题单（Training List）、支持将训练一键布置给多个班级、能力雷达图统计与训练进度追踪。 |
| `oj-contest` | 负责强管控赛事的生命周期。支持按班级集体分配赛事或个人独立报名，内部集成工厂模式，全面支撑 ACM、IOI、OI 三种独立赛制的榜单计算逻辑。 |
| `oj-submit` | 代码提交汇聚层，处理代码元数据入库，并将判题任务作为事件发布至RabbitMQ消息总线。 |
| `oj-judge` | RCE评测机集群（Worker节点）。基于手拉（Pull）模式从MQ获取任务，驱动底层Docker沙箱执行编译、运行与结果比对。 |
| `oj-ai` | **[新增]** 轻量级 AI 代理防护层。负责将用户历史提交代码与判题结果打包为 Prompt，请求外部大模型 API 进行易错点诊断，并基于诊断结果生成报告及个性化推题。 |

## 7. 完整数据库架构设计 (Complete Database Schema Design)
本系统数据库底层采用 MySQL 8.4.8，设计全面遵循领域驱动设计（DDD）及第三范式（3NF），并在此基础上针对OJ系统“重读轻写”、“海量日志”的特性进行了适当的反范式冗余优化（如JSON字段及聚合得分）。所有表统一采用 `utf8mb4` 字符集。

为支撑平台 SaaS 化运营，绝大多数核心业务表均包含 `tenant_id` 实现多租户逻辑隔离。以下为完整的数据表字典：

### 7.1 租户、用户与组织架构域 (Tenant, User & Organization Domain)
本域负责管理学校/机构（租户）、用户身份鉴权以及教练端的班级组织结构。

**表 7.1.1: sys_tenant (租户表)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 租户全局唯一标识 |
| name | VARCHAR(100) | NOT NULL | | 租户机构名称（如：XX中学） |
| domain_prefix | VARCHAR(50) | UNIQUE, NOT NULL | | 专属域名前缀（如：xxschool） |
| status | TINYINT | NOT NULL | 1 | 租户状态（0:停用, 1:正常） |
| create_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 记录创建时间 |

**表 7.1.2: sys_user (用户基础表)**
索引建议：`idx_tenant_username (tenant_id, username)`, `idx_email (email)`

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 用户全局唯一ID（雪花算法生成） |
| tenant_id | BIGINT | FK (sys_tenant.id) | | 所属租户ID |
| username | VARCHAR(50) | NOT NULL | | 登录账号 |
| password_hash | VARCHAR(255) | NOT NULL | | 密码哈希（BCrypt加密） |
| real_name | VARCHAR(50) | | NULL | 用户真实姓名/展示名 |
| email | VARCHAR(100) | | NULL | 邮箱（可用于OTP验证或找回密码） |
| role | TINYINT | NOT NULL | 0 | 角色（0:普通选手, 1:教练, 2:系统管理员） |
| rating | INT | NOT NULL | 1500 | 算法能力积分（类似Codeforces Rating） |
| status | TINYINT | NOT NULL | 1 | 账号状态（0:封禁, 1:正常） |
| create_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 注册时间 |

**表 7.1.3: biz_class (班级管理表 - 供教练端使用)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 班级ID |
| tenant_id | BIGINT | FK (sys_tenant.id) | | 所属租户ID |
| coach_id | BIGINT | FK (sys_user.id) | | 负责教练的用户ID |
| name | VARCHAR(100) | NOT NULL | | 班级名称（如：2024级竞赛提高班） |
| create_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**表 7.1.4: rel_user_class (用户班级多对多关联表)**
复合主键：`(user_id, class_id)`

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| user_id | BIGINT | FK (sys_user.id) | | 选手ID |
| class_id | BIGINT | FK (biz_class.id) | | 班级ID |
| join_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 加入班级的时间 |

### 7.2 核心题库与测评逻辑域 (Problem, Tag & Subtask Domain)
本域不仅管理题目内容，还深入支撑 OI 赛制的复杂子任务（Subtask）防漏洞评测依赖。为方便教研，难度系统深度对标洛谷。

**表 7.2.1: biz_problem (核心题库表)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 题目物理ID |
| tenant_id | BIGINT | NOT NULL | 0 | 租户ID（0代表系统公共题库，其他为私有） |
| display_id | VARCHAR(20) | NOT NULL | | 外部展示编号（如：P1001） |
| title | VARCHAR(255) | NOT NULL | | 题目主标题 |
| description | TEXT | | NULL | 题目背景与描述 (支持Markdown+MathJax) |
| io_format | TEXT | | NULL | 输入输出格式规范描述 |
| editorial_md | MEDIUMTEXT | | NULL | **[新增]** 官方题解讲义，通常由教练录入，包含解题思路和各种算法常数分析 |
| std_code | TEXT | | NULL | **[新增]** 标准答案程序 (Standard Program / STD)，不仅用于展示，也用于生成官方测试数据或作为参考标程 |
| sample_cases | JSON | | NULL | 题目界面的样例数据及解释 (数组格式) |
| difficulty | INT | NOT NULL | 0 | 难度评定（对标洛谷）：0:暂无评定, 1:入门, 2:普及-, 3:普及/提高-, 4:普及+/提高, 5:提高+/省选-, 6:省选/NOI-, 7:NOI/NOI+/CTSC |
| time_limit_ms | INT | NOT NULL | 1000 | 全局时间限制（毫秒，默认1s） |
| memory_limit_kb | INT | NOT NULL | 262144 | 全局空间限制（KB，默认256MB） |
| is_public | TINYINT | NOT NULL | 1 | 是否在题库中公开（比赛隐藏题设为0） |
| create_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**表 7.2.2: biz_tag & 表 7.2.3: rel_problem_tag (知识点标签及映射)**
注：`biz_tag` 需要支持“多维认知标签”，除普通的知识点（如图论）外，还需包含易错点标定（如“图的防重边处理”、“图的连通性特判”），以支持更精准的 AI 归因及题目推荐召回。

| 表名 | 字段名 | 数据类型 | 约束/注释 |
| --- | --- | --- | --- |
| biz_tag | id | BIGINT | PK, 标签ID |
| biz_tag | name | VARCHAR(50) | 标签名称 |
| biz_tag | type | TINYINT | 标签类型（0:基础知识点, 1:易错点/认知难点, 2:适用赛制） |
| rel_problem_tag | problem_id | BIGINT | FK (biz_problem.id) |
| rel_problem_tag | tag_id | BIGINT | FK (biz_tag.id), 联合主键(problem_id, tag_id) |

**表 7.2.4: biz_subtask (子任务逻辑表 - OI赛制核心)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 子任务ID |
| problem_id | BIGINT | FK (biz_problem.id) | | 关联的题目ID |
| score_weight | INT | NOT NULL | | 该子任务在题目中占的分值（如：20分） |
| dependency_id | BIGINT | | NULL | 依赖的前置子任务ID（若前置失败则跳过此项） |

**表 7.2.5: biz_testcase (测试用例表)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 测试点ID |
| subtask_id | BIGINT | FK (biz_subtask.id) | | 所属的子任务（如果是ACM模式，可以挂在默认Subtask下） |
| input_file | VARCHAR(255) | NOT NULL | | OSS中的输入文件对象Key（如 a.in） |
| output_file | VARCHAR(255) | NOT NULL | | OSS中的标准输出文件对象Key（如 a.out） |
| input_hash | VARCHAR(64) | | NULL | 文件内容的SHA-256防篡改校验码 |

### 7.3 日常训练与赛事域 (Training & Contest Domain)
为彻底分离两种业务形态，数据库从底层切割了赛事表与训练表，并引入了多对多的班级分配机制，使得一个训练或赛事能够同时下发给多个不同的班级。

**表 7.3.1: biz_training (日常训练/作业单)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 训练单ID |
| tenant_id | BIGINT | FK (sys_tenant.id) | | 归属租户ID |
| coach_id | BIGINT | FK (sys_user.id) | | 布置该任务的教练ID |
| title | VARCHAR(255) | NOT NULL | | 训练单名称（如：背包DP专项突破） |
| description | TEXT | | NULL | 训练要求说明 |
| create_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**表 7.3.2: rel_training_class (训练与班级关联表)**
复合主键：`(training_id, class_id)`

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| training_id | BIGINT | FK (biz_training.id) | | 训练单ID |
| class_id | BIGINT | FK (biz_class.id) | | 被布置该训练的班级ID |
| assign_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 布置作业的时间 |
*(注：配套有 rel_training_problem 表用于记录训练单内包含的 problem_id)*

**表 7.3.3: biz_contest (赛事生命周期表)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 赛事全局唯一ID |
| tenant_id | BIGINT | FK (sys_tenant.id) | | 举办方租户ID |
| title | VARCHAR(255) | NOT NULL | | 赛事名称（如：CSP-J 2024 第一轮模拟赛） |
| rule_type | ENUM | NOT NULL | 'OI' | 赛制严格限定：'ACM', 'IOI', 'OI' |
| start_time | DATETIME | NOT NULL | | 比赛正式开始时间 |
| end_time | DATETIME | NOT NULL | | 比赛结束时间 |
| is_blind | TINYINT | NOT NULL | 0 | OI赛制专属：是否开启盲交模式屏蔽排行榜 |

**表 7.3.4: rel_contest_class (赛事与班级关联表)**
复合主键：`(contest_id, class_id)`

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| contest_id | BIGINT | FK (biz_contest.id) | | 赛事ID |
| class_id | BIGINT | FK (biz_class.id) | | 被授权参加该赛事的班级ID |
*(注：除了按班级集体分配外，系统仍保留了 rel_contest_user 以支持个别选手的独立跨班报名，rel_contest_problem 则记录赛事包含的题目及A/B/C展示顺序)*

### 7.4 评测日志与判题流转域 (Submission Domain)
本域是系统中数据量增长最快的版块。采用三级分层日志记录每次提交的详细执行轨迹。

**表 7.4.1: biz_submission (主评测记录表)**
索引建议：`idx_user_contest (user_id, contest_id)`, `idx_problem (problem_id)`

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | VARCHAR(32) | PK | | 提交单号（雪花算法UUID，前端路由标识） |
| user_id | BIGINT | FK (sys_user.id) | | 提交代码的用户ID |
| problem_id | BIGINT | FK (biz_problem.id) | | 对应的题目ID |
| contest_id | BIGINT | | NULL | 如果是比赛提交，则记录赛事ID |
| language | VARCHAR(20) | NOT NULL | 'C++14' | 语言及编译器版本（如 C++14, Python3, Java） |
| code_content | TEXT | NOT NULL | | 选手提交的源代码正文 |
| status | VARCHAR(20) | NOT NULL | 'Pending' | 全局最终状态：Pending, Judging, AC, WA, TLE, MLE, CE, RE |
| score | INT | | 0 | 最终获得的总分 |
| time_cost_ms | INT | | 0 | 评测花费的最大CPU时间（毫秒） |
| memory_cost_kb | INT | | 0 | 评测消耗的最大物理内存（KB） |
| compiler_msg | TEXT | | NULL | 编译器返回的日志信息（用于CE报错展示） |
| submit_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 接收到代码的精准时间戳 |

**表 7.4.2: biz_submission_subtask (OI/IOI 赛制子任务得分表)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 记录ID |
| submission_id | VARCHAR(32) | FK (biz_submission.id) | | 关联的全局主提交单号 |
| subtask_id | BIGINT | FK (biz_subtask.id) | | 关联的子任务ID |
| status | VARCHAR(20) | NOT NULL | | 该批次子任务的综合判定（取最低测试点结果） |
| score | INT | NOT NULL | 0 | 该子任务获得的分数 |

**表 7.4.3: biz_submission_case (微观测试点执行明细)**
说明：此表数据量极大，在系统遇到性能瓶颈时，可考虑将此表从关系型数据库迁移至 MongoDB 或存储为 JSON LOB。

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 记录ID |
| submission_id | VARCHAR(32) | FK (biz_submission.id) | | 关联的全局主提交单号 |
| testcase_id | BIGINT | FK (biz_testcase.id) | | 运行的具体测试点ID |
| status | VARCHAR(20) | NOT NULL | | 单点状态（AC, WA, TLE 等） |
| time_cost_ms | INT | NOT NULL | 0 | 该点的单独运行时间 |
| memory_cost_kb | INT | NOT NULL | 0 | 该点的单独内存消耗 |

### 7.5 AI 学情诊断与推荐域 (AI Diagnostic & Recommendation Domain)
此域用于承接教练定期或主动发起的 AI 分析请求，持久化大语言模型（LLM）阶段性输出的结构化摘要，避免向公有大模型发起的重复 Token 计算。

**表 7.5.1: biz_ai_report (AI学情分析与诊断报告)**

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK, Auto Increment | | 报告分析单ID |
| user_id | BIGINT | FK (sys_user.id) | | 被诊断的学生ID |
| coach_id | BIGINT | FK (sys_user.id) | NULL | 触发此次分析的教练ID（如为系统周报自动跑批生成则为0） |
| time_range_start | DATETIME | NOT NULL | | 取样分析的起始时间段（如最近X天） |
| time_range_end | DATETIME | NOT NULL | | 取样分析的截止时间段 |
| raw_prompt | TEXT | | NULL | 向大模型发送的核心上下文组合（可选留存用于Debug回溯） |
| llm_summary | TEXT | NOT NULL | | AI 吐出的易错点归因解析与学习建议（格式化 Markdown） |
| pitfall_tags_json | JSON | | NULL | AI 鉴定出的弱点/易错点标签集合标定（如 `[54, 89]`，对应 `biz_tag.id`） |
| status | TINYINT | NOT NULL | 0 | 状态（0: 生成中, 1: 成功, 2: API超时失败） |
| create_time | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 报告生成时间 |

**表 7.5.2: rel_report_recommendation (AI针对性题目推流映射表)**
当生成 `biz_ai_report` 时，系统依据 `pitfall_tags_json` 召回题库中的相关题目保存至本表。

| 字段名 | 数据类型 | 约束 | 默认值 | 业务说明注释 |
| --- | --- | --- | --- | --- |
| report_id | BIGINT | FK (biz_ai_report.id) | | 关联的分析报告ID |
| problem_id | BIGINT | FK (biz_problem.id) | | 推荐的靶向巩固题目ID |
| recommend_reason | VARCHAR(255) | | NULL | 推荐理由（如：“专攻背包DP的边界溢出问题”） |

## 8. 系统详细设计 (Detailed Design)
本章深入探讨实现核心业务需求所需的具体算法、内部流转逻辑及前端界面交互细节。

### 8.1 内部逻辑：判题提交的异步流转时序 (Submission Workflow Sequence)
当选手点击“提交代码”时，系统内部将触发一条高可靠的异步通信链路：
1. **请求接收与入库**：用户前端通过HTTP发送代码。`oj-gateway` 鉴权后路由至 `oj-submit`。服务在 `biz_submission` 表中创建一条初始状态为 Pending 的记录。
2. **事件发布**：`oj-submit` 将包含 `submission_id`, `code`, `language`, `limits` 等元数据的事件推入 RabbitMQ 的 `Judge.Queue`，并立刻向前端返回 `submission_id`。
3. **任务消费与沙箱执行**：处于空闲状态的 `oj-judge` 节点（Worker池）主动拉取任务。Worker获取代码后，提取题目关联的测试用例文件。通过Docker API启动带有Seccomp配置的瞬态容器编译并运行代码。
4. **子任务逻辑结算**：Worker依次将输入注入沙箱，捕获标准输出并与标准答案比对。如果是OI/IOI赛制，Worker会聚合各个 testcase 的结果写入 `biz_submission_case`，取同一个 subtask 中的最低分写入 `biz_submission_subtask`，最后汇总总分。
5. **状态回写与持久化**：Worker将最终得分、资源消耗与状态持久化更新至主提交表 `biz_submission`。
6. **手动ACK与广播**：数据落库成功后，Worker向RabbitMQ发送手动确认（ACK）信号防止消息丢失。同时，触发WebSocket广播，前端Vue组件监听到事件后，更新页面的实时评测进度。

### 8.2 核心算法1：三大赛制的 Redis 排行榜算法 (Redis Leaderboard Implementation)
面对数万选手同场竞技的场景，依赖传统关系型数据库计算排行榜会导致灾难性的延迟。本系统依据三种赛制分别设计了基于 Redis 有序集合（Sorted Set）的排行榜计算策略：
1. **ACM 赛制排行榜**：
   - **复合分数设计**：利用 64 位整型（Long），高位存储通过的题目总数，低位存储总罚时（取反）。这样 Redis 在进行 `ZADD` 与 `ZREVRANGE` 降序排列时，通过题数多的自然排在前；题数相同时，罚时少的排在前。
2. **OI 赛制排行榜**：
   - **得分聚合**：系统累加该用户在比赛各题目的最后一次有效提交的分数。
   - **复合分数设计**：高位存储总得分，低位存储最后一次提交的时间戳（取反），确保同分情况下先提交完成的选手排名靠前。
3. **IOI 赛制排行榜**：
   - **得分聚合**：当有新提交产生时，后台会查询该题目下各子任务的历史最高分，并重新累加总分。将这一最新最高分与时间戳组合为复合分数写入 Redis ZSet 中，实现实时的 IOI 赛况打榜。

### 8.3 核心算法2：教练端代码查重算法 (Plagiarism Detection)
为防范学术不端，系统在教练端内嵌了代码防作弊引擎，参考并深度集成了类似 MOSS (Measure of Software Similarity) 的算法内核：
1. **噪音消除 (Noise Removal)**：首先利用词法分析器剥离代码中的所有注释、空格与无关格式，并将变量名、函数名统一替换为通用占位符（如将 `int myCount` 和 `int temp_sum` 均映射为 `V_INT`），以粉碎最初级的“改变量名”作弊。
2. **K-gram 分割**：将预处理后的代码符号流切分为长度固定的连续子串（K-grams）。
3. **Winnowing（指纹提取）算法**：对所有的 K-grams 计算哈希值。为了避免存储全量哈希导致内存爆炸，系统应用 Winnowing 算法，在一个滑动窗口（Window）中仅保留最小的哈希值作为该段代码的“结构指纹”。
4. **相似度比对**：计算两份代码的指纹集合交集，得出 Dice 系数（相似度百分比）。当相似度超过教练设定的阈值（如 85%）时，系统将触发警报，并在管理界面使用红色高亮并排对比两份代码的相似块。

### 8.4 界面与交互设计 (UI/UX)
前端交互设计旨在提供专业、沉浸且符合直觉的体验：
- **选手端 Web IDE**：为提供逼近本地客户端的编码体验，系统摒弃了简陋的普通文本框，深度集成了微软开源的 Monaco Editor。它为选手原生提供包括 C++, Java, Python 在内的60余种语言的精准语法高亮、智能代码提示（IntelliSense）、代码折叠以及多种IDE色彩主题（如深色的 VS Dark 或浅色主题）。支持多Tab页模式，方便选手在题目描述区与代码编辑区之间自由拖拽分屏布局。
- **教练端录题页面与标签选项池**：对于题目的“知识点”与“易错点”标定，系统严禁使用自由输入文本框，而是统一采用 Element Plus 的 `el-select` (Multiple) 下拉多选选项组或级联选择器（Cascader）。所有的候选标签均来源于后台 `biz_tag` 字典。当触发【AI智能分析预打标】后，AI 所倾向的选项将在前端选项池中被动态注入为已选中（Selected）的高亮状态。这赋予了教练（Human-in-the-loop）充分的人工干预能力：可以直观核对 AI 预选的标签，通过点击 “x” 剔除误判的药丸（Tag），也可手动展开下拉备选库补选遗漏项。
- **教练端数据大屏**：注重数据可视化。利用 ECharts 或 D3.js 渲染动态折线图（展示班级历次比赛平均分走势）与多维雷达图（展示学生在动态规划、图论等各项算法上的能力短板）。包含直观的“一键导入Excel组建班级”与拖拽式组卷的UI交互组件。
- **管理端基础设施监控面板**：UI重点突出“全局资源掌控感”。内置直观的服务器负载热力图与MQ队列堆积仪表盘。在应对流量洪峰时，管理员只需在可视化拓扑图上拖拉滑块，即可一键触发底层 K8s 集群动态扩展评测沙箱实例。
