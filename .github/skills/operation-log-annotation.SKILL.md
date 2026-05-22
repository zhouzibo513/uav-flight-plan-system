名称: operation-log-annotation

描述:
  在当前项目中，当后端接口或业务方法需要“记录日志/操作日志”时，必须优先使用 @OperationLogRecord 注解，不再新增分散的手写日志逻辑。

触发条件:
  - 用户需求包含以下任一关键词：记录日志、操作日志、日志注解、AOP日志、审计日志、备份、恢复、权限、冻结、删除、导出。
  - 涉及后端 Java 代码（Controller/Service）。
  - 路径限制：当变更或生成的代码位于 `backend/uav-flight-plan-system/src/main/java/com/nuaa/uav/fpm/controller/admin/` 或 `backend/uav-flight-plan-system/src/main/java/com/nuaa/uav/fpm/service/` 下时，关于**重要操作**的持久化要求将被触发（更严格）。

行为规范（Agent / 开发者指南）:
  1. 需要记录操作时，优先在目标方法上添加注解：@OperationLogRecord(operation = "...")。
  1.1 对于判定为**重要操作**的场景（例如：用户管理（创建/冻结/删除）、权限变更、角色分配、数据备份/恢复、导出敏感数据、批量删除或其他可能影响系统安全/可用性的操作），除了添加注解外，必须确保操作日志被持久化保存到审计表中。默认做法：在目标方法上添加 @OperationLogRecord(operation = "...", logArgs = true/false) 并保证现有 AOP/持久化链路能将日志写入 `operation_log` 表；当注解机制无法覆盖（例如需要额外上下文或异步持久化策略），必须额外补充明确的手动持久化逻辑并在 PR 描述中说明原因.
  2. operation 命名建议使用大写下划线：
     - 新建计划：PLAN_CREATE
     - 更新计划：PLAN_UPDATE
     - 删除计划：PLAN_DELETE
     - 审批动作：PLAN_APPROVE / PLAN_REJECT
     - 登录/登出：USER_LOGIN / USER_LOGOUT
  3. 需要记录参数时设置 logArgs = true；敏感信息场景可设为 false。
  4. 除非注解机制无法覆盖，否则不要再额外编写重复的手动日志入库代码。
  5. 该规范仅适用于当前仓库，不作为全局规则。

快速检查清单（PR reviewer 用）:
  - 相关方法是否已加 @OperationLogRecord？
  - operation 是否语义清晰且命名规范？
  - 对于重要操作，是否不仅添加了注解，还确认了日志能被持久化（检查 `operation_log` 表是否有对应记录或 AOP 已正确配置）？
  - 是否错误地保留了重复手写日志逻辑？
  - 敏感参数场景是否关闭了 logArgs？

用途:
  - 供本项目代码生成/修改时自动遵循的日志注解规范。
