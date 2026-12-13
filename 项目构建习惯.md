# My Express 后端开发范式与约定

> 本文档描述 `my-express` 这个传统 Spring Cloud 后端项目的开发范式，目标是让另一个项目的 AI/开发者能快速理解并模仿本项目的代码风格。
>
> 标记说明：
> - **【约定】**：推荐遵循，项目里大多数代码如此。
> - **【现状】**：项目当前如此，但不一定是最佳实践。
> - **【建议】**：新代码可以改进的方向。
>
> 注意：项目是逐步演进的，存在少量不一致；文中会明确标出，不要盲目照抄。

---

## 0. 项目定位

- 前后端分离的快递物流管理系统：用户下单 → 快递员取件 → 干线运输 → 快递员派件。
- 后端是 Spring Cloud 微服务 + BFF 架构：
  - 核心业务服务：oms / user / courier / driver / organ / scope / base / carriage / transport / dispatch / admin。
  - BFF（Web）服务：web-user / web-courier / web-driver / web-manager。
  - 网关：gateway（Spring Cloud Gateway / WebFlux）。
  - 公共模块：common。
  - 聚合启动：bootstrap（README 中标记为“弃用”）。
- 技术栈：Java 17、Spring Boot 3.3.5、Spring Cloud 2023.0.1、Spring Cloud Alibaba 2023.0.1.0。
- 注册/配置中心：Nacos。
- 服务调用：OpenFeign + OkHttp + Spring Cloud LoadBalancer。
- 持久层：MyBatis-Plus + MySQL；organ 用 Neo4j；scope 用 MongoDB；缓存用 Redis + Caffeine。
- 消息：RabbitMQ。
- 调度：XXL-JOB；定时任务：`@Scheduled`。
- 鉴权：JJWT，自定义网关 + BFF 拦截器，不使用 Spring Security。
- 分布式事务：Seata（`@GlobalTransactional`，AT 模式 `undo_log`）。
- 文档：Knife4j / springdoc OpenAPI 3。
- 工具：Lombok、Hutool、SLF4J。
- 配置：**已移除所有 `bootstrap.yaml`**，统一用 `spring.config.import` 加载 Nacos 共享配置。

---

## 1. 模块与包结构

### 1.1 Maven 多模块

每个业务域采用 `api / domain / service` 三层：

```
my-express-<domain>/
  my-express-<domain>-api        # Feign 接口 + 对外契约（依赖 domain）
  my-express-<domain>-domain     # DTO、枚举、异常枚举（不依赖 service）
  my-express-<domain>-service    # Controller、Service、Entity、Mapper、Config、MQ、Job
```

BFF 模块是单模块：

```
my-express-web-<client>-service/
  controller/       # Spring MVC Controller
  service/          # Service 接口
  service/impl/     # Service 实现，调 Feign 聚合
  vo/               # 面向该客户端的 VO
  interceptor/      # JWT 拦截器
  config/           # MVC 配置
```

公共模块：

```
my-express-common/
  dto/              # 跨服务/公共 DTO（如 CoordinateDTO、BaseInfoDTO）
  vo/               # 公共 VO（如 BasePageVO、TreeVO、BaseLoginVO）
  entity/           # 公共实体（如 OutboxEntity、ResponseEntity）
  enums/            # BaseEnum、BaseExceptionEnum、BaseException
  exception/        # MyException、MyWebException、ConverterException
  handler/          # GlobalExceptionHandler
  config/           # FeignConfig、MvcConfig、Redis/Rabbit/Redisson/Cache/XxlJob 配置
  interceptor/      # TokenInterceptor、FeignInterceptor
  filter/           # ThreadLocalCleanupFilter
  rabbit/           # CacheListener、CustomizedCacheListener、消息 DTO
  aop/              # RedisFusingAop、MysqlReadWriteRouterAop
  utils/            # HolderUtil、JwtUtil、RedisUtil、GenerateIdUtil、MysqlRouterThreadLocalUtil
  constant/         # RabbitMqConstant、OutboxConstant
  properties/       # JwtProperties、OssProperties
  mapper/           # OutboxMapper 等公共 Mapper
  mysql/            # CustomizedRoutingDatasource、DataSourceConfig
  annoations/       # 自定义注解（注意：包名就是拼写错误的 annoations，不要随意改）
```

### 1.2 包名规范

- 根包：`com.github.computer114514`
- 业务域：`com.github.computer114514.<domain>`，如 `oms`、`base`、`transport`、`courier`、`driver`、`organ`、`scope`、`user`、`carriage`、`admin`、`dispatch`。
- 分层包：
  - `api.feign`：Feign 接口
  - `domain.dto`：DTO
  - `domain.enums`：枚举/异常枚举
  - `service.controller`
  - `service.service`
  - `service.service.impl`
  - `service.entity`
  - `service.mapper`
  - `service.repository`（Neo4j / Mongo）
  - `service.config`
  - `service.mq`
  - `service.job`
  - `service.timer`
  - `service.converter` / `service.convert`（转换器，项目里两种都有）
- BFF 包：`com.github.computer114514.<client>` 或 `com.github.computer114514.web.<client>`，下分 `controller`、`service`、`service.impl`、`vo`、`interceptor`、`config`。
- common 包：`com.github.computer114514.common.<layer>`。

### 1.3 命名后缀

| 类型 | 后缀/命名 | 示例 |
|---|---|---|
| Controller | `XxxController` | `TruckController`、`OrderWebController` |
| Service 接口 | `XxxService` | `TruckService`、`OrderService` |
| Service 实现 | `XxxServiceImpl` / `XxxImpl` | `TruckServiceImpl`、`CourierTaskImpl` |
| Mapper | `XxxMapper` | `TruckMapper`、`WayBillMapper` |
| Entity | `XxxEntity` | `TruckEntity`、`OrderEntity` |
| DTO | `XxxDTO` / `XxxRequestDTO` | `TruckDTO`、`BasePageRequestDTO` |
| VO | `XxxVO` | `TruckVO`、`OrderDetailVO` |
| Feign | `XxxFeign` | `BaseFeign`、`TransportFeign` |
| 枚举 | `XxxEnum` | `OrderStatusEnum`、`OrganTypeEnum` |
| 异常枚举 | `XxxExceptionEnum` | `OrderExceptionEnum`、`OrganExceptionEnum` |
| 配置 | `XxxConfig` / `XxxProperties` | `FeignConfig`、`JwtProperties` |
| 监听器 | `XxxListener` | `CourierTaskListener`、`ArriveFreightPlanListener` |
| 任务 | `XxxJob` / `XxxTimer` | `TruckPlanJob`、`consumeMessageTimer` |
| 转换器 | `XxxConverter` | `ScopeConverter` |
| 工具 | `XxxUtil` | `HolderUtil`、`RedisUtil` |

