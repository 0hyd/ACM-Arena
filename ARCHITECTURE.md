# 开发约定

## 数据库设计

| 表名 | 负责人 | 存什么 |
|---|---|---|
| `users` | 陈阳 | 账号、昵称和角色 |
| `problems` | 蒋明祖 | 题面、资源限制和发布状态 |
| `problem_cases` | 蒋明祖 | 每道题的公开样例和隐藏用例 |
| `submissions` | 凌莉琪 | 谁提交了哪道题、代码和判题结果 |

字段和 SQL 由各表负责人设计。

## 会话与权限

[权限配置](backend/src/main/java/com/acmarena/security/SecurityConfig.java)已就绪，登录和数据归属校验待实现。

- 前端同域请求 `/api`。登录前发 `OPTIONS /api/auth/login`，每次 POST 把 `XSRF-TOKEN` Cookie 的最新值放进 `X-XSRF-TOKEN` 请求头。令牌失效时重新获取。
- 后端登录后更新会话编号，保存用户编号和角色，退出时清除会话。单实例重启后需重新登录。
- 登录响应的 `role` 对应 Spring Security 权限名。学生 `STUDENT` → `ROLE_STUDENT`，管理员 `ADMIN` → `ROLE_ADMIN`。
- 学生只能查看已发布的题面和公开样例。用两个学生账号互查，确认看不到对方的提交。未登录返回 401，权限不足或令牌无效返回 403。

## 协作流程

1. 从最新 `main` 拉功能分支，例如 `feature/problem-detail`。
2. 先和调用方确定参数及返回值，更新 [README 示例](README.md#页面和接口)，再分头开发。
3. 按[自测要求](AGENTS.md#功能开发完成后合并前自测)验证，在合并请求里写清改动和结果，请队友检查。
