---
applyTo: "backend/uav-flight-plan-system/src/main/java/com/nuaa/uav/fpm/**/*.java"
---

# Backend Generation Skill — 项目约定

目的：规范在本仓库中生成后端 Java 代码时的风格与约定，特别是方法注释必须使用单行注释（`//`）。

核心规则：
- 每当生成或修改 Java 后端源文件（位于 `backend/uav-flight-plan-system/src/main/java/com/nuaa/uav/fpm/` 下）时，**每个方法前都必须添加一行单行注释**，注释使用 `//` 开头，简洁描述该方法的职责（不使用 `/** ... */` 或 `/* ... */` 块注释用于方法说明）。
- 注释位置：紧贴方法签名上一行，示例：

```java
// 返回管理员仪表盘统计数据
public Result<AdminDashboardVO> stats(Authentication authentication) {
    ...
}
```

- 注释内容要求：
  - 使用中文（与项目约定一致），一句话概述方法功能，动词开头，长度控制在 80 字符内；
  - 私有方法也必须注释；构造函数、静态工具方法、重载方法亦同；
  - 注释不得包含敏感信息或长篇实现细节（实现细节放在方法体内的短注释或单元测试中）。

其他约定（非强制，但推荐遵守）：
- 生成代码应遵循项目现有风格（Lombok 注解、`Result` 统一返回结构、`@OperationLogRecord` 用于审计的地方等）。
- 若方法实现可能抛出运行时异常，注释可在末尾简短标注可能的错误（例如：`// 读取文件，找不到文件时抛出 IllegalArgumentException`）。
- Controller 层方法注释示例需标明接口语义；Service 层方法注释示例需侧重业务行为与事务性。

示例（Controller）：

```java
// 触发系统数据备份，生成 SQL 备份文件并写入 backup_record
@PostMapping("/data")
public Result<BackupRecord> backup(@AuthenticationPrincipal Object principal, Authentication authentication) {
    ...
}
```

示例（Service）：

```java
// 构建并返回本次备份的 SQL 脚本字符串（包含 INSERT 语句）
private String buildBackupScript(Connection connection) throws SQLException {
    ...
}
```

注意事项：
- 该 skill 只约束本仓库 Java 后端文件。若生成前端或其它语言代码，请在相应语言的 skill 中另行约定注释风格。
- 本文件为行为约定文档，供代码生成/审查机器人使用，也可供开发者参考。

维护：若你希望增加额外格式（例如注释中包含 issue id、作者或行级标签），请提交 PR 更新本文件并说明兼容策略。