---

## 2. 分层职责与依赖方向

- **Controller**：只做 HTTP 参数绑定、校验、调用 Service、返回 DTO/VO/`ResponseEntity`；不写业务逻辑、不直接访问 Mapper。
- **Service 接口 + 实现**：业务逻辑、事务、缓存、MQ、跨服务 Feign 调用。
- **Mapper/Repository**：数据访问；MySQL 用 MyBatis-Plus，organ 用 Neo4j Repository，scope 用 MongoTemplate/Repository。
- **Entity**：数据库映射对象，只存在于 service 层，**不直接返回给前端**。
- **DTO**：跨服务/跨层传输对象，放在 `domain.dto`（公共的放 `common.dto`）。
- **VO**：BFF 面向客户端的展示对象，放在 BFF 的 `vo` 包。
- **API 模块**：Feign 接口 + 共享 DTO；其他服务只能通过 Feign 调它，不能直连数据库。
- **BFF**：聚合多个 Feign 调用，做 DTO → VO 转换；通常不直接连数据库。
- **依赖方向**：
  - `api` → `domain`
  - `service` → `api` + `domain` + `common`
  - BFF → `api` + `domain` + `common`
  - `domain` 不依赖 `service`，也不依赖 Web/基础设施（尽量）。
  - `common` 不依赖任何业务域。
- 跨服务只走 `*-api` 的 Feign/DTO；不要跨库、跨服务直接访问 Mapper/Entity。

---

## 3. 统一响应与分页

### 3.1 自定义 `ResponseEntity`

项目没有用 Spring 的 `org.springframework.http.ResponseEntity`，而是自定义了：

`com.github.computer114514.common.entity.ResponseEntity<V>`

```java
@Data
public class ResponseEntity<V> {
    private int code;
    private String msg;
    private V data;

    public static <M> ResponseEntity<M> success(M object) { ... }
    public static ResponseEntity<Void> success() { ... }
    public static <M> ResponseEntity<M> error(String msg) { ... }      // code=500
    public static <M> ResponseEntity<M> error(String msg, int code) { ... }
}
```

【约定】

- BFF Controller 统一返回 `ResponseEntity<T>`：
  ```java
  @PostMapping("/getPrice")
  public ResponseEntity<PriceVO> getPrice(@RequestBody @Valid GetPriceVO vo) {
      return ResponseEntity.success(orderService.getPrice(vo));
  }
  ```
- 成功：`ResponseEntity.success(data)` 或 `ResponseEntity.success()`；`code=200`。
- 失败：抛 `MyWebException` / `MyException`，由 `GlobalExceptionHandler` 统一转成 `ResponseEntity.error(...)`；不要手动返回错误对象。

【现状/重要不一致】

- **核心服务 Controller 常直接返回 DTO / VO / void / List / boolean**，不使用 `ResponseEntity`：
  - `TruckController` 返回 `void` / `TruckDTO` / `BasePageDTO<TruckDTO>`；
  - `OrderController` 返回 `void` / `OrderDTO` / `BasePageVO<OrderDTO>`；
  - `OrganController` 返回 `List<BaseNodeDTO>` / `OrganDTO` / `void`；
  - `TransportController`、`CourierController` 同样多为原生返回。
- 但异常仍然由全局处理器包装成 `ResponseEntity`，所以核心服务存在“成功裸 DTO、失败包装体”的混合契约。
- 【建议】新写 **BFF** 接口一律用 `ResponseEntity<T>`；新写**核心服务对内接口**（Feign 消费）沿用裸 DTO，因为 Feign 的 `Decoder`/`ErrorDecoder` 已经统一处理错误；不要在同一控制器里混用两种风格。

### 3.2 分页

- 请求：`BasePageRequestDTO`
  ```java
  private Integer pageSize;  // @NotNull
  private Integer pageNum;   // @NotNull
  ```
- 响应 DTO：`BasePageDTO<T>`
  ```java
  private Long count;
  private List<T> list;
  ```
- 响应 VO：`BasePageVO<T>`，字段同上，BFF 使用。
- 【约定】核心服务返回 `BasePageDTO`，BFF 返回 `BasePageVO`。
- 【现状】存在混用：如 oms 的 `OrderService.getPage` 返回 `BasePageVO<OrderDTO>`；新增代码跟随所在模块的现有风格。

### 3.3 登录/用户基础模型

- `BaseInfoDTO`：`id`、`account`、`name`、`phone`、`image`
- `BaseInfoVO`：字段同上
- `BaseLoginVO<T>`：
  ```java
  private String token;
  private T infoVO;
  ```
- 各端扩展：`UserBaseInfoDTO` / `CourierBaseInfoDTO` / `DriverBaseInfoDTO` extends `BaseInfoDTO`；VO 同理。
- `TreeVO`：`id`、`label`、`List<TreeVO> children`（递归树）
- `NodeTreeVO`：`label`、`children`、`bid`、`parentBid`（建树中间结构）
- `CoordinateDTO`：`longitude`、`latitude`（`@NotNull`）

---

## 4. 异常体系与全局异常处理

### 4.1 异常类型

- `MyException extends RuntimeException`：系统级异常；字段 `code`、`msg`、`status`、`exception`。
- `MyWebException extends RuntimeException`：业务级异常；字段 `code`、`msg`、`status`。
- 构造函数支持：
  - `new MyWebException(SomeExceptionEnum.XXX)`
  - `new MyWebException(code, msg)`
  - `new MyException("msg", e)`
- `BaseEnum`：
  ```java
  Integer getCode();
  String getValue();
  ```
- `BaseExceptionEnum extends BaseEnum`：额外 `Integer getStatus();`
- 每个业务域一个异常枚举，如 `OrderExceptionEnum`、`OrganExceptionEnum`、`TruckExceptionEnum`、`CourierTaskExceptionEnum`，实现 `BaseExceptionEnum`，可带 `@JsonCreator getByCode`。

