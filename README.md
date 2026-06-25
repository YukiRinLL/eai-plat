# EAI Platform - 企业应用集成平台

一个轻量级的企业应用集成平台实验项目，演示声明式配置驱动的服务架构设计。

## 项目概述

本项目实现了以下核心设计理念：

- **声明式配置驱动**: 通过 XML 文件定义服务接口，无需编写 Java 代码
- **Rhino 脚本引擎**: 使用 JavaScript 实现业务逻辑，支持热更新
- **plat 对象 API**: 提供统一的平台核心 API（invokeService、req、paraValue 等）
- **服务注册表**: 自动扫描并加载 XML 服务定义

## 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Java | 1.8+ | 运行环境 |
| Spring Boot | 2.7.18 | Web 框架 |
| Rhino | 1.7.14 | JavaScript 引擎 |
| JAXB | 2.3.1 | XML 解析 |
| H2 | 2.1.214 | 内存数据库 |

## 项目结构

```
My/
├── pom.xml                          # Maven 配置文件
├── src/main/
│   ├── java/com/eaiplat/
│   │   ├── Application.java         # Spring Boot 启动类
│   │   ├── controller/
│   │   │   └── ServiceController.java  # HTTP API 控制器
│   │   ├── engine/
│   │   │   ├── RhinoEngine.java     # Rhino JavaScript 引擎封装
│   │   │   ├── PlatObject.java      # plat 对象实现（核心 API）
│   │   │   ├── SessionObject.java   # SESSION 对象实现
│   │   │   └── RhinoConfigRegistry.java  # 配置文件加载
│   │   ├── process/
│   │   │   ├── ProcessRegistry.java # 流程注册与执行
│   │   │   ├── core/
│   │   │   │   ├── Process.java     # 流程定义
│   │   │   │   ├── ProcessContext.java  # 流程上下文接口
│   │   │   │   ├── ProcessSegment.java  # 流程段
│   │   │   │   └── StdProcessContext.java  # ThreadLocal 实现
│   │   │   ├── element/
│   │   │   │   └── ScriptElement.java  # 脚本元素
│   │   │   ├── bean/
│   │   │   │   └── DataSourceContainer.java  # 数据源容器
│   │   │   └── http/
│   │   │       └── HttpClient.java  # HTTP 客户端
│   │   └── service/
│   │       ├── ServiceDefinition.java  # 服务定义 JAXB 类
│   │       └── ServiceRegistry.java    # 服务注册与执行器
│   └── resources/
│       ├── application.yml           # Spring Boot 配置
│       ├── schema.sql                # 数据库初始化
│       └── pluginmeta/
│           ├── config/               # Rhino 脚本配置
│           │   ├── core.rhino        # 核心业务逻辑脚本
│           │   └── util.rhino        # 工具函数脚本
│           ├── services/             # 服务定义 XML
│           │   ├── s_hello_world.xml    # Hello World 演示服务
│           │   ├── s_add_numbers.xml    # 加法运算服务
│           │   ├── s_query_users.xml    # 用户查询服务
│           │   └── ...                   # 其他服务
│           └── process/              # 流程定义 XML
│               └── p_user_query.xml  # 用户查询流程
└── README.md
```

## 核心模块说明

### 1. Rhino 引擎集成 (RhinoEngine)

封装 Rhino JavaScript 引擎，提供脚本执行能力：

```java
public static Object execute(String script, Map<String, Object> bindings) throws ScriptException {
    ScriptEngine engine = ENGINE_MANAGER.getEngineByName("javascript");
    // 预加载配置文件
    RhinoConfigRegistry.preloadConfigsToEngine(engine);
    // 将 Java 对象绑定到 JavaScript 上下文中
    for (Map.Entry<String, Object> entry : bindings.entrySet()) {
        engine.put(entry.getKey(), entry.getValue());
    }
    return engine.eval(script);
}
```

### 2. plat 对象 (PlatObject)

平台核心 API 对象，在 Rhino 脚本中通过 `plat` 全局变量访问：

| 方法 | 功能 | 示例 |
|------|------|------|
| `plat.invokeService(code)` | 调用其他服务 | `plat.invokeService("s_user_list")` |
| `plat.invokeService(code, params)` | 带参数调用服务 | `plat.invokeService("s_user_query", {id: 1})` |
| `plat.invokeStrictSqlNoSplitPage(sql)` | 执行 SQL 查询 | `plat.invokeStrictSqlNoSplitPage("SELECT * FROM user")` |
| `plat.req(key)` | 获取请求参数 | `plat.req("name")` |
| `plat.paraValue(key)` | 获取参数值 | `plat.paraValue("id")` |
| `plat.httpGet(url)` | HTTP GET 请求 | `plat.httpGet("http://example.com/api")` |
| `plat.httpPost(url, data)` | HTTP POST 请求 | `plat.httpPost("http://example.com/api", {key: "value"})` |

### 3. SESSION 对象 (SessionObject)

会话管理对象，在 Rhino 脚本中通过 `SESSION` 全局变量访问：

