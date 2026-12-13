# My Express（民驿物流）

一个前后端分离的 **快递物流管理系统**，采用 Spring Cloud 微服务架构，覆盖「用户下单 → 快递员取件 → 干线运输 → 快递员派件」的完整物流业务闭环，并提供管理端对机构、快递员、司机、车辆、运输线路的运营管理。

---

## 项目总览

本工作区由多个独立的仓库/子项目组成：

| 目录 | 说明 | 技术栈 |
| --- | --- | --- |
| `my-express/` | 后端：Spring Cloud 微服务（多 Maven 模块） | Java 17 / Spring Boot 3.3.5 / Spring Cloud 2023.0.1 / Spring Cloud Alibaba 2023.0.1.0 |
| `my-express-user-end/` | 用户端：寄件、下单、物流追踪 | 微信小程序（原生，glass-easel） |
| `courierEnd/` | 快递员端：取件、派件、个人中心 | uni-app（Vue + Pinia） |
| `driverEnd/` | 司机端：运输任务、个人中心 | uni-app（Vue + Pinia） |
| `my-express-manager-end/` | 管理端：机构 / 快递员 / 司机 / 车辆 / 线路管理 | Vue 3 + Vite + Element Plus + Pinia + Tailwind CSS 4 + 高德地图 |
| `xxl-job/` | 分布式任务调度中心（源码引入的 xxl-job 镜像） | XXL-JOB |

---

## 后端架构（my-express/）

### 模块划分

每个业务域采用 `api / domain / service` 三层拆分：

- **api**：Feign 客户端接口与传输对象，供其他服务调用
- **domain**：实体与数据模型
- **service**：业务逻辑实现（Controller + Service + Mapper）

| 业务域模块 | 职责                                      |
| --- |-----------------------------------------|
| `my-express-oms` | 订单服务：下单、订单管理                            |
| `my-express-user` | 用户服务：用户信息、登录                            |
| `my-express-courier` | 快递员服务（快递员登录，CRUD，取派件任务）                 |
| `my-express-driver` | 司机服务                                    |
| `my-express-organ` | 机构服务（网点 / 营业部）                          |
| `my-express-scope` | 区域服务范围                                  |
| `my-express-base` | 基础服务（车辆、地址簿的CRUD）                       |
| `my-express-carriage` | 运费计价服务 （运费计算）                           |
| `my-express-transport` | 运输服务（运输任务、线路）                           |
| `my-express-dispatch` | 调度服务（XXL发车，MQ到站流转）                      |
| `my-express-admin` | 管理员服务 ：登录功能                             |
| `my-express-common` | 公共模块（功能配置,常量,公共DTO实体枚举异常VO，全局异常处理器,工具包） |
| `my-express-gateway` | API 网关（路由、JWT 鉴权、CORS）                  |
| `my-express-bootstrap` | 聚合启动模块（弃用）                              |

面向各端的 **BFF（Web）服务**：

| 模块 | 服务对象 | 主要内容 |
| --- | --- | --- |
| `my-express-web-user-service` | 用户端小程序 | 登录鉴权、地址簿、下单、物流轨迹、OSS 签名 |
| `my-express-web-courier-service` | 快递员端 | 快递员登录、取派件任务 |
| `my-express-web-driver-service` | 司机端 | 司机登录、运输任务 |
| `my-express-web-manager-service` | 管理端 | 后台鉴权、机构 / 快递员 / 司机 / 车辆 / 线路管理 |

### 服务端口

| 服务 | 注册名 | 端口 |
| --- | --- | --- |
| 网关 | `gateway-service` | 8080 |
| 快递员 Web | `courier-web-service` | 8100 |
| 司机 Web | `driver-web-service` | 8101 |
| 管理端 Web | `manager-web-service` | 8102 |
| 用户 Web | `user-web-service` | 8103 |
| 调度服务 | `dispatch-service` | 8104 |
| 管理员服务 | `admin-service` | 8105 |
| 基础服务 | `base-service` | 8107 |
| 运费服务 | `carriage-service` | 8092 |
| 快递员服务 | `courier-service` | 8093 |
| 司机服务 | `driver-service` | 8094 |
| 订单服务 | `oms-service` | 8095 |
| 机构服务 | `organ-service` | 8096 |
| 范围服务 | `scope-service` | 8097 |
| 运输服务 | `transport-service` | 8098 |
| 用户服务 | `user-service` | 8099 |

### 网关路由（8080）

