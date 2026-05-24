---
applyTo: "backend/uav-flight-plan-system/src/test/java/com/nuaa/uav/fpm/**/*Test.java"
---

# Backend Unit Test Skill — 接口级单元测试规范

目的：确保每个新增的后端接口都有对应的单元测试覆盖核心业务逻辑，避免回归缺陷。

触发条件：
- 新增或修改 Controller / Service 层的接口方法时，必须编写对应的单元测试
- 包括但不限于：审批操作、计划 CRUD、风险研判、流程跟踪等业务方法

行为规范（Agent / 开发者指南）:

1. **每个 Service 层公开方法至少对应一个单元测试类**：
   - 测试类放在 `src/test/java/com/nuaa/uav/fpm/service/` 下
   - 文件名格式：`{被测类名}Test.java`（例如 `ApproverPlanServiceTest.java`）
   - 使用 `@ExtendWith(MockitoExtension.class)` 启用 Mockito

2. **遵循项目现有测试风格**（参考 FlightPlanServiceTest）：
   - 使用 `@Mock` 标注依赖的 Mapper 或 Service
   - 使用 `@InjectMocks` 标注被测 Service
   - 使用 `when().thenReturn()` 模拟依赖行为
   - 使用 `verify()` 验证交互（如 Mapper 调用次数、参数）
   - 使用 `ArgumentCaptor` 捕获并验证传入 Mapper 的参数

3. **至少覆盖以下场景**：
   - **正常流程**：验证接口在正常输入下返回正确结果
   - **异常流程**：验证接口在异常情况下（如数据不存在、状态不匹配、权限不足）抛出正确的异常或返回错误
   - **边界条件**：如分页、空列表、Null 参数等

4. **Method 注释要求**：
   - 每个 `@Test` 方法上方加一行 `//` 注释，说明测试场景
   - 方法名建议使用 `{方法名}_{场景}` 格式（如 `approvePlan_shouldSucceedWhenPlanIsPending`）

5. **不属于本 Skill 范围**：
   - Controller 层集成测试（如需，可单独创建 Controller 测试）
   - 前端测试
   - 已存在接口的微小改动（只改文案/日志的不需测试）

快速检查清单（PR reviewer 用）：
- 新增的 Service 方法是否有对应的 `*Test.java`？
- 是否覆盖了正常流程 + 至少一种异常流程？
- 是否使用了 Mockito 验证关键交互（verify / ArgumentCaptor）？
- 是否使用了项目已有的测试依赖（JUnit 5 + Mockito）？

示例（Controller）：

```java
// Controller 方法
@PostMapping("/plan/{planId}/approve")
public Result<Void> approve(...) { ... }
```

对应测试应覆盖：
- approve_shouldUpdateStatusWhenPlanIsPending → 正常通过
- approve_shouldThrowWhenPlanNotFound → 计划不存在
- approve_shouldThrowWhenPlanNotPending → 计划非待审批状态

示例（测试代码结构）：

```java
@ExtendWith(MockitoExtension.class)
class ApproverPlanServiceTest {

    @Mock
    private FlightPlanMapper flightPlanMapper;

    @Mock
    private PlanAuditRecordMapper planAuditRecordMapper;

    @Mock
    private ApprovalFlowEventMapper approvalFlowEventMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ApproverPlanService approverPlanService;

    // 审批通过-计划处于待审批状态时，应更新状态并写入记录
    @Test
    void approvePlan_shouldSucceedWhenPlanIsPending() {
        // Arrange
        FlightPlanDetailVO detail = new FlightPlanDetailVO();
        detail.setPlanId(1L);
        detail.setStatus(1);
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(1L)).thenReturn(detail);
        when(flightPlanMapper.updatePlanStatus(1L, 2)).thenReturn(1);
        User user = new User();
        user.setRealName("审批人");
        when(userMapper.findById(100L)).thenReturn(user);

        // Act
        approverPlanService.approvePlan(1L, 100L, "同意");

        // Assert
        verify(flightPlanMapper).updatePlanStatus(1L, 2);
        verify(planAuditRecordMapper).insert(any(PlanAuditRecord.class));
        verify(approvalFlowEventMapper).insert(any(ApprovalFlowEvent.class));
    }
}
```

维护：若有新的测试框架引入或测试约定变更，请提交 PR 更新本文件。
