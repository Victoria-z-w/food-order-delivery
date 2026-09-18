# 餐饮点餐管理后台

Vue 3 + TypeScript + Axios + Semi UI Vue 管理后台，对接 `shop-server` 后端 API。

## 技术栈

- Vue 3 + TypeScript + Vite
- [Semi UI Vue](https://semi-ui-vue.netlify.app/) (`@kousum/semi-ui-vue`)
- Axios + Pinia + Vue Router
- ECharts 数据图表

## 快速启动

```bash
# 1. 确保后端已启动 (http://localhost:8080)
cd ../shop-server
mvn spring-boot:run

# 2. 启动管理后台
cd shop-admin
npm install
npm run dev
```

访问 http://localhost:5173

## 默认账号

| 账号 | 密码 |
|------|------|
| admin | admin123 |

## 功能模块

- 数据概览（统计卡片 + ECharts 图表）
- 商品管理（CRUD + SKU）
- 分类管理
- 订单管理（状态流转）
- 用户管理
- 优惠券营销
- 门店管理
- Banner 管理
- 系统设置

## API 代理

开发环境通过 Vite 代理 `/api` → `http://localhost:8080`