### 4.2 全局异常处理器

`com.github.computer114514.common.handler.GlobalExceptionHandler`

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(MyWebException.class)            // 业务异常
    public ResponseEntity<Void> handleMyWebException(...)

    @ExceptionHandler(MyException.class)               // 系统异常
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Void> handleMyException(...)

    @ExceptionHandler(MethodArgumentNotValidException.class) // 参数校验
    public ResponseEntity<Void> handleMethodArgumentNotValidException(...)

    @ExceptionHandler(ExpiredJwtException.class)       // JWT 过期
    public ResponseEntity<Void> handleExpiredJwtException(...)

    @ExceptionHandler(RuntimeException.class)          // 兜底
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Void> handleRuntimeException(...)

    @ExceptionHandler({FeignException.class, DecodeException.class}) // Feign 解码/转发异常
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Void> handleDecodeException(...)
}
```

【现状/HTTP 状态码约定】

| 异常 | HTTP 状态 | body `code` | 说明 |
|---|---:|---:|---|
| `MyWebException` | 200 | 业务 code | 业务错误也返回 200，前端看 body code |
| `MyException` | 500 | 500 | 系统错误 |
| `MethodArgumentNotValidException` | 200 | 400 | 参数校验错误 |
| `ExpiredJwtException` | 200 | 401 | 登录过期 |
| `RuntimeException` | 500 | 500 | 未知系统错误 |
| `FeignException` / `DecodeException` | 500 | 500 或 cause 的 code | 解包 Feign cause |

【约定】

- 业务错误抛 `MyWebException`，系统/基础设施错误抛 `MyException`；不要返回 `null` 或错误字符串。
- 校验失败交给 `MethodArgumentNotValidException` 处理器，不要在每个 Controller 里手写 try/catch。

---

## 5. DTO / VO / Entity / 校验

### 5.1 放置位置

| 类型 | 位置 | 用途 |
|---|---|---|
| Entity | `service.entity` | 数据库映射；不返回前端 |
| DTO | `domain.dto` / `common.dto` | Service 入参/出参、跨服务契约 |
| Request DTO | `domain.dto` | 带校验注解的请求体 |
| VO | BFF `vo` | 面向客户端的响应 |
| 公共 VO | `common.vo` | 分页、登录、树、基础信息 |
| Feign DTO | `domain.dto`（api 模块依赖 domain） | 跨服务传输 |

### 5.2 Lombok 约定

常用组合：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XxxDTO { ... }
```

- DTO/VO/Entity 普遍使用 `@Data` + `@Builder`。
- Entity 建议同时保留 `@NoArgsConstructor` + `@AllArgsConstructor`（MyBatis-Plus/Jackson 需要无参构造），参考 `CourierTaskEntity`。
- `@Builder` **不会带上父类字段**；如果子类需要继承父类字段进 Builder，用 `@SuperBuilder`，并且父类也要 `@SuperBuilder`。
  - 【现状】`OrderEntity` import 了 `SuperBuilder` 但实际用的是 `@Builder`，父类 `BaseEntity` 的 `createTime/updateTime` 不在 builder 里。
- 不要用 `@Builder` 构造带必填校验的对象后假设校验自动生效；`@NotNull` 等只在 Controller 的 `@Valid` 时触发。

### 5.3 参数校验

- 请求体：`@RequestBody @Valid XxxRequestVO`
- 路径/查询参数：Controller 类上加 `@Validated`，参数上写 `@NotNull` / `@NotBlank` / `@Min` 等。
  ```java
  @RestController
  @RequestMapping("/base/truck")
  @Validated
  public class TruckController {
      @GetMapping("/{truckId}")
      TruckDTO getByTruckId(@PathVariable("truckId") @NotNull(message = "truckId不能为空") Long truckId) { ... }
  }
  ```
- 【现状】部分 BFF Controller 没加 `@Validated`（如 `OrderWebController`），简单参数校验可能不生效；新代码按上述约定加。
- 常用注解：`@NotNull`、`@NotBlank`、`@NotEmpty`、`@Min`、`@Valid`。
- 接口文档注解：`@Schema`、`@Tag`、`@Operation`、`@Parameter`、`@ParameterObject`（BFF 使用较多）。

### 5.4 转换

- 简单字段拷贝：`BeanUtil.copyProperties(source, Target.class)`（Hutool）或 `BeanUtils.copyProperties(source, target)`（Spring）。
- 复杂/需要集中管理的转换：新建 `XxxConverter`（如 `ScopeConverter`），不要让 Controller 里堆链式取值。
- `BeanUtil.copyProperties` 默认是浅拷贝；嵌套可变对象要手动深拷贝。

---

## 6. 枚举规范

### 6.1 基础接口

```java
public interface BaseEnum {
    Integer getCode();
    String getValue();
}
```

- 业务状态/类型枚举实现 `BaseEnum`。
- 异常枚举实现 `BaseExceptionEnum`（额外 `getStatus()`）。
- 常见枚举：`OrderStatusEnum`、`OrderQueryTypeEnum`、`WaybillStatusEnum`、`TruckStatusEnum`、`TruckTypeEnum`、`DriverStatusEnum`、`CourierTaskStatusEnum`、`CourierTaskTypeEnum`、`CourierOnDutyEnum`、`OrganTypeEnum`、`FreightRuleTypeEnum`、`RedisFusingCounterStatusEnum`。

### 6.2 持久化与 JSON

- MyBatis-Plus：在 `code` 字段上加 `@EnumValue`，数据库存 code。
- JSON 输出：
  - 默认 Jackson 输出枚举 **name**；
  - 需要输出 code 的枚举加 `@JsonValue` 到 `getCode()`，并用 `@JsonCreator` 提供 `getByCode(Integer)`。
  - 参考 `FreightRuleTypeEnum`。
- Query/Path 参数：项目注册了 `QueryParamConverterFactory`，把 `String` 按 `getCode()` 转成任意 `BaseEnum` 实现；在 `MvcConfig.addFormatters` 中注册。
  ```java
  public class QueryParamConverterFactory implements ConverterFactory<String, BaseEnum> {
      public <T extends BaseEnum> Converter<String, T> getConverter(Class<T> targetType) {
          return source -> { ... 按 getCode() 匹配 ... };
      }
  }
  ```
