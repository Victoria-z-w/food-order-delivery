# Shop Server - 餐饮点餐后端

Spring Boot 3 后端服务，为微信小程序和管理后台提供 REST API。

## 技术栈

- Java 17
- Spring Boot 3.2
- Spring Security + JWT
- MyBatis Plus
- MySQL 8
- Redis（可选）

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -proot < ../sql/database.sql
```

### 2. 启动服务

```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`

### 3. 默认账号

| 类型 | 账号 | 密码 |
|------|------|------|
| 管理后台 | admin | admin123 |
| 小程序 | 任意 code | mock 登录 |

## API 文档

### 小程序 API (`/api/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/wx-login | 微信登录 |
| GET | /api/user/profile | 用户资料 |
| GET | /api/categories | 分类列表 |
| GET | /api/products | 商品列表 |
| GET | /api/products/{id} | 商品详情 |
| GET | /api/products/search | 搜索商品 |
| GET/POST/PUT/DELETE | /api/cart | 购物车 CRUD |
| POST/GET | /api/orders | 创建/列表 |
| GET | /api/orders/{id} | 订单详情 |
| POST | /api/orders/{id}/cancel | 取消订单 |
| POST | /api/orders/{id}/pay | 支付订单 |
| POST | /api/orders/{id}/confirm | 确认收货 |
| GET/POST/PUT/DELETE | /api/addresses | 地址 CRUD |
| GET/POST/DELETE | /api/favorites/{productId} | 收藏 |
| GET | /api/coupons | 优惠券列表 |
| GET | /api/user/coupons | 我的优惠券 |
| GET | /api/banners | Banner 列表 |
| GET | /api/stores | 门店列表 |

### 管理后台 API (`/api/admin/*`)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/admin/auth/login | 管理员登录 |
| GET | /api/admin/dashboard/stats | 数据概览 |
| CRUD | /api/admin/products | 商品管理 |
| CRUD | /api/admin/categories | 分类管理 |
| GET/PUT | /api/admin/orders | 订单管理 |
| GET | /api/admin/users | 用户管理 |
| CRUD | /api/admin/coupons | 优惠券管理 |
| CRUD | /api/admin/banners | Banner 管理 |
| CRUD | /api/admin/stores | 门店管理 |

## 认证

请求头携带 JWT Token：

```
Authorization: Bearer <token>
```

## 目录结构

```
src/main/java/com/foodorder/
├── common/          # 通用组件
├── config/          # 配置类
├── controller/
│   ├── api/         # 小程序接口
│   └── admin/       # 管理后台接口
├── dto/             # 请求/响应 DTO
├── entity/          # 实体类
├── mapper/          # MyBatis Mapper
├── security/        # JWT 安全
├── service/         # 业务逻辑
└── util/            # 工具类
```
