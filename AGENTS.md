# AGENTS.md

## 适用范围与仓库身份

- 本文件适用于仓库根目录及全部框架模块。
- 根项目是可复用后端框架。先确定改动属于通用框架能力还是消费者业务，再选择模块；不要为复用假设提前抽象，也不要在消费者项目中复制已有框架能力。
- 框架模块不得依赖消费者业务代码、模型、配置、文案、接口或迁移；通用能力留在框架，业务语义留在消费者项目。

## 消费者模块发现

- 框架模块清单由 `settings.gradle.kts` 显式维护；不要为了引入消费者模块修改该清单。
- 根目录的 `app/build.gradle.kts` 会自动作为 `:app` 加入构建。
- `apps/<名称>/build.gradle.kts` 会自动作为 `:apps:<名称>` 加入构建；自身含有 `settings.gradle.kts` 或 `settings.gradle` 的目录视为独立 build，不会加入。
- `app/` 与 `apps/` 是仓库内开发阶段的消费者代码，不属于模板发布内容；后续可拆分到独立仓库。根级框架模块在没有这些目录时仍须独立完成构建校验。

## 技术基线

| 项目 | 基线 |
| --- | --- |
| Java | 25，根构建统一配置 toolchain |
| Kotlin | 2.3.21，JVM toolchain 25，启用 `-Xjsr305=strict` |
| Spring Boot | 4.1.0 |
| 构建 | Gradle Kotlin DSL，使用仓库自带 Wrapper |
| 测试 | JUnit Platform；Spring Boot Test；需要数据库契约时使用 Testcontainers |
| 数据库 | 生产契约为 PostgreSQL；空间能力为 PostgreSQL + PostGIS |
| 版本目录 | `libs` 对应 `gradle/libs.versions.toml` |

- 框架依赖、框架插件和框架模块测试依赖归入 `libs`。
- Spring 生态的无版本依赖优先受 Spring Boot BOM 管理；不要在模块中重复声明已由 BOM 管理的版本。
- 本仓库发布时仅提取根级框架源码作为模板项目，不包含 `app/` 与 `apps/`，也不发布框架模块 Maven 制品。框架文档使用仓库内 Gradle project dependency 表达模块组合，不能猜测或承诺外部 Maven 坐标。

## 模块选择

| 模块 | 选择时机 | 主要能力与边界 |
| --- | --- | --- |
| `starter` | 希望以最少依赖启动框架消费者 | 仅聚合暴露 `core` 与常用 Boot starter；通过 `EnvironmentPostProcessor` 提供可覆盖的本地默认值。H2 仅用于无配置时本地开箱，不代表数据库兼容契约 |
| `core` | 需要框架基础领域与基础设施 | IAM/RBAC、认证令牌、安全辅助 Bean、JPA 基类与值对象、统一 API/异常处理、模块化 Flyway 编排 |
| `vben5-adapter` | 后端接口需要适配 Vben5 响应或低样板 CRUD | 响应包装、`Vben5CrudController`、系统接口适配；依赖 `core` |
| `storage` | 需要 S3 兼容对象存储、URL 或预签名上传 | 存储路由、对象存储与 URL SPI、AWS SDK S3 默认实现；仅在 `storage.s3.region` 和 `storage.s3.endpoint` 同时存在时装配 |
| `order` | 需要通用订单生命周期 | 订单聚合、查询服务、JPA repository 与独立 Flyway 迁移；数据库迁移依赖 `core` |
| `verification` | 需要一次性验证码 | OTP 模型、验证服务、发送方 SPI、repository 与迁移；没有自定义发送方时提供控制台 fallback，数据库迁移依赖 `core` |
| `notification` | 需要短信或微信公众号通知抽象 | `SmsService`、`WechatNotificationService` 及可条件装配的 console/UCloud/WxMp 实现；不承载消费者通知文案与业务编排 |
| `postgis` | 需要可复用空间类型与 PostGIS 数据库能力 | JTS、Hibernate Spatial、GeoJSON Jackson 模块、SpringDoc 配置、坐标转换和安装 PostGIS extension 的独立迁移 |
| `testing-support` | 测试需要真实 PostgreSQL | 提供带 `@ServiceConnection` 的 `PostgresTestContainerConfiguration`；仅作为测试依赖 |
| `wechat` | 需要微信登录、身份绑定或小程序/公众号网关 | 微信 gateway、身份与认证服务；仅在所需 SDK Bean 和 `core` repository 就绪时装配，消费者可以提供自定义 gateway |

`starter` 不聚合 `storage`、`order`、`verification`、`notification`、`postgis`、`wechat`。消费者应按实际能力显式选择这些模块。

## 仓库内消费示例

在同一 Gradle 构建中使用 project dependency，不写 Maven 坐标：

```kotlin
dependencies {
    implementation(project(":starter"))
    implementation(project(":vben5-adapter"))
    implementation(project(":order"))
    implementation(project(":verification"))

    testImplementation(project(":testing-support"))
}
```