- 【建议】新枚举：
  - 实现 `BaseEnum`；
  - 加 `@EnumValue`；
  - 提供 `getByCode`；
  - 需要 JSON code 时加 `@JsonValue` / `@JsonCreator`；
  - 不要在业务代码里 switch `getValue()` 字符串，直接 switch 枚举常量。

---

## 7. 持久层

### 7.1 MySQL / MyBatis-Plus

- Mapper：
  ```java
  @Mapper
  public interface TruckMapper extends BaseMapper<TruckEntity> { ... }
  ```
- Service：
  ```java
  @Service
  public class TruckServiceImpl extends ServiceImpl<TruckMapper, TruckEntity>
          implements TruckService { ... }
  ```
- 查询/更新：`lambdaQuery()`、`lambdaUpdate()`、`LambdaQueryWrapper`、`LambdaUpdateWrapper`。
- 实体注解：
  - `@TableName("truck")`
  - `@TableId(type = IdType.ASSIGN_ID)`（雪花 ID，主流）
  - `@TableLogic`（逻辑删除，如 `TruckEntity`、`DriverEntity`、`CourierEntity`、`FreightRuleEntity`、`TransportTaskEntity`）
  - `@TableField(fill = FieldFill.INSERT / INSERT_UPDATE)`（部分实体如 `AdminEntity`、`DriverEntity`）
  - 部分实体继承 `BaseEntity`（`createTime/updateTime`），部分自己声明时间字段；跟随所在模块现有实体。
- 自定义 SQL：注解 + Java 文本块：
  ```java
  @Select("""
      SELECT id, biz_type AS bizType, ...
      FROM message_outbox
      WHERE status = 0
      """)
  List<OutboxEntity> selectPending(@Param("limit") int limit);
  ```
- 复杂条件用 `LambdaQueryWrapper`，避免手写列名。
- 分页：MyBatis-Plus `Page` + `BasePageDTO/BasePageVO`。

### 7.2 Neo4j（organ / transport）

- 节点实体：`@Node("AGENCY")`、`@Id @GeneratedValue`、`@Node` 子类继承 `BaseNodeEntity`。
- Repository：`interface AgencyRepository extends BaseRepository<AgencyNodeEntity, Long>`；`BaseRepository<T, ID> extends Neo4jRepository<T, ID>`。
- Service：`IServiceImpl<M extends BaseRepository<T,Long>, T extends BaseNodeEntity> implements IService<T>`，`AgencyServiceImpl/TTCServiceImpl/OTCServiceImpl` 继承它。
- 不要用 MySQL 的 Mapper 方式访问 Neo4j。

### 7.3 MongoDB（scope）

- 文档：`@Document(collection = "organ_scope")`、`@MongoId`、`GeoJsonPolygon`、`@GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)`。
- 访问：`MongoTemplate` 或 `MongoRepository`；`Geometry` 相关操作集中在 service 层。
- 不要把 Mongo 的 `GeoJsonPolygon` 暴露到 Controller；转成 `CoordinateDTO`。

### 7.4 Redis / Redisson

- `RedisTemplate<String, Object>`、`StringRedisTemplate`；序列化器在 `RedisConfig` 配置。
- Redisson：`RedissonClient`，用于分布式锁、布隆过滤器。
- Key 命名示例：
  - `freight:startOrganId:endOrganId`
  - `freight_A2B_keys`
  - `organStats:<organId>`
  - `lock:<key>`
  - `StatsService`（布隆过滤器）
- 不要直接拼裸 key，能在常量/方法里集中就集中。

### 7.5 读写分离

- `@ReadOnly` 注解 + `MysqlReadWriteRouterAop`：
  - AOP 在方法执行前 `MysqlRouterThreadLocalUtil.saveRead()`，finally `remove()`；
  - `CustomizedRoutingDatasource.determineCurrentLookupKey()` 返回 `"read"`/`"write"`；
  - `DataSourceConfig` 配置主从 DataSource。
- 【现状/注意】`ReadOnly` 注解目前没有 `@Retention(RetentionPolicy.RUNTIME)`，Spring AOP 的 `@annotation` 可能匹配不到；新项目要用读写分离，记得补上 RUNTIME 保留策略。
- `ThreadLocalCleanupFilter` 也会兜底清理 `HolderUtil` 和 `MysqlRouterThreadLocalUtil`。

### 7.6 ID 生成

- 主流：MyBatis-Plus `@TableId(type = IdType.ASSIGN_ID)` 雪花 ID（如 `TruckEntity`、`WaybillEntity`、`CourierTaskEntity`）。
- TinyID：vendored 模块 `tinyId/`，`GenerateIdUtil` 通过 HTTP 调 TinyID 获取全局 ID；不是所有实体都接入了 TinyID。
- 【约定】新实体沿用所在模块的 `@TableId` 配置，不要在一个模块里混用两套 ID 生成方式。

---

## 8. Web / Spring MVC 约定

### 8.1 Controller

```java
@RestController
@RequestMapping("/base/truck")
@Validated
public class TruckController {

    @Resource
    private TruckService truckService;

    @PostMapping("/create")
    void createTruck(@RequestBody @Valid TruckDTO truckDTO) {
        truckService.createTruck(truckDTO);
    }

    @GetMapping("/{truckId}")
    TruckDTO getByTruckId(@PathVariable("truckId") @NotNull(message = "truckId不能为空") Long truckId) {
        return truckService.getByTruckId(truckId);
    }
}
```

- 【约定】
  - `@RestController` + `@RequestMapping`；
  - 类上 `@Validated` 触发简单参数校验；
  - `@RequestBody @Valid` 触发 DTO 校验；
  - 依赖注入用 `@Resource`（Controller/Service 常见）或 `@RequiredArgsConstructor` + `final`（较新的类/Job 常见），两种并存；
  - 路径风格 `/<domain>/<resource>`，如 `/base/truck`、`/transport/waybill`、`/order`；
  - BFF 路径按客户端前缀：`/auth/login`、`/order/...`、`/oss/sign`、`/manager/...`、`/courier/...`、`/driver/...`。
- 【现状】BFF Controller 返回 `ResponseEntity<T>`；核心 Controller 多返回裸 DTO/void。
- 【建议】新代码不要在 Controller 里写业务逻辑、不要直接调 Mapper、不要返回 Entity。

### 8.2 拦截器 / Filter / MVC 配置

