名称: operation-log-annotation

描述:
  在当前项目中，当后端接口或业务方法需要“记录日志/操作日志”时，必须优先使用 @OperationLogRecord 注解，不再新增分散的手写日志逻辑。

触发条件:
  - 用户需求包含以下任一关键词：记录日志、操作日志、日志注解、AOP日志、审计日志。
  - 涉及后端 Java 代码（Controller/Service）。

行为规范（Agent / 开发者指南）:
  1. 需要记录操作时，优先在目标方法上添加注解：@OperationLogRecord(operation = "...")。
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
  - 是否错误地保留了重复手写日志逻辑？
  - 敏感参数场景是否关闭了 logArgs？

用途:
  - 供本项目代码生成/修改时自动遵循的日志注解规范。
