<template>
  <div class="role-management">
    <el-row :gutter="24">
      <!-- 左侧：角色列表 -->
      <el-col :xs="24" :md="8">
        <el-card class="role-list-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>角色列表</span>
              <el-button type="primary" size="small" @click="showAddRoleDialog">
                <el-icon><Plus /></el-icon>
                新增角色
              </el-button>
            </div>
          </template>
          <div class="role-list">
            <div 
              v-for="role in roles" 
              :key="role.roleId" 
              class="role-item"
              :class="{ active: selectedRole?.roleId === role.roleId }"
              @click="selectRole(role)"
            >
              <div class="role-info">
                <el-icon><Lock /></el-icon>
                <div>
                  <div class="role-name">{{ role.roleName }}</div>
                  <div class="role-code">{{ role.roleCode }}</div>
                </div>
              </div>
              <div class="role-actions">
                <el-button type="primary" link size="small" @click.stop="editRole(role)">编辑</el-button>
                <el-button type="danger" link size="small" @click.stop="deleteRole(role)">删除</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：权限配置 -->
      <el-col :xs="24" :md="16">
        <el-card class="permission-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>权限配置 - {{ selectedRole?.roleName || '请选择角色' }}</span>
              <el-button 
                type="primary" 
                size="small" 
                :disabled="!selectedRole"
                @click="savePermissions"
              >
                <el-icon><Check /></el-icon>
                保存权限
              </el-button>
            </div>
          </template>
          <div v-if="selectedRole" class="permission-tree">
            <div class="permission-group" v-for="group in permissionGroups" :key="group.name">
              <div class="group-title">{{ group.name }}</div>
              <el-checkbox-group v-model="selectedPermissions">
                <el-checkbox 
                  v-for="perm in group.permissions" 
                  :key="perm.value" 
                  :label="perm.value"
                  :disabled="perm.disabled"
                >
                  {{ perm.label }}
                </el-checkbox>
              </el-checkbox-group>
            </div>
          </div>
          <el-empty v-else description="请从左侧选择一个角色" :image-size="100" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog
      v-model="roleDialogVisible"
      :title="roleDialogTitle"
      width="450px"
      :close-on-click-modal="false"
    >
      <el-form :model="roleForm" :rules="roleRules" ref="roleFormRef" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRole">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Check, Lock } from '@element-plus/icons-vue'

const roleDialogVisible = ref(false)
const roleDialogTitle = ref('新增角色')
const isAddRole = ref(true)
const roleFormRef = ref(null)
const selectedRole = ref(null)
const selectedPermissions = ref([])

// 角色数据
const roles = ref([
  { roleId: 1, roleName: '管理员', roleCode: 'admin', description: '系统最高权限，拥有所有操作权限' },
  { roleId: 2, roleName: '操作人员', roleCode: 'operator', description: '可以创建和提交飞行计划' },
  { roleId: 3, roleName: '审批人员', roleCode: 'approver', description: '可以审批飞行计划' },
  { roleId: 4, roleName: '监控人员', roleCode: 'monitor', description: '可以实时监控飞行任务' }
])

// 角色表单
const roleForm = reactive({
  roleId: null,
  roleName: '',
  roleCode: '',
  description: ''
})

const roleRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

// 权限分组
const permissionGroups = [
  {
    name: '飞行计划管理',
    permissions: [
      { label: '查看飞行计划', value: 'plan:view', disabled: false },
      { label: '创建飞行计划', value: 'plan:create', disabled: false },
      { label: '编辑飞行计划', value: 'plan:edit', disabled: false },
      { label: '删除飞行计划', value: 'plan:delete', disabled: false },
      { label: '提交飞行计划', value: 'plan:submit', disabled: false }
    ]
  },
  {
    name: '审批管理',
    permissions: [
      { label: '查看待审批计划', value: 'approve:view', disabled: false },
      { label: '通过审批', value: 'approve:pass', disabled: false },
      { label: '驳回审批', value: 'approve:reject', disabled: false },
      { label: '退回补充', value: 'approve:return', disabled: false }
    ]
  },
  {
    name: '监控管理',
    permissions: [
      { label: '查看实时监控', value: 'monitor:view', disabled: false },
      { label: '查看告警记录', value: 'monitor:alert', disabled: false },
      { label: '导出监控数据', value: 'monitor:export', disabled: false }
    ]
  },
  {
    name: '系统管理',
    permissions: [
      { label: '用户管理', value: 'system:user', disabled: false },
      { label: '角色管理', value: 'system:role', disabled: false },
      { label: '日志查看', value: 'system:log', disabled: false },
      { label: '系统配置', value: 'system:config', disabled: false }
    ]
  }
]