- `TokenInterceptor implements HandlerInterceptor`：抽象基类，持有 `JwtProperties`、白名单、`inWhiteList()`、抽象 `preHandle`/`checkToken`。
- 各 BFF：
  - `UserTokenInterceptor`：`/user/**`，解析 JWT，`holderUtil.save(userBaseInfoDTO)`；
  - `ManagerTokenInterceptor`：`/manager/**`；
  - `CourierInterceptor`：`/courier/**`；
  - `DriverInterceptor`：`/driver/**`。
- `FeignInterceptor implements HandlerInterceptor`：下游服务从 `base-info` 头恢复 `HolderUtil`。
- `MvcConfig implements WebMvcConfigurer`：注册 `FeignInterceptor`、`QueryParamConverterFactory`；`@ConditionalOnClass(DispatcherServlet.class)`。
- `ThreadLocalCleanupFilter extends OncePerRequestFilter`：请求结束后 `holderUtil.remove()`、`MysqlRouterThreadLocalUtil.remove()`。
- Gateway 是 WebFlux，不是 Spring MVC：
  - `GlobalInterceptor implements GlobalFilter, Ordered`；
  - 校验 JWT，失败直接 401（不调 `chain.filter`），成功 `chain.filter(exchange)`；
  - 路由配置在 `application.yml`：`lb://user-web-service`、`StripPrefix=1`、`RequestRateLimiter`、CORS。

### 8.3 鉴权链路

```
前端 → Gateway（JJWT 验签，白名单，401 短路）
     → BFF（拦截器解析 token，存 HolderUtil）
     → Feign（RequestInterceptor 把 BaseInfoDTO Base64 成 base-info 头）
     → 核心服务（FeignInterceptor 解码 base-info，恢复 HolderUtil）
```

- Gateway 只验签，不注入用户信息。
- BFF 拦截器解析 claims：`userName`、`account`、`phoneNumber`、`image`、subject id；driver 额外 `organId`。
- `HolderUtil<T extends BaseInfoDTO>` 是 Spring 单例 + `ThreadLocal`；提供 `save/get/getId/remove`。
- 【坑】`@Async` / 普通线程池不会继承 `HolderUtil` 的 ThreadLocal；异步任务要用用户上下文，得显式传参或配 `TaskDecorator`，并在 finally 清理。
- 不使用 Spring Security；不要引入 Security 的默认链。

### 8.4 事务

- `@Transactional` 加在**实现类/实现方法**上，不加接口；Spring Boot 默认 CGLIB，接口注解可能静默失效。
- 默认只回滚 `RuntimeException` / `Error`；方法可能抛受检异常且希望回滚时加 `rollbackFor = Exception.class`。
- 项目里正确示例：`OrderMessageOutboxService`、`TaskWaybillImpl`、`TruckServiceImpl.setTruckStatus`、`WayBillServiceImpl`。
- 分布式事务：`TransportTaskImpl.comeBackRegistry` 使用 `@GlobalTransactional(name = "driver-come-back")`（Seata AT）。
- 【现状/建议】`DriverController`、`OrderWebController`、`CourierTaskWebServiceImpl` 上有 `@Transactional`；如果只是调 Feign，本地事务覆盖不到远程服务，事务边界应放在真正写库的 Service。

### 8.5 缓存注解

- `@Cacheable(cacheNames = "...", key = "...")`
- `@CacheEvict`、`@Caching`
- 示例：
  ```java
  @Cacheable(cacheNames = "truck", key = "#truckId")
  @CacheEvict(cacheNames = "truck", key = "#truckDTO.id")
  @Cacheable(cacheNames = "track_cache", key = "#orderId")
  @Cacheable(cacheNames = "transportTaskDetail", key = "#taskId")
  ```
- key 是 SpEL 表达式；`'all_organ'` 是字符串字面量。
- 缓存实现见第 10 节。

### 8.6 异步 / 线程池

- `@EnableAsync` 目前在 `OmsApplication`。
- `ThreadPoolConfig` 定义 `testTaskExecutor`：
  - core 16、max 500、queue 5000、keepAlive 60s；
  - 线程名前缀 `testThreadPool-`；
  - 拒绝策略 `CallerRunsPolicy`（策略模式，JDK `RejectedExecutionHandler`）。
- `@Async("testTaskExecutor")` 用于异步任务。
- 【坑】线程池线程不继承 `HolderUtil`；不要在单例 Service 的字段里存请求级数据。

### 8.7 日志

- 统一 `@Slf4j` + `log.info/warn/error/debug`，占位符 `{}`。
- 不写 `System.out.println`。
- 全局异常处理器记录系统异常；业务异常通常不重复打堆栈。

### 8.8 接口文档

- Knife4j / springdoc OpenAPI 3。
- BFF Controller 常用：
  - `@Tag(name = "...", description = "...")`
  - `@Operation(summary = "...")`
  - `@Parameter(required = true)`
  - `@ParameterObject`
  - DTO 字段 `@Schema(description = "...", example = "...")`
- 核心服务 Controller 文档注解较少；新代码跟随所在模块。

---

## 9. Feign / RPC 约定

- `*-api` 模块放 Feign 接口：
  ```java
  @FeignClient(name = "base-service")
  public interface BaseFeign {
      @PostMapping("/base/addressBook/page")
      BasePageVO<AddressBookDTO> getPage(@RequestBody BasePageRequestDTO dto);
  }
  ```
- Feign 接口**没有实现类**，是 JDK 动态代理；路径要和服务提供方 Controller 对齐。
- 跨服务调用只通过 Feign；不要直接访问对方数据库。
- 全局 Feign 配置 `FeignConfig`：
  - `RequestInterceptor`：从 `HolderUtil.get()` 取用户，Base64 JSON 写入 `base-info` 头；
  - `Decoder`：检查 JSON body 的 `code/msg`，有错误抛 `MyWebException`；
  - `ErrorDecoder`：非 200 转 `MyException`/`MyWebException`。
- 下游 `FeignInterceptor` 读取 `base-info`，恢复 `HolderUtil`。
- 本地开发：`application-local.yml` 配 `spring.cloud.openfeign.client.config.<service>.url`。
- 生产：Nacos 服务发现 + `spring-cloud-starter-loadbalancer`，`@FeignClient(name=...)` 按服务名负载均衡。
- 熔断：`TruckPlanService` 用 `@CircuitBreaker(name="driverFeign", fallbackMethod=...)` 包一层，因为 Feign Bean 上直接加 AOP 不稳定。
- 【坑】不要把 `@Transactional` 加在 Feign 接口上；Feign 代理不是事务代理，远程调用不在本地事务里。

