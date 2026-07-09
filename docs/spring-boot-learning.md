# Spring Boot 学习文档

这份文档基于当前项目整理。你的项目已经是一个 Maven 版 Spring Boot 骨架，不是完全空项目：

- Spring Boot: `4.1.0`
- Java: `21`
- 构建工具: Maven Wrapper, 使用 `./mvnw`
- Web 依赖: `spring-boot-starter-webmvc`
- 测试依赖: `spring-boot-starter-webmvc-test`

> 说明：很多中文教程还在使用 Spring Boot 2.x 或 3.x，常见依赖名是 `spring-boot-starter-web`。你当前项目是 Spring Boot 4.x，Web MVC 入门依赖是 `spring-boot-starter-webmvc`，学习时要注意版本差异。

## 先把项目跑起来

在项目根目录执行：

```bash
./mvnw spring-boot:run
```

看到类似下面的日志，说明应用启动成功：

```text
Started DemoApplication
Tomcat started on port 8080
```

浏览器访问：

```text
http://localhost:8080
```

如果现在看到 404，不是错误，只是因为还没有写任何接口。

## 先认识当前目录

```text
demo
├── pom.xml
├── mvnw
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com/example/demo/DemoApplication.java
│   │   └── resources/application.properties
│   └── test
│       └── java/com/example/demo/DemoApplicationTests.java
└── docs/spring-boot-learning.md
```

核心文件：

- `pom.xml`: 管理 Spring Boot 版本、依赖、插件。
- `DemoApplication.java`: 程序入口，`main` 方法从这里启动。
- `application.properties`: 放配置，比如端口、数据库连接、日志级别。
- `DemoApplicationTests.java`: 测试入口，先验证 Spring 上下文能不能启动。

## 第一阶段：理解 Spring Boot 做了什么

先记住一句话：

> Spring Boot 不是替代 Spring，而是帮你用更少配置启动一个可运行的 Spring 应用。

你当前启动类：

```java
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

`@SpringBootApplication` 可以先理解成三件事：

- 标记这是一个 Spring Boot 应用。
- 从当前包 `com.example.demo` 往下扫描组件。
- 根据 `pom.xml` 里的依赖自动配置应用。

比如你加了 `spring-boot-starter-webmvc`，Spring Boot 就会自动准备 Web MVC、JSON 转换、内嵌 Tomcat 等能力。

## 第二阶段：写第一个接口

建议新建文件：

```text
src/main/java/com/example/demo/HelloController.java
```

内容：

```java
package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello Spring Boot";
    }
}
```

重新启动：

```bash
./mvnw spring-boot:run
```

访问：

```text
http://localhost:8080/hello
```

你应该看到：

```text
Hello Spring Boot
```

这一阶段重点掌握：

- `@RestController`: 声明这个类负责处理 HTTP 请求。
- `@GetMapping`: 声明 GET 请求路径。
- 返回 `String` 时，浏览器直接看到文本。

## 第三阶段：理解 Controller、Service、Repository 分层

Spring Boot 项目通常不要把所有逻辑都写在 Controller 里。建议从一开始就按三层练习：

```text
Controller  接收请求，返回响应
Service     写业务逻辑
Repository  访问数据
```

先不用数据库，可以写一个内存版用户列表。

建议目录：

```text
src/main/java/com/example/demo/user/User.java
src/main/java/com/example/demo/user/UserService.java
src/main/java/com/example/demo/user/UserController.java
```

目标接口：

```text
GET /users
GET /users/{id}
POST /users
```

这一阶段重点掌握：

- HTTP 方法：GET、POST、PUT、DELETE。
- 路径参数：`@PathVariable`。
- 请求体：`@RequestBody`。
- JSON 返回：Spring Boot 会自动把对象转成 JSON。

## 第四阶段：学习配置文件

打开：

```text
src/main/resources/application.properties
```

可以先练习修改端口：

```properties
server.port=8081
```

重新启动后访问：

```text
http://localhost:8081/hello
```

常见配置：

```properties
spring.application.name=demo
server.port=8080
logging.level.com.example.demo=debug
```

这一阶段重点掌握：

- 配置和代码分离。
- 同一份代码可以通过不同配置运行在不同环境。
- 以后数据库、缓存、第三方服务地址都放在配置里。

## 第五阶段：写测试

先运行已有测试：

```bash
./mvnw test
```

当前测试：

```java
@SpringBootTest
class DemoApplicationTests {

