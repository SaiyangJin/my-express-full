---
trigger: always_on
alwaysApply: true
---

```markdown
# My Express 项目上下文 (AI-Optimized)

## 1. 技术基线
- **后端**: Java 17 / Spring Boot 3.3.5 / Spring Cloud Alibaba 2023.0.1.0 / Nacos / MyBatis-Plus 3.5.12 / MySQL 8.x
- **前端**: Vue3+Vite+Pinia+TailwindCSS4 (管理端) / uni-app (快递员&司机端) / 微信小程序原生 (用户端)
- **中间件**: Redis / XXL-JOB / TinyID / 阿里云OSS / 高德地图API

## 2. 后端模块映射 (`my-express/`)
> ⚠️ 所有业务模块强制 `api`(Feign/DTO) / `domain`(实体) / `service`(实现) 三层分包，跨服务调用仅通过 api 模块。

| 模块 | 端口 | 核心职责 |
| :--- | :--- | :--- |
| gateway | 8080 | API网关、JWT统一鉴权、路由分发 |
| oms | 8095 | 订单生命周期、下单、状态流转 |
| transport | 8098 | 运输任务、线路管理、车辆调度 |
| dispatch | 8104 | XXL-JOB执行器、运输计划定时任务 |
| carriage | 8092 | 运费计价引擎 |
| web-*-service | 8100-8103 | BFF聚合层（user/courier/driver/manager四端专属） |
| user/courier/driver | 8099/8093/8094 | 人员信息、登录认证、权限校验 |
| organ/scope | 8096/8097 | 网点机构、区域服务范围 |
| base | 8107 | 车辆、地址簿、通用基础数据 |
| common | - | 全局异常、通用工具、响应封装 |

## 3. 核心约束
- **配置**: ❌禁用 bootstrap.yaml；✅用 `spring.config.import` 加载 Nacos 共享配置
- **编译**: `mvn compile -T 1C -Dmaven.test.skip=true`（禁止默认clean）
- **ID生成**: 全局唯一ID必须通过 TinyID (localhost:9999)，禁用自增/UUID
- **鉴权**: 网关校验JWT → Header注入用户信息 → BFF拦截器解析 → 业务服务免校验
- **前端请求**: 统一走网关8080，前缀 `/manager/**` `/user/**` `/driver/**` `/courier/**`

## 4. 前端仓库对照
| 端 | 目录 | 关键模块 |
| :--- | :--- | :--- |
| 管理端 | `my-express-manager-end/` | login, dashboard, organ, courier, driver, truck, line |
| 用户端 | `my-express-user-end/` | send/form, address, orders, track |
| 快递员端 | `courierEnd/` | pickup(取件), delivery(派件), profile |
| 司机端 | `driverEnd/` | transport(运输任务), profile |
```

rest of the rule content