- `starter` 仅通过 `api` 暴露 `core`；其他模块均按实际能力显式声明。
- 只有直接需要某个可选模块时才添加对应 `implementation(project(":..."))`。
- `testing-support` 只放在测试配置中，不得进入生产运行时依赖。

## 自动配置规则

- 框架能力模块使用 Spring Boot 的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 自注册；消费者不应手工 `@Import` 对应自动配置类。
- 新增或重命名 `@AutoConfiguration` 时，必须同步维护本模块的 imports 文件，并添加能够从 `ImportCandidates` 发现该配置的测试。
- 自动配置只负责装配模块自身能力。扫描范围必须停留在模块包内，不能扫描或引用消费者业务包。
- 可选能力使用 `@ConditionalOnClass`、`@ConditionalOnBean`、`@ConditionalOnProperty` 等表达前置条件；缺少可选 SDK、配置或 Bean 时，应允许消费者按模块设计正常启动。
- 默认实现应使用 `@ConditionalOnMissingBean` 给消费者扩展点让位。已有模式包括 storage SPI、notification service、verification sender、wechat gateway 和 PostGIS Jackson/descriptor Bean。
- 涉及上游自动配置顺序时，用 `@AutoConfiguration(afterName = [...])` 声明类名顺序，避免为了可选依赖建立不必要的硬引用。
- `starter` 的本地默认值是例外：它通过 `META-INF/spring.factories` 注册 `EnvironmentPostProcessor`，并把默认 property source 放在最低优先级，使消费者配置可以覆盖它。
- 自动配置改动至少验证三件事：imports 可发现、缺少可选条件时上下文行为正确、消费者自定义 Bean 能覆盖默认实现。

## Flyway 扩展规则

- 有数据库结构的框架模块实现 `ModuleFlywayDescriptor` 并将其注册为 Spring Bean；当前实现包括 `core`、`order`、`verification`、`postgis`。
- 每个 descriptor 必须提供唯一的迁移目录和唯一的 `historyTableSuffix`。约定使用 `db/migration_<module>` 与 `<module>`，对应历史表 `flyway_schema_history_<module>`。
- 模块间存在建表或数据依赖时，在 `dependencies` 中声明被依赖 descriptor 的 `KClass`。依赖 descriptor 必须同时存在；不要依赖偶然的 Bean 或文件遍历顺序。
- `DependencyBasedFlywayMigrationStrategy` 先按依赖拓扑顺序执行所有模块迁移，再执行消费者的主 Flyway。重复 descriptor 类、重复 suffix、缺失依赖和循环依赖都会作为配置错误失败。
- 模块迁移在共享且可能非空的 schema 中使用 baseline version `0`，并各自维护 history table。消费者主迁移仍使用标准 `db/migration` 和 `flyway_schema_history`，由传入的 Boot Flyway 配置负责。
- 已应用的迁移脚本不可改写；结构变化应追加新的版本脚本。不要把某个消费者的表、枚举或数据修复放进框架模块迁移。
- PostgreSQL 方言、约束、类型和迁移必须用真实 PostgreSQL Testcontainer 验证。PostGIS 迁移必须使用真实 PostGIS 镜像验证 extension 与空间能力，不能用 H2 替代。

新增数据库框架模块时，最小形态如下：

```kotlin
@Component
class ExampleModuleFlywayDescriptor : ModuleFlywayDescriptor {
    override val location = "db/migration_example"
    override val historyTableSuffix = "example"
    override val dependencies = setOf(CoreModuleFlywayDescriptor::class)
}
```

若模块不依赖 `core` 的数据库结构，省略 `dependencies`，不要为了排序虚构依赖。

## Vben5 CRUD 用法

`Vben5CrudController` 适合实体级、低样板的 CRUD 接口。实体必须继承 `AuditableAggregateRoot<T>`，repository 至少实现 `CrudRepository<T, ID>`。

```kotlin
@RestController
@RequestMapping("/vben5/examples")
class ExampleController(
    repository: ExampleRepository,
) : Vben5CrudController<Example, UUID>(
    repository,
    updater = { request, existing ->
        existing.name = request.name
    },
)
```

- 基类提供 `GET /{id}`、`POST /batch`、`POST`、`PUT /{id}`、`DELETE /{id}`，并统一包装为 Vben5 响应。
- updater 的第一个参数是请求反序列化得到的实体，第二个参数是从 repository 读取的持久化实体。只复制允许更新的字段，不复制 ID、审计字段或受保护状态。
- 只要保留 `PUT`，就必须传 updater。缺少 updater 时会抛出 `IllegalStateException("Vben5 CRUD update requires an updater")`，这是框架配置错误，对 HTTP 表现为 500 技术错误，不是业务校验失败。
- 若资源不允许完整的通用 CRUD 操作集，编写专用 controller；不要用空 updater 假装支持更新，也不要通过抛异常的 override 伪装成“移除路由”。
- 复杂聚合、跨实体事务、命令式校验或 DTO 与实体形状明显不同时，应使用专用 service/controller，不要强行套用该基类。

