# My EAI Platform - 最小版本 EAI 平台实验项目

基于聚龄 eai-plat 的核心机制，构建的最小版本企业应用集成平台实验项目。

## 项目概述

本项目复刻了 eai-plat 的核心设计理念：

- **声明式配置驱动**: 通过 XML 文件定义服务接口，无需编写 Java 代码
- **Rhino 脚本引擎**: 使用 JavaScript 实现业务逻辑，支持热更新
- **plat 对象 API**: 提供统一的平台核心 API（invokeService、req、paraValue 等）
- **服务注册表**: 自动扫描并加载 XML 服务定义

## 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Java | 1.8+ | 运行环境 |
| Spring Boot | 2.7.18 | Web 框架 |
| Rhino | JDK 内置 | JavaScript 引擎 |
| JAXB | 2.3.1 | XML 解析 |

## 项目结构

```
My/
├── pom.xml                          # Maven 配置文件
├── src/main/
│   ├── java/com/example/myeai/
│   │   ├── Application.java         # Spring Boot 启动类
│   │   ├── controller/
│   │   │   └── ServiceController.java  # HTTP API 控制器
│   │   ├── engine/
│   │   │   ├── RhinoEngine.java     # Rhino JavaScript 引擎封装
│   │   │   ├── PlatObject.java      # plat 对象实现（核心 API）
│   │   │   └── SessionObject.java   # SESSION 对象实现
│   │   └── service/
│   │       ├── ServiceDefinition.java  # 服务定义 JAXB 类
│   │       └── ServiceRegistry.java    # 服务注册与执行器
│   └── resources/
│       ├── application.yml           # Spring Boot 配置
│       └── pluginmeta/
│           ├── config/               # Rhino 脚本配置
│           │   ├── core.rhino        # 核心业务逻辑脚本
│           │   └── util.rhino        # 工具函数脚本
│           ├── services/             # 服务定义 XML
│           │   ├── s_hello_world.xml    # Hello World 演示服务
│           │   ├── s_add_numbers.xml    # 加法运算服务
│           │   └── s_use_session.xml    # 会话操作服务
│           └── ui/                   # UI 表单定义
│               └── test_form.xml     # 表单定义示例
```

## 核心模块说明

### 1. Rhino 引擎集成 (RhinoEngine)

封装 JDK 内置的 Rhino JavaScript 引擎，提供脚本执行能力：

