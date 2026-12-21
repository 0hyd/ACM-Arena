# 接口与实现

| 接口声明 | Controller 位置（相对 `modules/`） |
|---|---|
| `AuthApis` | `auth/controller/AuthController` |
| `RankingApis` | `ranking/controller/RankingController` |
| `ProblemApis` | `problem/controller/ProblemController` |
| `AdminProblemApis` | `problem/controller/AdminProblemController` |
| `SubmissionApis` | `submission/controller/SubmissionController` |

以查询第 1001 题为例，以下类均待开发。

1. `ProblemApis` 声明 `queryProblem(problemId)`，返回 [ProblemVO](../../../../../../../README.md#题目详情示例)。
2. `ProblemController` 实现该接口，接收 HTTP 请求，调用 `service/ProblemService.getProblem`。
3. `service/impl/ProblemServiceImpl` 通过 `mapper/ProblemMapper.selectById` 取题，检查发布状态，将 `entity/ProblemDO` 转成页面数据。

按 Controller、Service、Mapper 的顺序，查单条用 `query/get/select`，查列表用 `query/list/select`，新增用 `add/save/insert`。查询条件超过两个时封装成 Query。
