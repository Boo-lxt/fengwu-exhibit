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

## 功能入口

- 用户：商品搜索与分类、商品详情、购物车结算、收货地址、订单、售后申请和评价。
- 商家：商品发布/编辑/上下架、商品图片上传、订单发货。
- 管理员：商品、订单、用户/商家、评价、售后和首页轮播管理。

前端在 `frontend/src/views` 中按页面拆分，`layouts`、`components`、`stores`、`api` 分别放角色布局、复用组件、状态和请求代码。商品图片上传后保存在后端工作目录的 `uploads` 文件夹；请勿清理该文件夹，否则已发布商品的图片会失效。

如果你之前已经创建过数据库，不必重新删除或导入数据库。后端使用 `ddl-auto: update`，启动 MySQL profile 时会补充新增的商品商家归属和订单收货地址字段；新数据库则直接执行 `database/schema.sql`。

## 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | admin | Admin@123 |
| 商家 | merchant | Merchant@123 |
| 普通用户 | customer | User@123 |