---

## 10. RabbitMQ / 消息

### 10.1 常量与命名

`RabbitMqConstant`：

- Direct Exchange：
  - `routePlan.direct`
  - `courierTask.direct`
  - `dispatch.direct`
- Routing Key：
  - `routePlan.create`
  - `courierTask.create`
  - `dispatch.ArriveFreightPlan`
- Queue：
  - `routePlan.create.queue`
  - `courierTask.create.queue`
  - `dispatch.ArriveFreightPlan.queue`
- Fanout（缓存失效）：
  - `caffeine.remove.fanout`
  - `customize.cache.remove.fanout`
- DLX/DLQ：
  - `dlx.exchange`
  - `courier.delete.queue`
  - `dlq.courier`

`OutboxConstant`：`courierTask.create`

### 10.2 生产/消费

- 生产：`RabbitTemplate.convertAndSend(exchange, routingKey, dto)`。
- 消费：`@RabbitListener(queues = RabbitMqConstant.XXX_QUEUE)`。
- 消息 DTO 放在 `domain.dto`，如 `DispatchTaskMsgDTO`、`ArriveFreightPlanMsgDTO`、`CacheRemoveMsgDTO`。
- 消息转换器：`Jackson2JsonMessageConverter`（`RabbitConfig`）。
- 幂等：
  - `CourierTaskImpl.dispatchCourierTask` 先 `hasTask(orderId, taskType)`，再依赖唯一键 `(order_id, task_type)` 兜底 `DuplicateKeyException`。
  - 消费端要考虑重复消息。
- 缓存失效 fanout：
  - 发送方：`TruckServiceImpl.updateTruck`、`ArriveFreightPlanListener`、`OrganServiceImpl`；
  - 消费方：`CacheListener`、`CustomizedCacheListener`；
  - 每个服务实例一个匿名队列绑 fanout，保证广播。

### 10.3 Outbox 本地消息表

- 表：`message_outbox`；实体 `OutboxEntity`；Mapper `OutboxMapper`。
- `OrderMessageOutboxService.saveOrderEntityAndDispatchMission`：
  - `@Transactional(rollbackFor = Exception.class)`；
  - 同一个事务里保存订单 + 插入 outbox；
  - outbox 状态：`0` 待发送、`1` 已发送、`2` 失败、`3` 发送中（claim）。
- `consumeMessageTimer`：
  - `selectPending` → `claimMessage`（乐观锁 status 0→3）→ 发送 → `markSent` / `markRetry`；
  - `markRetry` 重试次数 +1，达到上限置 `2`；
  - `consumeClaimedMessageBox` 有 `@Scheduled(fixedDelay = 600000)` 清理超时 claim；
  - `consumeMessageBox` 的主发送 `@Scheduled(fixedDelay = 10000)` 目前是注释状态，启用前确认。
- 可靠消息优先用 Outbox，不要“先写库再直接发 MQ”裸奔。

### 10.4 DLQ

- courier 模块 `RabbitMqConfig` 配置 DLX/DLQ/绑定；
- `ConsumeDLQ` 手动 ack、读取 `RETRY_COUNT` 头、重试/丢弃。

---

## 11. 缓存

- `@EnableCaching` 在 `CacheConfig`。
- `CacheConfig`：
  - `RedisCacheManager`：Redis L2，TTL 3 分钟 + 随机 0~60 秒，JSON 序列化，禁用 null 缓存；
  - `MultilevelCacheManager`（`@Primary`）：Caffeine L1 + Redis L2 + `RedisFusingCounter`。
- `CaffeineConfig`：自定义 `Cache<String,Object>`，maximumSize 1000，expireAfterWrite 30s。
- `MultilevelCacheManager implements CacheManager`；`MyCache implements Cache`：
  - `get`：先 Caffeine，未命中再 Redis，Redis 命中回填 Caffeine；
  - `put/evict/clear`：双写/双删；
  - Redis 异常通过 `RedisFusingCounter` 熔断，降级到 Caffeine/DB。
- `StatsServiceImpl`：
  - 缓存击穿防护：Caffeine + Redis 逻辑过期 + Redisson 锁 + 异步重建 + 布隆过滤器 + 熔断；
  - 6 条统计 SQL 封装在 `getOrganStats`，对外只暴露一个方法。
- 【约定】
  - 缓存结果 DTO，不缓存可变 Entity；
  - key 用 SpEL；cacheNames 语义化（`truck`、`track_cache`、`organ_all_organ`、`transportTaskDetail`、`freightsByTaskId`）；
  - 多实例本地缓存失效用 MQ fanout，不要只删本机。

---

## 12. 调度 / 定时任务

- XXL-JOB：
  - `XxlJobConfig` 创建 `XxlJobSpringExecutor`；
  - `TruckPlanJob` 用 `@XxlJob("truck_plan")` + `@RedisFusing`；
  - 调度服务为 `dispatch-service`，执行器 appname `my-express-dispatch`，端口 9998；
  - Job 里用 Redisson 按路线 key 加锁，防止重复装车；失败做补偿（货重新入 Redis、卡车/司机状态还原、任务删除）。
- `@Scheduled`：
  - `consumeMessageTimer` 的 outbox 重试/claim 清理；
  - 需要 `@EnableScheduling`（`OmsApplication` 已开启）。
- `@Async`：
  - `TestServiceImpl.sleep()` 用 `@Async("testTaskExecutor")`；
  - `ThreadPoolConfig` 定义线程池；`CallerRunsPolicy`。

---

## 13. 配置 / Profile / Nacos

### 13.1 application.yml

每个服务：

```yaml
server:
  port: 8107
spring:
  cloud:
    nacos:
      username: nacos
      password: nacos
  config:
    import:
      - optional:nacos:feign-common.yaml?group=DEFAULT_GROUP&refreshEnabled=true
      - optional:nacos:mybatis-plus-common.yaml?group=DEFAULT_GROUP&refreshEnabled=true
  profiles:
    active: local
  application:
    name: base-service
logging:
  level:
    com.github.computer114514: DEBUG
```

### 13.2 application-local.yml

