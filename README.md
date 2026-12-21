# ACM-Arena

**首版验收**　管理员发布 A+B。学生提交三次，一错两对。刷新后有三条记录，刷题榜只算一道题，按通过题数从高到低排名。

[开发环境](#开发环境) · [对外接口](#对外暴露接口) · [内部接口](#内部接口) · [数据库与权限](ARCHITECTURE.md)

## 分工

| 负责人 | 负责内容 |
|---|---|
| 陈阳 | 公共配置、账号、登录和刷题榜 |
| 蒋明祖 | 题库、测试用例和发布 |
| 凌莉琪 | 代码提交、沙箱判题和历史记录 |
| 吴佳成 | 登录、发题、题库、答题（含结果和记录）和排行榜页面 |
| 刘志峰 | 准备题目、用例、正确解和错误解，验收首版 |

## 开发环境

后端用 JDK 17 和 Maven 3.9.x。当前可检查构建，业务服务还不能启动。

- macOS 在仓库根目录运行 `sh backend/check-env.sh`，Windows 在 `backend/` 运行 `mvn verify`。
- 本地默认用 [dev](backend/src/main/resources/application-dev.yml)，端口 `8080`。按 [.env.example](backend/.env.example) 在 IDE 填写数据库配置，文件不会自动加载。
- [公共配置](backend/src/main/resources/application.yml) · [生产配置](backend/src/main/resources/application-prod.yml) · [部署模板](deploy/compose.yaml) · [协作流程](ARCHITECTURE.md#协作流程)

## 目录

后端是[单模块 Maven 工程](backend/pom.xml)，源码在 `backend/src/main/java/com/acmarena/`。

```text
apis/        对外接口声明
domain/      query 查询条件、dto 传输数据、vo 页面数据
modules/     auth、user、ranking、problem、submission、judge
security/    权限
config/      配置
common/      公共工具和异常
```

[接口声明和模块分层](backend/src/main/java/com/acmarena/apis/README.md)

## 页面和接口

### 对外暴露接口

以下是前后端约定。列表返回数组，示例只列一项。POST 请求见[会话与权限](ARCHITECTURE.md#会话与权限)。

| 谁能用 | 接口 | 前端显示 | 返回示例 |
|---|---|---|---|
| 无需登录 | `POST /api/auth/login` | 小林 · 学生 | `{"nickname":"小林","role":"STUDENT"}` |
| 已登录 | `POST /api/auth/logout` | 返回登录页 | HTTP 204，无正文 |
| 已登录 | `GET /api/problems` | 1001 · A+B · 已通过 | `[{"problemId":1001,"title":"A+B","solved":true}]` |
| 已登录 | `GET /api/problems/{problemId}` | 题面、样例、时间和内存限制 | 见下方 |
| 已登录 | `GET /api/rankings` | 第 1 名 · 小林 · 1 题 | `[{"rank":1,"nickname":"小林","solvedCount":1}]` |
| 学生本人 | `POST /api/submissions` | 提交 #503 · 排队中 | `{"submissionId":503,"status":"PENDING"}` |
| 学生本人 | `GET /api/submissions/{submissionId}` | 通过 | `{"submissionId":503,"problemId":1001,"status":"AC"}` |
| 学生本人 | `GET /api/submissions?problemId=1001` | 本人记录，最新在前 | `[{"submissionId":503,"problemId":1001,"status":"AC"}]` |
| 仅管理员 | `POST /api/admin/problems` | 第 1001 题已发布 | `{"problemId":1001}` |

**请求参数**

- 登录传 `username`、`password`。
- 提交传 `problemId`、`code`。
- 发题沿用下面的字段，去掉 `problemId`，加上 `standardCode` 和 `hiddenCases`。隐藏用例格式同 `samples`。

#### 题目详情示例

```json
{
  "problemId": 1001,
  "title": "A+B",
  "description": "输入两个整数 A 和 B，输出它们的和。",
  "timeLimitMs": 1000,
  "memoryLimitMB": 128,
  "samples": [{"input": "1 2", "output": "3"}]
}
```

#### 判题结果

`PENDING` 排队中、`RUNNING` 运行中，继续查询。收到以下结果后停止。

`AC` 通过 · `WA` 答案错误 · `CE` 编译错误 · `RE` 运行错误 · `TLE` 超时 · `MLE` 超内存 · `JUDGE_ERROR` 系统异常

### 内部接口

模块间直接调用 Service，不开放 HTTP 路径。

| 内部方法（暂定） | 调用方 → 提供方 | 传入 | 返回或处理 |
|---|---|---|---|
| `currentUser` | 题库、提交 → 账号 | 当前会话 | 用户编号、角色 |
| `trialJudge` | 题库 → 判题 | 标准解、全部用例、资源限制 | 返回试判结果。通过才发题，试判不计榜 |
| `getJudgeData` | 判题 → 题库 | 题号 | 全部用例、时间和内存限制 |
| `enqueueJudge` | 提交 → 判题 | 提交编号、题号、语言、代码 | 安排异步判题 |
| `finishSubmission` | 判题 → 提交 | 提交编号、最终状态、完成时间 | 保存结果，重复通知不覆盖最终状态 |
| `listAccepted` | 排名 → 提交 | 无 | 正式通过的学生编号和题号 |
| `getSolvedIds` | 题库 → 排名 | 当前用户编号、当页题号 | 已通过的题号 |