```java
public static Object execute(String script, Map<String, Object> bindings) throws ScriptException {
    ScriptEngine engine = ENGINE_MANAGER.getEngineByName("javascript");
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

### 3. SESSION 对象 (SessionObject)

会话管理对象，在 Rhino 脚本中通过 `SESSION` 全局变量访问：

| 方法 | 功能 | 示例 |
|------|------|------|
| `SESSION.setAttribute(key, value)` | 设置会话属性 | `SESSION.setAttribute("user_id", 1)` |
| `SESSION.getAttribute(key)` | 获取会话属性 | `SESSION.getAttribute("user_id")` |

### 4. 服务注册表 (ServiceRegistry)

自动扫描 `pluginmeta/services/*.xml` 目录下的服务定义文件，将服务注册到内存中：

- **服务加载**: 应用启动时自动扫描并解析 XML 文件
- **服务执行**: 根据服务类型（rhino/SQL）调用相应执行器
- **热更新**: 修改 XML 文件后重启应用即可生效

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

### SQL 服务

```xml
<?xml version="1.0" encoding="UTF-8"?>
<service type="SQL" code="s_user_list" description="用户列表" datasource-id="test">
    <service-config><![CDATA[
        SELECT * FROM users WHERE status = 1
    ]]></service-config>
</service>
```

### 服务属性说明

| 属性 | 说明 | 示例 |
|------|------|------|
| `type` | 服务类型：rhino 或 SQL | `type="rhino"` |
| `code` | 服务唯一标识 | `code="s_hello_world"` |
| `description` | 服务描述 | `description="Hello World Service"` |
| `datasource-id` | 数据源 ID | `datasource-id="test"` |

### 参数定义

```xml
<param name="name" data-type="string" source="FORM"/>
```

| 属性 | 说明 |
|------|------|
| `name` | 参数名称 |
| `data-type` | 数据类型：string/int/long/double |
| `source` | 参数来源：FORM/USER_SESSION |

## API 接口

### 获取服务列表

```
GET /myeai/api/service/list
```

**响应示例**:
```json
{
    "status": "success",
    "services": ["s_hello_world", "s_add_numbers", "s_use_session"]
}
```

### 调用服务 (GET)

```
GET /myeai/api/service/{serviceCode}?param1=value1&param2=value2
```

**示例**:
```
GET /myeai/api/service/s_hello_world?name=Test
```

**响应示例**:
```json
{
    "status": "success",
    "message": "Hello from Rhino!",
    "params": "Test"
}
```

### 调用服务 (POST)

```
POST /myeai/api/service/{serviceCode}
Content-Type: application/json

{
    "param1": "value1",
    "param2": "value2"
}
```

**示例**:
```
POST /myeai/api/service/s_add_numbers
Content-Type: application/json

{
    "a": 10,
    "b": 20
}
```

**响应示例**:
```json
{
    "status": "success",
    "result": 30,
    "a": 10,
    "b": 20
}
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

应用启动后访问: http://localhost:8080/myeai

### 测试服务

```bash
# 获取服务列表
curl http://localhost:8080/myeai/api/service/list

# Hello World 服务
curl "http://localhost:8080/myeai/api/service/s_hello_world?name=Test"

# 加法运算服务
curl "http://localhost:8080/myeai/api/service/s_add_numbers?a=10&b=20"

# 设置会话
curl "http://localhost:8080/myeai/api/service/s_use_session?action=set&value=MyValue"
```

## 添加新服务

### 步骤 1: 创建服务定义 XML

在 `src/main/resources/pluginmeta/services/` 目录下创建新文件：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<service type="rhino" code="s_my_service" description="My Custom Service" datasource-id="test">
    <service-config><![CDATA[
        var ret = new java.util.HashMap();
        ret.put("status", "success");
        ret.put("data", "My custom service result");
        ret;
    ]]></service-config>
</service>
```

### 步骤 2: 重启应用

服务定义会在应用启动时自动加载，无需修改 Java 代码。

### 步骤 3: 调用服务

```bash
curl http://localhost:8080/myeai/api/service/s_my_service
```

## Rhino 脚本编写指南

### 基础语法

Rhino 脚本使用标准 JavaScript 语法，可以直接调用 Java 类：

```javascript
// 创建 Java HashMap
var ret = new java.util.HashMap();

// 设置属性
ret.put("status", "success");
ret.put("message", "Hello");

// 调用 plat API
var name = plat.req("name");
var result = plat.invokeService("s_other_service");

// 返回结果
ret;
```

### 全局对象

| 对象 | 说明 |
|------|------|
| `plat` | 平台核心 API |
| `SESSION` | 会话管理 |
| `LOGGER` | 日志记录器 |

### 示例脚本

```javascript
// 复杂业务逻辑示例
var ret = new java.util.HashMap();

// 获取参数
var userId = plat.req("user_id");

// 调用其他服务
var user = plat.invokeService("s_user_query", {id: userId});

// 业务处理
if (user != null && user.get("status") == "success") {
    ret.put("status", "success");
    ret.put("user", user.get("data"));
} else {
    ret.put("status", "error");
    ret.put("message", "User not found");
}

// 返回结果
ret;
```

## 与 eai-plat 的对比

| 特性 | My EAI Platform | eai-plat |
|------|----------------|----------|
| 服务定义 | XML + Rhino | XML + Rhino |
| plat 对象 | 基础实现 | 完整实现 |
| SESSION 对象 | 基础实现 | 完整实现 |
| 数据源 | 模拟实现 | 多数据源支持 |
| 流程引擎 | 未实现 | 完整流程引擎 |
| MQ 集成 | 未实现 | ActiveMQ/Kafka |
| SAP 集成 | 未实现 | SAP JCo3 |
| HTTP 客户端 | 未实现 | 完整 HTTP 客户端 |
| 分布式 | 未实现 | 分布式节点管理 |

## 扩展方向

以下是可以继续扩展的功能方向：

1. **数据源集成**: 添加真实数据库连接和 SQL 执行能力
2. **流程引擎**: 实现 eai-plat 的流程定义和执行机制
3. **MQ 集成**: 添加 ActiveMQ/Kafka 消息队列支持
4. **HTTP 客户端**: 实现 `plat.httpUtils` 工具函数
5. **用户认证**: 添加 JWT 认证机制
6. **热部署**: 支持服务配置的热更新（无需重启）
7. **报表引擎**: 集成 JasperReports

## 许可证

MIT License

## 作者

本项目用于学习和实验目的，基于聚龄 eai-plat 的架构设计。