- `spring.cloud.nacos.server-addr: 127.0.0.1:8848`
- `spring.cloud.openfeign.client.config.<service>.url` 本地地址（8092~8107）
- 额外导入：`mysql-common.yaml`、`neo4j-common.yaml`、`seata-common.yaml`、`rabbit-common.yaml`、`redis-common.yaml` 等。

### 13.3 共享 Nacos 配置

常见：
- `feign-common.yaml`
- `mybatis-plus-common.yaml`
- `jwt-common.yaml`
- `oss-common.yaml`
- `amap-common.yaml`
- `mysql-common.yaml`
- `neo4j-common.yaml`
- `seata-common.yaml`
- `rabbit-common.yaml`
- `redis-common.yaml`
- `knife4j-common.yaml`

### 13.4 约定

- 【禁止】新增 `bootstrap.yaml`；统一 `spring.config.import`。
- 服务名：`<domain>-service` / `<client>-web-service` / `gateway-service`。
- `@ConfigurationProperties` 绑定一组配置（`JwtProperties`、`OssProperties`）；简单值可用 `@Value`。
- 公共配置类用 `@ConditionalOnClass` 门控可选中间件；common 的 infra 依赖用 `<optional>true</optional>`，由实际使用的服务显式声明。

---

## 14. 网关

- 模块：`my-express-gateway`，技术栈是 **Spring Cloud Gateway（WebFlux）**，不是 Spring MVC。
- 路由：`application.yml` 中 `spring.cloud.gateway.routes`：
  - `/manager/**` → `lb://manager-web-service`
  - `/user/**` → `lb://user-web-service`（`StripPrefix=1`）
  - `/driver/**` → `lb://driver-web-service`
  - `/courier/**` → `lb://courier-web-service`
- 过滤器：
  - `GlobalInterceptor implements GlobalFilter, Ordered`：JWT 验签、白名单、失败 401 短路；
  - `RequestRateLimiter`：Redis 令牌桶，按 IP；
  - CORS 配置；
  - `httpclient.response-timeout: 7500ms`。
- 网关只验签，不注入用户；用户信息由 BFF 拦截器解析。

---

## 15. 常见设计模式（便于模仿）

> 这张表用于让另一个 AI 写出“像这个项目”的代码；不是要求刻意套模式。

| 模式 | 项目中的体现 |
|---|---|
| 单例 | Spring Bean 默认 singleton；`HolderUtil`、`RedisFusingCounter`、`StatsServiceImpl` |
| 建造者 | Lombok `@Builder`；`Caffeine.newBuilder()...build()`；`RedisCacheManager.builder()...build()` |
| 简单工厂 | `OrganUtil.getOrganServiceBean`（按机构类型选 Service）；`@Bean` 方法 |
| 工厂方法 | `FactoryBean`（Feign 的 `FeignClientFactoryBean`）；TinyID `AbstractIdGeneratorFactory` |
| 代理 | Feign 远程代理、MyBatis Mapper 代理、Spring AOP（事务/缓存/异步/熔断） |
| 模板方法 | `OncePerRequestFilter`、`AbstractRoutingDataSource`、TinyID `AbstractIdGeneratorFactory` |
| 策略 | `ThreadPoolExecutor.RejectedExecutionHandler`（`CallerRunsPolicy`）；`IService` 家族 |
| 责任链 | Servlet Filter、MVC HandlerInterceptor、Gateway GlobalFilter |
| 观察者 | MQ fanout 缓存失效（`CACHE_REMOVE_FANOUT` / `CUSTOMIZED_CACHE_REMOVE_FANOUT`） |
| 适配器 | `QueryParamConverterFactory`、`MultilevelCacheManager` |
| 装饰器 | Feign Decoder 链、`MyCache` |
| 门面 | BFF 聚合、Gateway、`RedisTemplate`/`RabbitTemplate`/`MongoTemplate` |
| 组合 | `TreeVO` / `NodeTreeVO` 递归树 |
| 迭代器 | for-each / Stream（Java 集合内建） |
| 命令 | `Runnable` + 线程池、Outbox 消息 |
| 状态 | 枚举状态机（订单/运单/任务/卡车/司机）、`RedisFusingCounter` |
| 中介者 | RabbitMQ broker、`TruckPlanJob`/`ArriveFreightPlanListener` 编排 |
| 备忘录 | Seata `undo_log`、`TruckPlanJob` 手工补偿（不是 GoF Memento） |
| 访问者/解释器 | 无手写；Spring SpEL（`@Cacheable(key="#id")`）是框架级解释器 |

---

## 16. 新代码落地清单

### 16.1 新增一个接口

1. 判断放哪层：
   - 面向前端 → BFF Controller + VO；
   - 面向内部服务 → 核心服务 Controller + DTO。
2. Controller：
   - `@RestController`、`@RequestMapping`、`@Validated`；
   - `@RequestBody @Valid` / `@PathVariable @NotNull`；
   - BFF 返回 `ResponseEntity<VO>`；核心返回 DTO/void。
3. Service：
   - 接口在 `service`，实现在 `service.impl`；
   - 业务异常抛 `MyWebException`，系统异常抛 `MyException`。
4. 数据：
   - Entity、Mapper、Service `extends ServiceImpl`；
   - DTO 放 `domain.dto`，VO 放 BFF `vo`。
5. 跨服务：
   - Feign 接口放 `*-api`，`@FeignClient(name="<service-name>")`；
   - DTO 放 `domain.dto`。
6. 需要缓存：`@Cacheable/@CacheEvict`；需要 MQ：常量 + 消息 DTO + Listener + 幂等。
7. 需要事务：`@Transactional` 加实现方法；受检异常考虑 `rollbackFor`。

### 16.2 新增枚举

- implements `BaseEnum`；
- `@EnumValue` 标记 code；
- `getByCode`；
- 需要 JSON code：`@JsonValue` + `@JsonCreator`；
- 不要用 magic number，不要 switch 枚举的 `getValue()` 字符串。

### 16.3 新增实体/表

- `@TableName("...")`；
- `@TableId(type = IdType.ASSIGN_ID)`；
- 逻辑删除 `@TableLogic`（如需要）；
- `createTime/updateTime`；
- Mapper `@Mapper extends BaseMapper<T>`；
- Service `extends ServiceImpl<Mapper, Entity>`；
- 不要返回 Entity 给前端。