## PostGIS 注意事项

- `postgis` 是可复用框架模块。通用空间类型、序列化、OpenAPI schema、坐标算法和数据库 extension 迁移留在该模块；消费者业务语义留在消费者项目。
- 模块通过自动配置提供 `GisModuleFlywayDescriptor`、JTS `JtsModule` 和 SpringDoc 配置，并允许消费者提供同类型 Bean 覆盖默认实现。
- `postgis` 的公开 API 暴露 JTS、Hibernate Spatial 和 JTS Jackson 类型，因此这些依赖使用 `api` 是有意的；不要无依据改成 `implementation`。
- 默认 GeoJSON/JTS 配置按 SRID 4326 工作。坐标转换工具的输入输出、境外短路行为和 SRID 语义必须由单元测试保护。
- `db/migration_gis/V1__init.sql` 安装 PostGIS extension。迁移测试使用 `postgis/postgis` Testcontainer；普通 PostgreSQL 容器不能证明 extension 契约成立。

## 依赖与可见性纪律

- 使用 `java-library` 的模块按消费者编译边界选择 `api` 或 `implementation`。
- 只有当依赖类型出现在模块对消费者公开的签名中，或模块明确承担聚合 starter 职责时使用 `api`。当前典型例子是 `starter`、`order -> core`、`postgis` 的空间类型和 `testing-support` 的测试类型。
- 实现细节、自动配置内部依赖、SDK 默认实现和仅模块内部使用的 Spring starter 使用 `implementation`。
- 测试库使用 `testImplementation`，只在测试运行时需要的 driver/launcher 使用 `testRuntimeOnly`。不要把 Testcontainers、测试配置或测试 driver 暴露到生产依赖。
- 优先复用已有模块、SPI 和配置属性；不要为单一消费者新增一层接口，也不要把消费者类型加入框架公开 API。
- 添加依赖前先检查版本目录和现有 BOM。框架依赖放 `libs`；不要新增版本目录或散落版本号来绕过现有结构。

## 测试与验证命令

从仓库根目录使用 Wrapper：

```bash
./gradlew test
./gradlew check
./gradlew build
```

完成框架级改动时执行最终验收：

```bash
./gradlew clean build --console=plain
git diff --check
jj status
jj diff --stat
```

按改动范围先运行模块测试，再运行仓库级验证：

```bash
./gradlew :core:test
./gradlew :vben5-adapter:test
./gradlew :postgis:test
```

- `test` 运行 JUnit Platform 测试；`check` 执行项目验证生命周期；`build` 在验证基础上构建产物。
- 修改自动配置时，运行对应模块的 context runner/imports 测试。
- 修改 JPA、Flyway、PostgreSQL SQL 或数据库约束时，必须运行对应 Testcontainers 集成测试，并保证本机 Docker 可用。
- 修改 PostGIS 时运行 `:postgis:test`，其集成测试需要拉取并启动 PostGIS 镜像。
- H2 只验证 `starter` 无外部配置时能本地启动或建立连接。任何 PostgreSQL/PostGIS 契约不得以 H2 测试作为替代。
- S3、短信、微信等外部服务测试不得访问真实服务。使用 mock、fake、自定义测试 Bean 或 `ApplicationContextRunner` 验证参数转发、条件装配与退让行为；不得使用真实凭据、真实 bucket、真实手机号或真实微信接口。
- `testing-support` 的 `PostgresTestContainerConfiguration` 是 PostgreSQL 集成测试的首选复用点；只有需要专用镜像或直接控制容器生命周期时才在模块测试中自建容器。

## 变更边界与禁止事项

- 在消费者项目的日常开发中，根级框架模块默认视为只读。优先通过消费者代码、配置、SPI、条件装配和自定义 Bean 完成扩展；只有确认框架存在通用缺陷或可复用能力缺口，并明确说明原因、影响范围及不修改框架的替代方案后，才允许修改框架。
- 框架任务可以修改对应的 `starter`、`core`、`vben5-adapter`、`storage`、`order`、`verification`、`notification`、`postgis`、`testing-support` 或 `wechat`；改动应停留在完成任务所需的最少模块。
- 消费者业务任务应停留在消费者项目；只有确认存在可复用框架缺口时，才同步修改框架模块，并分别验证框架契约和消费者集成。
- 禁止框架模块依赖消费者项目，禁止把消费者配置默认值、业务枚举、表结构、通知模板或接口路径固化到框架。
- 禁止编写 Maven/GAV 消费说明或为模板模块增加发布配置；使用仓库内 project dependency。
- 禁止把 H2 当作 PostgreSQL 或 PostGIS 兼容性证明，禁止让自动化测试访问真实 S3、短信、微信或其他收费/有副作用的外部服务。
- 不要顺手调整无关模块、发布配置、版本或业务代码。发现跨模块需求时，先说明原因、影响范围和不修改框架的替代方案，再扩大改动范围。
