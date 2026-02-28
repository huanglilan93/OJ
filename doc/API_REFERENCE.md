# 面向中国算法竞赛环境的微服务 OJ 系统 - 核心 API 接口参考文档

> 本文档负责定义各端点（前端 Vue3 SPA）与后端微服务之间的 RESTful JSON 通讯契约。

---

## 1. 全局约定与数据通信规范

### 1.1 基础路径寻址 (Base URL)
微服务网络均不允许外部跨域直连，所有请求**必须**发往全局统一认证网关 (`oj-gateway`) 暴露的 8080 端口。
标准请求格式为：`http://{host}:8080/api/{微服务路由前缀}/{实体类名}/{操作名}`

### 1.2 全局统一返回结构 (Result<T>)
为了规范不同客户端的数据解析逻辑，无论接口操作成功与否，后端总会抛出结构固定的 JSON 包装体返回格式（如遇致命崩溃则抛出对应 HTTP Status Code，但业务级错误一律由 `code` 承载）：

```json
{
  "code": 200,          // 业务状态码：200 表示成功，500 系统异常，其他代表对应业务错误
  "message": "Success", // 提示语：错误时通常包含人机可读的具体异常提醒
  "data": { ... }       // 请求成功时实际承载的有效载荷体 (Payload)
}
```

---

## 2. 核心题库与内容域 (oj-problem)
> 负责所有的题目管理、子任务/测试点挂载、以及底层知识点/易错点标签池的存取。
> **微服务路由匹配缀**: `/api/problem`

### 2.1 题目模型实体管理 (Problem)

#### 2.1.1 获取核心公开题目列表 (带倒排分页)
- **URL**: `/api/problem/problem/list`
- **Method**: `GET`
- **Query Params**:
  - `page` (Integer, 选填, 默认 1) - 页码
  - `size` (Integer, 选填, 默认 20) - 每页数量
  - `keyword` (String, 选填) - 支持对 `title` 即题面标题的模糊搜索
- **Success Response**: 
```json
{
  "code": 200,
  "message": "Success",
  "data": [
    {
      "id": "1",
      "displayId": "P1001",
      "title": "A+B Problem (多测篇)",
      "difficulty": 1,
      "timeLimitMs": 1000
    }
  ]
}
```

#### 2.1.2 拉取单题详情大字段 (含Markdown背景、题解及标程)
- **URL**: `/api/problem/problem/detail/{id}`
- **Method**: `GET`
- **描述**: 此接会自动带回关联题目内部隐藏的大字段如 `description`, `ioFormat`, `editorialMd` (题解) 与 `stdCode` (标程)。
- **Success Response**: (标准 Result 体)

#### 2.1.3 教练/管理端新增题目
- **URL**: `/api/problem/problem/add`
- **Method**: `POST`
- **Content-Type**: `application/json`
- **Body**: Problem JSON (不需要传 id，由系统后端自增/雪花下发)。包含题面描述、时空封顶值及官方解答资产等。

### 2.2 领域标签库池 (Tag & rel_problem_tag)

#### 2.2.1 拉取全局可用选项池 (知识树/易错点集)
- **URL**: `/api/problem/tag/options`
- **Method**: `GET`
- **描述**: 用于前端 Vue `el-select` 或者 `Cascader` 药丸组件渲染基础词典数据。将按照 Tag 的 `type` 字段 (0: 基础知识点, 1: 易错认知点) 回传不同树结构。

#### 2.2.2 操作某题挂载新标签
- **URL**: `/api/problem/rel-problem-tag/bind`
- **Method**: `POST`
- **Query Params**:
  - `problemId` (Long, 必填)
  - `tagIds` (List<Long>, 必填) - 一组将被原子级覆盖绑定到该题目身上的签体

---

## 3. 智能学情分析与推荐服务 (AI Diagnostics & Recommend)
> 属于题库微服务 `oj-problem` 或新建隔离微服务的拓展集，暴露关于大语言模型针对单个选手的薄弱点分析落库查询接口。

### 3.1 LLM 错因诊断报告管理 (AI Report)

#### 3.1.1 获取指定学生近期生成的系统级分析报告
- **URL**: `/api/problem/ai-report/latest/{userId}`
- **Method**: `GET`
- **描述**: 直接用于在教练大盘前端绘图（Echarts 雷达图），提取字段内 `pitfallTagsJson` 易错点占比。
- **Success Response Data (Payload)**:
```json
{
  "id": "1309",
  "userId": 42,
  "timeRangeStart": "2026-02-14T00:00:00",
  "timeRangeEnd": "2026-02-28T00:00:00",
  "llmSummary": "经过代码分析，发现该同学在「状态转移方程」构建上具备良好直觉，但在多组数据测评时经常由于「缺少 memset 清空上一轮脏数据」导致偶发性 WA。",
  "pitfallTagsJson": "[12, 19]" // "多测未清空"、"状态转移错误" 等对应字典 ID
}
```

### 3.2 靶向题目推荐流 (Recommendation)

#### 3.2.1 拉取错因定点推送专练单
- **URL**: `/api/problem/report-recommendation/flow/{reportId}`
- **Method**: `GET`
- **描述**: 依据指定的 `reportId`，拉出当时模型或向量引擎联排算出的包含 `recommendReason` 的专属习题组。
- **Success Response Data (Payload)**:
```json
[
  {
    "problemId": "2099",
    "problemTitle": "数字三角形 (多测进阶版)",
    "recommendReason": "此题与你频繁出错的代码极其类似，专门考察了多组测试数据的数组边界与状态清零情况，建议巩固！"
  }
]
```

---

_（文档更新时间：2026-02-28，更多模块如评测日志 `oj-judge` 正在接入中...）_