// 选择角色
const selectRole = (role) => {
  selectedRole.value = role
  // 模拟加载该角色的已有权限
  if (role.roleCode === 'admin') {
    selectedPermissions.value = ['plan:view', 'plan:create', 'plan:edit', 'plan:delete', 'plan:submit', 'approve:view', 'approve:pass', 'approve:reject', 'approve:return', 'monitor:view', 'monitor:alert', 'monitor:export', 'system:user', 'system:role', 'system:log', 'system:config']
  } else if (role.roleCode === 'operator') {
    selectedPermissions.value = ['plan:view', 'plan:create', 'plan:edit', 'plan:submit']
  } else if (role.roleCode === 'approver') {
    selectedPermissions.value = ['plan:view', 'approve:view', 'approve:pass', 'approve:reject', 'approve:return']
  } else if (role.roleCode === 'monitor') {
    selectedPermissions.value = ['plan:view', 'monitor:view', 'monitor:alert', 'monitor:export']
  }
}

// 保存权限
const savePermissions = () => {
  ElMessage.success(`角色 "${selectedRole.value?.roleName}" 的权限已保存`)
}

// 显示新增角色弹窗
const showAddRoleDialog = () => {
  isAddRole.value = true
  roleDialogTitle.value = '新增角色'
  roleForm.roleId = null
  roleForm.roleName = ''
  roleForm.roleCode = ''
  roleForm.description = ''
  roleDialogVisible.value = true
}

// 编辑角色
const editRole = (role) => {
  isAddRole.value = false
  roleDialogTitle.value = '编辑角色'
  Object.assign(roleForm, role)
  roleDialogVisible.value = true
}

// 提交角色
const submitRole = async () => {
  await roleFormRef.value?.validate()
  if (isAddRole.value) {
    const newRole = {
      roleId: roles.value.length + 1,
      ...roleForm
    }
    roles.value.push(newRole)
    ElMessage.success('角色添加成功')
  } else {
    const index = roles.value.findIndex(r => r.roleId === roleForm.roleId)
    if (index !== -1) {
      roles.value[index] = { ...roles.value[index], ...roleForm }
      ElMessage.success('角色更新成功')
    }
  }
  roleDialogVisible.value = false
}

// 删除角色
const deleteRole = (role) => {
  ElMessageBox.confirm(`确定要删除角色 "${role.roleName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = roles.value.findIndex(r => r.roleId === role.roleId)
    if (index !== -1) {
      roles.value.splice(index, 1)
      if (selectedRole.value?.roleId === role.roleId) {
        selectedRole.value = null
      }
      ElMessage.success('角色已删除')
    }
  })
}
</script>

<style scoped>
.role-management {
  padding: 0;
}

.role-list-card, .permission-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
  color: #1e293b;
}

.role-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 500px;
  overflow-y: auto;
}

.role-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 12px;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.2s;
}

.role-item:hover {
  background: #f1f5f9;
}

.role-item.active {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border: 1px solid #3b82f6;
}

.role-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.role-name {
  font-weight: 600;
  color: #1e293b;
}

.role-code {
  font-size: 11px;
  color: #64748b;
}

.permission-group {
  margin-bottom: 24px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 12px;
}

.group-title {
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e2e8f0;
}

.permission-group :deep(.el-checkbox) {
  margin-right: 16px;
  margin-bottom: 8px;
}
</style>