    @Test
    void contextLoads() {
    }
}
```

它的作用是验证 Spring 应用上下文能不能启动。虽然方法里没有代码，但只要应用配置有严重问题，这个测试就会失败。

学完 Controller 后，可以继续学习：

- 单元测试：只测一个类，比如 `UserService`。
- Web 测试：测接口状态码和 JSON。
- 集成测试：启动 Spring 上下文，验证多层协作。

## 第六阶段：接数据库

建议顺序：

1. 先用内存集合写完用户增删改查。
2. 再学 H2 内存数据库，减少安装成本。
3. 再换 MySQL 或 PostgreSQL。

要学习的概念：

- Entity: 数据表对应的 Java 对象。
- Repository: 数据访问接口。
- JPA: Java 持久化规范。
- Migration: 数据库表结构版本管理，后面可以学 Flyway。

不要一开始就急着接复杂数据库。先把 HTTP 接口、对象、分层、测试跑通。

## 第七阶段：打包和运行 jar

打包：

```bash
./mvnw package
```

运行：

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Spring Boot Maven 插件会把应用打成可执行 jar，里面包含运行需要的依赖和启动信息。

## 建议学习路线

### 第 1 天：跑通项目

- 搞懂 `pom.xml`。
- 搞懂 `DemoApplication.java`。
- 用 `./mvnw spring-boot:run` 启动项目。
- 写 `/hello` 接口。

验收标准：

- 浏览器能访问 `/hello`。
- 能解释 `@SpringBootApplication` 和 `@RestController` 的作用。

### 第 2 天：写 REST 接口

- 写 `User` 类。
- 写 `UserController`。
- 实现查询用户列表、查询单个用户、新增用户。
- 用浏览器或 curl 测试 GET 接口。

验收标准：

- `GET /users` 返回 JSON 数组。
- `GET /users/1` 返回一个用户对象。

### 第 3 天：分层

- 把业务逻辑从 Controller 移到 Service。
- Controller 只负责请求和响应。
- Service 负责判断用户是否存在、创建用户等逻辑。

验收标准：

- Controller 代码变薄。
- Service 可以被单独测试。

### 第 4 天：测试

- 给 Service 写单元测试。
- 给 Controller 写接口测试。
- 每次改代码后运行 `./mvnw test`。

验收标准：

- 至少有 3 个测试。
- 能看懂测试失败信息。

### 第 5 天：配置和错误处理

- 修改端口。
- 配置日志级别。
- 学习如何返回 404、400。
- 学习全局异常处理。

验收标准：

- 查询不存在的用户时返回合理错误。
- 错误响应不要直接暴露 Java 异常堆栈。

### 第 6-7 天：数据库

- 加 H2 或真实数据库。
- 学习 Entity、Repository、JPA。
- 把内存用户列表换成数据库。

验收标准：

- 重启应用后，数据是否保留取决于你使用的数据库。
- `GET /users` 从数据库读取。
- `POST /users` 写入数据库。

## 每次学习都按这个循环

```text
1. 写一个很小的功能
2. 启动应用
3. 手动访问接口
4. 写测试
5. 运行 ./mvnw test
6. 再做下一个功能
```

不要一次写太多。Spring Boot 初学最容易卡在“看了很多概念，但没有一个完整接口跑通”。

## 常用命令

启动项目：

```bash
./mvnw spring-boot:run
```

运行测试：

```bash
./mvnw test
```

打包：

```bash
./mvnw package
```

运行 jar：

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

查看 Maven 依赖：

```bash
./mvnw dependency:tree
```

## 推荐先学的注解

- `@SpringBootApplication`
- `@RestController`
- `@GetMapping`
- `@PostMapping`
- `@PathVariable`
- `@RequestBody`
- `@Service`
- `@Repository`
- `@Autowired`，了解即可，后续优先使用构造器注入。
- `@SpringBootTest`

## 推荐练习项目：用户管理 API

先做一个最小版本，不做前端。

接口清单：

```text
GET    /users
GET    /users/{id}
POST   /users
PUT    /users/{id}
DELETE /users/{id}
```

用户字段：

```text
id
name
email
createdAt
```

第一版可以用内存 `Map<Long, User>` 保存数据。第二版再接数据库。

## 学习时的判断标准

你不是“看完教程”就算学会，而是能独立做到：

- 看到一个接口需求，知道 Controller 怎么写。
- 业务逻辑不会堆在 Controller 里。
- 能看懂启动失败日志。
- 能用 `application.properties` 改配置。
- 能写至少一个测试保护自己的代码。
- 能用 Maven 打包并运行 jar。

## 官方资料

- Spring Boot 4.1 Reference: https://docs.spring.io/spring-boot/4.1.0/reference/
- Spring Boot Maven Plugin: https://docs.spring.io/spring-boot/4.1.0/maven-plugin/
- Building a RESTful Web Service: https://spring.io/guides/gs/rest-service/
- Serving Web Content with Spring MVC: https://spring.io/guides/gs/serving-web-content/

