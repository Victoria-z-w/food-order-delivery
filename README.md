# 餐饮点餐系统

完整的餐饮点餐解决方案，包含微信小程序（uni-app）、Spring Boot 后端 API，UI 1:1 还原 `food-delivery-h5` 高保真原型。

## 项目结构

```
food-order-mini/
├── shop-server/          # Spring Boot 3 后端 API
├── food-order-miniapp/   # uni-app 小程序（unibest 脚手架）
├── food-delivery-h5/     # H5 高保真原型（UI 参考）
├── shop-admin/           # Vue3 管理后台 (Semi UI Vue)
├── sql/
│   └── database.sql      # 数据库初始化脚本
└── README.md
```

## 技术栈

| 模块 | 技术 |
|------|------|
| 小程序 | uni-app + Vue3 + TypeScript + Pinia + unibest |
| 后端 | Spring Boot 3 + Java 17 + MyBatis Plus + JWT |
| 数据库 | MySQL 8 |

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+ / pnpm 9+

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < sql/database.sql
```

默认连接：`localhost:3306/food_order`，用户名 `root`，密码 `123456`（以 `shop-server/src/main/resources/application.yml` 为准）。

### 2. 启动后端

```bash
cd shop-server
mvn spring-boot:run
```

服务地址：`http://localhost:8080`

### 3. 启动小程序（H5 预览）

```bash
cd food-order-miniapp
pnpm install
pnpm dev:h5
```

浏览器访问控制台输出的地址（默认 `http://localhost:9000`）。

### 4. 启动管理后台

```bash
cd shop-admin
npm install
npm run dev
```

访问 http://localhost:5173，默认账号 `admin` / `admin123`

### 5. 启动微信小程序

```bash
cd food-order-miniapp
pnpm dev:mp
```

用微信开发者工具打开 `food-order-miniapp/dist/dev/mp-weixin` 目录。

## 联调配置

小程序 API 地址在 `food-order-miniapp/env/.env.development`：

```
VITE_SERVER_BASEURL = 'http://localhost:8080'
```

H5 开发时后端需已启动；微信小程序需在开发者工具中勾选「不校验合法域名」。

## 默认账号

| 类型 | 账号 | 密码 |
|------|------|------|
| 管理后台 | admin / merchant / kitchen / rider | admin123 |

顾客端使用浏览器打开 H5。开发环境会模拟顾客登录。后台按角色看到不同菜单：

| 角色 | 账号 | 能做的事 |
|------|------|----------|
| 平台管理员 | admin | 商家、订单监督、退款争议 |
| 商家 | merchant | 本店菜单、接单/拒单、分配骑手、审核退款 |
| 后厨 | kitchen | 本店待制作、制作中、待取餐 |
| 骑手 | rider | 接受任务、取餐、送达 |

订单按固定顺序流转：待付款 → 待接单 → 待制作 → 制作中 → 待分配 → 待骑手接单 → 待取餐 → 配送中 → 已送达 → 顾客确认完成。未接单不能制作，未出餐不能派单，未取餐不能送达。

如果数据库是之前导入的，执行一次升级脚本，不要重新导入整库：

```bash
mysql -u root -p food_order < sql/course-flow.sql
```

## 核心 API

### 小程序端 `/api/*`

| 模块 | 接口 |
|------|------|
| 认证 | `POST /api/auth/wx-login` |
| 用户 | `GET /api/user/profile` |
| 商品 | `GET /api/products`, `GET /api/products/{id}`, `GET /api/products/search` |
| 购物车 | `GET/POST/PUT/DELETE /api/cart` |
| 订单 | `POST/GET /api/orders`, `POST /api/orders/{id}/pay` |
| 地址 | `GET/POST/PUT/DELETE /api/addresses` |
| 收藏 | `GET/POST/DELETE /api/favorites/{productId}` |
| 门店/Banner | `GET /api/stores`, `GET /api/banners` |

### 管理端 `/api/admin/*`

| 模块 | 接口 |
|------|------|
| 登录 | `POST /api/admin/auth/login` |
| 仪表盘 | `GET /api/admin/dashboard/stats` |
| CRUD | products / categories / orders / users / coupons / banners / stores |

所有接口均带完整 JavaDoc 注释，详见 `shop-server` 源码。

## 小程序页面

| Tab/页面 | 路径 | 说明 |
|----------|------|------|
| 首页 | pages/index/index | Banner、分类、推荐商品 |
| 点餐 | pages/menu/menu | 左右分栏点餐 |
| 订单 | pages/orders/orders | 订单列表与筛选 |
| 我的 | pages/me/me | 个人中心 |
| 商品详情 | pages/product/detail | SKU 规格、加购 |
| 购物车 | pages/cart/cart | 结算入口 |
| 确认订单 | pages/checkout/checkout | 地址、支付、下单 |
| 下单成功 | pages/order/success | 订单进度 |
| 搜索 | pages/search/search | 商品搜索 |

## 测试数据

数据库已预置：2 家门店、8 个分类、30 个商品、3 个 Banner、5 张优惠券。

## 支付说明

当前为开发环境 mock 支付，调用 `POST /api/orders/{id}/pay` 直接标记已支付。生产环境需接入微信支付。
