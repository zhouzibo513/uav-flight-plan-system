# Swagger API文档使用说明

## 访问地址

启动项目后，可以通过以下地址访问Swagger UI：

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API文档JSON**: http://localhost:8080/v3/api-docs

## 功能说明

### 1. 已配置的模块

目前系统已为以下模块添加了完整的Swagger注解：

#### 认证管理 (Authentication)
- 用户注册 `/api/auth/register`
- 用户登录 `/api/auth/login`
- 用户登出 `/api/auth/logout`

### 2. 注解说明

项目中使用了以下Swagger注解：

- `@Tag`: 标记控制器分组
- `@Operation`: 描述接口功能
- `@Parameter`: 描述参数信息
- `@ApiResponses`: 描述响应结果
- `@Schema`: 描述数据模型字段

### 3. 如何添加新的API文档

当创建新的Controller时，请按照以下示例添加Swagger注解：

```java
@Tag(name = "模块名称", description = "模块描述")
@RestController
@RequestMapping("/api/xxx")
public class XxxController {
    
    @Operation(summary = "接口简要说明", description = "接口详细说明")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功"),
            @ApiResponse(responseCode = "500", description = "失败")
    })
    @PostMapping("/action")
    public Result<Xxx> action(
            @Parameter(description = "参数说明", required = true)
            @Valid @RequestBody XxxRequest request) {
        // 业务逻辑
    }
}
```

### 4. DTO和实体类注解

为DTO和实体类添加`@Schema`注解：

```java
@Data
@Schema(description = "对象描述")
public class XxxDTO {
    @Schema(description = "字段说明", example = "示例值")
    private String fieldName;
}
```

## 注意事项

1. Swagger文档会自动扫描`com.nuaa.uav.fpm.controller`包下的所有Controller
2. 确保在SecurityConfig中放行了Swagger相关路径
3. 生产环境建议关闭Swagger文档（设置`springdoc.swagger-ui.enabled=false`）

## 后续扩展

随着系统开发，需要为以下模块添加Swagger文档：

- 飞行计划管理 (Flight Plan)
- 无人机管理 (UAV Management)
- 驾驶员管理 (Pilot Management)
- 实时监控 (Real-time Monitoring)
- 审批管理 (Approval Management)
- 告警管理 (Alert Management)
- 系统配置 (System Configuration)
- 操作日志 (Operation Log)