| 路径前缀 | 目标服务 |
| --- | --- |
| `/manager/**` | `manager-web-service` |
| `/user/**`（StripPrefix=1） | `user-web-service` |
| `/driver/**` | `driver-web-service` |
| `/courier/**` | `courier-web-service` |

### 核心技术栈

- **基础**：Java 17、Spring Boot 3.3.5、Spring Cloud 2023.0.1、Spring Cloud Alibaba 2023.0.1.0
- **注册 / 配置中心**：Nacos（`127.0.0.1:8848`）
- **持久层**：MyBatis-Plus 3.5.12 + MySQL 8.x
- **鉴权**：JJWT 0.12.6（网关统一校验 + 各 Web 服务拦截器）
- **服务调用**：OpenFeign + OkHttp + Spring Cloud LoadBalancer
- **任务调度**：XXL-JOB（调度中心 8081，执行器通讯端口 9998）
- **第三方**：阿里云 OSS（图片存储）、高德地图（地理编码 / 地图展示）、TinyID（分布式 ID，`localhost:9999`）
- **工具**：Hutool、Lombok、SLF4J
- **其他中间件**（按 Nacos 共享配置按需启用）：Redis、MongoDB、Neo4j

### 配置管理约定

- 已**移除所有 `bootstrap.yaml`**，统一通过 `application.yml` 中的 `spring.config.import` 加载 Nacos 共享配置：
  - `feign-common.yaml`、`mybatis-plus-common.yaml`、`redis-common.yaml`、`mongo-common.yaml`、`neo4j-common.yaml`
- 各服务的个性化配置位于对应 `*-service` 模块的 `src/main/resources/application.yml`（另有 `application-local.yml` 本地环境配置）

---

## 前端说明

### 用户端（my-express-user-end/，微信小程序）

页面：首页、登录、寄件（`send` / `form`）、地址簿、我的订单、订单详情、物流轨迹（`track`）。

### 快递员端（courierEnd/，uni-app）

TabBar 三大模块：**取件**（取件列表 → 取件详情 → 取件成功）、**派件**（派件列表 → 派件详情 → 完成）、**我的**。

### 司机端（driverEnd/，uni-app）

TabBar 两大模块：**运输**（运输任务列表 → 任务详情 → 完成）、**我的**。

### 管理端（my-express-manager-end/，Vue 3）

页面：`login`、`dashboard`、`organ`（机构 + 服务范围）、`courier`（快递员 + 负责区域）、`driver`、`truck`、`line`（运输线路）。

启动方式：

```bash
cd my-express-manager-end
npm install
npm run dev     # 开发
npm run build   # 生产构建
```

---

## 快速开始

### 环境要求

- JDK 17、Maven
- Node.js 20+（管理端要求 ^22.18.0 || >=24.12.0）
- MySQL、Nacos（127.0.0.1:8848，账号 nacos/nacos）
- 微信开发者工具（用户端）、HBuilderX（uni-app 两端）
- 可选：Redis、MongoDB、Neo4j、XXL-JOB Admin、TinyID 服务

### 后端编译

```bash
cd my-express
mvn compile -T 1C -Dmaven.test.skip=true
```

> 项目编译规范：禁止默认附加 `clean`；必须使用 `-T 1C` 并行参数与 `-Dmaven.test.skip=true`。

### 启动顺序建议

1. 启动 Nacos，并导入共享配置（`feign-common.yaml`、`mybatis-plus-common.yaml` 等）
2. 启动各业务微服务（如 `oms`、`user`、`courier`、`driver`、`transport`、`dispatch` 等）
3. 启动各 Web 服务（`web-user`、`web-courier`、`web-driver`、`web-manager`）
4. 启动网关 `my-express-gateway`（8080）
5. 启动前端（管理端 `npm run dev`；小程序 / uni-app 端通过对应工具运行，请求统一走网关）

---

## 仓库信息

| 仓库 | 远程地址 | 分支 |
| --- | --- | --- |
| 后端 | `gitee: computer114514/my-express-java` | develop |
| 用户端 | `gitee: computer114514/my-express-user-end` | develop |
| 快递员端 | `gitee: computer114514/my-express-courier-end` | develop |
| 司机端 | `gitee: computer114514/my-express-driver-end` | develop |
| 管理端 | `github: computer114514/my-express-manager-end` | develop |
| XXL-JOB | `gitee: mirrors/xxl-job`（镜像） | master |