### 16.4 新增 MQ 消息

- 常量加到 `RabbitMqConstant`；
- 消息 DTO 放 `domain.dto`；
- 生产 `RabbitTemplate.convertAndSend`；
- 消费 `@RabbitListener(queues = ...)`；
- 消费端做幂等；可靠投递用 Outbox；失败考虑 DLQ/重试。

### 16.5 Do / Don't

**Do**

- 用 `ResponseEntity<T>` 包 BFF 响应；用 `MyWebException` / `MyException` 表达错误。
- 用 `BasePageRequestDTO` + `BasePageDTO/BasePageVO` 分页。
- 用 `@Valid` + `@Validated` 做参数校验。
- 用 `BaseEnum` + `@EnumValue` + `getByCode`。
- 用 `@Slf4j` 打日志。
- 用 `HolderUtil.getId()` 取当前用户，别忘了 `remove()`。
- 新服务/新模块遵循 `api/domain/service` 分层。
- 跨服务通过 `*-api` 的 Feign + DTO。
- 可靠消息用 Outbox；缓存失效用 MQ fanout。

**Don't**

- 不要在 Controller 返回 Entity。
- 不要在接口上/Feign 接口上加 `@Transactional`。
- 不要在 Controller/BFF 上调 Feign 又加 `@Transactional` 指望覆盖远程事务。
- 不要新增 `bootstrap.yaml`。
- 不要把基础设施依赖直接加到 common 而不加 `optional` / `@ConditionalOnClass`。
- 不要在单例 Bean 的字段里存请求级数据。
- 不要用魔法数字代替枚举。
- 不要 switch 枚举的 `getValue()` 字符串（直接 switch 枚举常量）。
- 不要用 `BeanUtil.copyProperties` 当深拷贝。
- 不要假设 `@Builder` 会带上父类字段。

### 16.6 项目内已知不一致（不要盲目照抄）

1. 核心 Controller 返回裸 DTO，BFF 返回 `ResponseEntity`；成功/失败契约不完全统一。
2. `BasePageDTO` 和 `BasePageVO` 存在混用（如 oms `OrderService.getPage` 返回 `BasePageVO<OrderDTO>`）。
3. 部分 BFF Controller 缺少 `@Validated`，简单参数校验可能不生效。
4. `DriverController`、`OrderWebController`、`CourierTaskWebServiceImpl` 上有 `@Transactional`，事务边界不够合理。
5. `@ReadOnly` 注解缺少 `@Retention(RetentionPolicy.RUNTIME)`，AOP 可能匹配不到。
6. `OrderEntity` import 了 `SuperBuilder` 但实际用 `@Builder`，父类字段不在 builder 里。
7. `annoations` 包名拼写错误（历史遗留），不要随意重命名。
8. `OutboxEntity` / `OutboxMapper` 上用了 `@ConditionalOnClass`（实体/Mapper 上加条件注解不常见）。
9. `my-express-common/pom.xml` 有重复依赖（Redis 声明两次、TestNG compile scope），属于历史遗留。
10. `my-express-bootstrap` 是聚合启动模块，README 标记弃用；新代码不要往这里加业务。

---

## 17. 关键文件索引

| 内容 | 路径 |
|---|---|
| 统一响应 | `my-express-common/.../common/entity/ResponseEntity.java` |
| 全局异常 | `my-express-common/.../common/handler/GlobalExceptionHandler.java` |
| 分页 DTO/VO | `my-express-common/.../common/dto/BasePageDTO.java`、`common/vo/BasePageVO.java` |
| 分页请求 | `my-express-common/.../common/dto/BasePageRequestDTO.java` |
| 基础用户 DTO/VO | `common/dto/BaseInfoDTO.java`、`common/vo/BaseInfoVO.java`、`common/vo/BaseLoginVO.java` |
| 树 VO | `common/vo/TreeVO.java`、`web-manager/.../vo/organ/NodeTreeVO.java` |
| 异常 | `common/exception/MyException.java`、`MyWebException.java` |
| 枚举接口 | `common/enums/interfaces/BaseEnum.java`、`BaseExceptionEnum.java` |
| 参数转换 | `common/config/QueryParamConverterFactory.java`、`common/config/MvcConfig.java` |
| 鉴权拦截器 | `common/interceptor/TokenInterceptor.java`、`FeignInterceptor.java` |
| ThreadLocal | `common/utils/HolderUtil.java`、`common/filter/ThreadLocalCleanupFilter.java` |
| Feign 配置 | `common/config/FeignConfig.java` |
| 缓存 | `common/config/cache/CacheConfig.java`、`CaffeineConfig.java`、`MultilevelCacheManager.java`、`MyCache.java` |
| MQ 常量 | `common/constant/RabbitMqConstant.java`、`OutboxConstant.java` |
| Outbox | `common/entity/OutboxEntity.java`、`common/mapper/OutboxMapper.java`、`oms/.../OrderMessageOutboxService.java`、`oms/.../consumeMessageTimer.java` |
| 读写分离 | `common/annoations/ReadOnly.java`、`common/aop/MysqlReadWriteRouterAop.java`、`common/mysql/CustomizedRoutingDatasource.java` |
| 网关 | `my-express-gateway/.../interceptor/GlobalInterceptor.java`、`src/main/resources/application.yml` |
| 典型 Controller | `base/.../TruckController.java`、`web-user/.../OrderWebController.java` |
| 典型 Service | `base/.../TruckServiceImpl.java`、`courier/.../CourierTaskImpl.java`、`base/.../StatsServiceImpl.java` |
| 典型 Entity/Mapper | `base/.../TruckEntity.java`、`transport/.../WayBillMapper.java` |
| 调度 | `dispatch/.../TruckPlanJob.java`、`common/config/XxlJobConfig.java` |
| 线程池 | `oms/.../ThreadPoolConfig.java`、`oms/.../TestServiceImpl.java` |

---

## 18. 一句话总结

> 这个项目的范式是：**Spring Cloud 微服务 + api/domain/service 三层 + BFF 聚合 + MyBatis-Plus + Nacos/Feign + 自定义统一响应/异常 + 枚举驱动状态 + MQ/Outbox 可靠消息 + Caffeine/Redis 多级缓存 + JWT 自定义鉴权**。新代码优先模仿所在层的现有写法，注意文中标注的不一致，不要为了“更优雅”随意重构边界。
