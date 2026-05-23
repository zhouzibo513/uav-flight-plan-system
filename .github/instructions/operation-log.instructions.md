---
applyTo: "backend/uav-flight-plan-system/src/main/java/com/nuaa/uav/fpm/**/*.java"
---
在本项目中，凡是用户要求“记录日志/操作日志/审计日志”的后端 Java 代码修改，默认优先使用 @OperationLogRecord 注解实现。

执行规则:
- 优先在目标方法上添加 @OperationLogRecord(operation = "...")。
- operation 使用业务语义化常量（如 PLAN_CREATE、PLAN_UPDATE、USER_LOGIN）。
- 仅当注解机制无法覆盖时，才考虑补充手写日志代码，并说明原因。
- 不要引入与现有 AOP 日志链路重复的实现。

范围限制:
- 仅对当前仓库生效。
- 仅用于 backend/uav-flight-plan-system 下的 Java 代码。