| 方法 | 功能 | 示例 |
|------|------|------|
| `SESSION.setAttribute(key, value)` | 设置会话属性 | `SESSION.setAttribute("user_id", 1)` |
| `SESSION.getAttribute(key)` | 获取会话属性 | `SESSION.getAttribute("user_id")` |

### 4. 服务注册表 (ServiceRegistry)

自动扫描 `pluginmeta/services/**/*.xml` 目录下的服务定义文件：

- **服务加载**: 应用启动时自动扫描并解析 XML 文件
- **服务执行**: 根据服务类型（rhino/SQL）调用相应执行器
- **热更新**: 修改 XML 文件后重启应用即可生效

### 5. 流程引擎 (ProcessRegistry)

流程引擎支持多步骤业务编排：

- **流程定义**: XML 定义流程和流程段
- **上下文隔离**: ThreadLocal 实现线程隔离
- **数据传递**: 通过 context.put/get 在流程段间传递数据

## 服务定义格式

### Rhino 脚本服务

```xml
<?xml version="1.0" encoding="UTF-8"?>
<service type="rhino" code="s_hello_world" description="Hello World Service" datasource-id="test">
    <service-config><![CDATA[
        var ret = new java.util.HashMap();
        ret.put("status", "success");
        ret.put("message", "Hello from Rhino!");
        ret.put("params", plat.req("name"));
        ret;
    ]]></service-config>
    <param name="name" data-type="string" source="FORM"/>
</service>
```

### 服务属性说明

| 属性 | 说明 | 示例 |
|------|------|------|
| `type` | 服务类型：rhino 或 SQL | `type="rhino"` |
| `code` | 服务唯一标识 | `code="s_hello_world"` |
| `description` | 服务描述 | `description="Hello World Service"` |
| `datasource-id` | 数据源 ID | `datasource-id="test"` |

## 流程定义格式

```xml
<?xml version="1.0" encoding="UTF-8"?>
<process code="p_user_query" name="用户查询流程">
    <segment>
        <script type="javascript">
            <content><![CDATA[
                // 第一步：查询用户
                var users = plat.invokeStrictSqlNoSplitPage("SELECT * FROM users");
                context.put("users", users.data);
            ]]></content>
        </script>
    </segment>
    <segment>
        <script type="javascript">
            <content><![CDATA[
                // 第二步：处理数据
                var users = context.get("users");
                context.put("count", users.length);
            ]]></content>
        </script>
    </segment>
</process>
```

## API 接口

### 获取服务列表

```
GET /eaiplat/api/service/list
```

### 获取流程列表

```
GET /eaiplat/api/process/list
```

### 调用服务 (GET)

```
GET /eaiplat/api/service/{serviceCode}?param1=value1
```

### 调用服务 (POST)

```
POST /eaiplat/api/service/{serviceCode}
Content-Type: application/json

{
    "param1": "value1",
    "param2": "value2"
}
```

### 执行流程 (GET)

```
GET /eaiplat/api/process/{processCode}?param1=value1
```

## 快速开始

### 环境要求

- JDK 1.8 或更高版本
- Maven 3.6+

### 编译项目

```bash
cd My
mvn clean compile
```

### 运行项目

```bash
mvn spring-boot:run
```

应用启动后访问: http://localhost:8080/eaiplat

### 测试服务

```bash
# 获取服务列表
curl http://localhost:8080/eaiplat/api/service/list

# Hello World 服务
curl "http://localhost:8080/eaiplat/api/service/s_hello_world?name=Test"

# 加法运算服务
curl "http://localhost:8080/eaiplat/api/service/s_add_numbers?a=10&b=20"

# 查询用户
curl http://localhost:8080/eaiplat/api/service/s_query_users
```

## 添加新服务

### 步骤 1: 创建服务定义 XML

在 `src/main/resources/pluginmeta/services/` 目录下创建新文件：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<service type="rhino" code="s_my_service" description="My Custom Service">
    <service-config><![CDATA[
        var ret = new java.util.HashMap();
        ret.put("status", "success");
        ret.put("data", "My custom service result");
        ret;
    ]]></service-config>
</service>
```

### 步骤 2: 重启应用

服务定义会在应用启动时自动加载。

### 步骤 3: 调用服务

```bash
curl http://localhost:8080/eaiplat/api/service/s_my_service
```

## Rhino 脚本编写指南

### 全局对象

| 对象 | 说明 |
|------|------|
| `plat` | 平台核心 API |
| `SESSION` | 会话管理 |
| `LOGGER` | 日志记录器 |
| `context` | 流程上下文（仅流程中可用） |

### 示例脚本

```javascript
// 创建 Java HashMap
var ret = new java.util.HashMap();

// 获取参数
var userId = plat.req("user_id");

// 执行 SQL 查询
var users = plat.invokeStrictSqlNoSplitPage("SELECT * FROM users WHERE id = " + userId);

// 业务处理
if (users.data && users.data.length > 0) {
    ret.put("status", "success");
    ret.put("user", users.data[0]);
} else {
    ret.put("status", "error");
    ret.put("message", "User not found");
}

// 返回结果
ret;
```

## 许可证

MIT License