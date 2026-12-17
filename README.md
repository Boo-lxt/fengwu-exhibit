# 风物匠在线展销系统

Vue + Spring Boot + MySQL 前后端分离项目，包含管理员、商家和普通用户三种角色。

## Windows / IDEA 运行

1. 安装 JDK 21、Maven、Node.js 和 MySQL。
2. 在 Navicat 中打开并执行 `database/schema.sql`。
3. 使用 IDEA 打开项目根目录并加载 `backend/pom.xml`。
4. 在 `ExhibitApplication` 运行配置中设置 Active profiles 为 `mysql`。
5. 设置 `DB_PASSWORD` 为本机 MySQL 密码；如用户名不是 `root`，再设置 `DB_USERNAME`。
6. 启动后端后，在 IDEA 终端运行：

```powershell
cd frontend
npm install
npm run dev
```

7. 浏览器访问 `http://localhost:5173`。

## 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | admin | Admin@123 |
| 商家 | merchant | Merchant@123 |
| 普通用户 | customer | User@123 |
