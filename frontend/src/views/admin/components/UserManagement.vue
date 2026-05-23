<template>
  <div class="user-management">
    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="用户名">
            <el-input v-model="filters.username" placeholder="请输入用户名" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="filters.role" placeholder="全部角色" clearable style="width: 140px">
              <el-option label="管理员" value="admin" />
              <el-option label="操作人员" value="operator" />
              <el-option label="审批人员" value="approver" />
              <el-option label="监控人员" value="monitor" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="正常" value="normal" />
              <el-option label="冻结" value="frozen" />
              <el-option label="禁用" value="disabled" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchUsers">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="resetFilters">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
            <el-button type="success" @click="showAddDialog">
              <el-icon><Plus /></el-icon>
              新增用户
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 用户列表 -->
    <el-card class="user-list-card" shadow="never">
      <el-table :data="filteredUserList" stripe v-loading="loading" class="user-table">
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)" size="small" effect="light">
              {{ getRoleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'normal' ? 'success' : 'danger'" size="small">
              {{ row.status === 'normal' ? '正常' : row.status === 'frozen' ? '冻结' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="editUser(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 'normal'" 
              type="warning" link size="small" 
              @click="freezeUser(row)"
            >
              冻结
            </el-button>
            <el-button 
              v-else 
              type="success" link size="small" 
              @click="unfreezeUser(row)"
            >
              解冻
            </el-button>
            <el-button type="danger" link size="small" @click="deleteUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      :close-on-click-modal="false"
      class="modern-dialog"
    >
      <el-form :model="userForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="isAdd">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword" v-if="isAdd">
          <el-input v-model="userForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="操作人员" value="operator" />
            <el-option label="审批人员" value="approver" />
            <el-option label="监控人员" value="monitor" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio label="normal">正常</el-radio>
            <el-radio label="frozen">冻结</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUser">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshLeft, Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isAdd = ref(true)
const formRef = ref(null)

// 筛选条件
const filters = reactive({
  username: '',
  role: '',
  status: ''
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

// 用户表单
const userForm = reactive({
  userId: null,
  username: '',
  realName: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
  role: '',
  status: 'normal'
})

// 表单验证规则
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 模拟用户数据
const allUsers = ref([
  { userId: 1, username: 'admin', realName: '系统管理员', phone: '13812345678', email: 'admin@uav.com', role: 'admin', status: 'normal', createTime: '2024-01-01 00:00:00' },
  { userId: 2, username: 'operator', realName: '张飞手', phone: '13812345679', email: 'operator@uav.com', role: 'operator', status: 'normal', createTime: '2024-01-02 10:00:00' },
  { userId: 3, username: 'approver', realName: '李审批', phone: '13812345680', email: 'approver@uav.com', role: 'approver', status: 'normal', createTime: '2024-01-03 10:00:00' },
  { userId: 4, username: 'monitor', realName: '王监控', phone: '13812345681', email: 'monitor@uav.com', role: 'monitor', status: 'normal', createTime: '2024-01-04 10:00:00' },
  { userId: 5, username: 'freeze', realName: '冻结账号', phone: '13812345682', email: 'freeze@uav.com', role: 'operator', status: 'frozen', createTime: '2024-01-05 10:00:00' }
])

const filteredUserList = ref([])

// 角色映射
const getRoleText = (role) => {
  const map = { admin: '管理员', operator: '操作人员', approver: '审批人员', monitor: '监控人员' }
  return map[role] || role
}

const getRoleTagType = (role) => {
  const map = { admin: 'danger', operator: 'info', approver: 'warning', monitor: 'success' }
  return map[role] || 'info'
}

// 执行筛选
const applyFilter = () => {
  let result = [...allUsers.value]
  
  if (filters.username) {
    result = result.filter(u => u.username.includes(filters.username))
  }
  if (filters.role) {
    result = result.filter(u => u.role === filters.role)
  }
  if (filters.status) {
    result = result.filter(u => u.status === filters.status)
  }
  
  return result
}

// 加载数据
const loadUsers = () => {
  loading.value = true
  setTimeout(() => {
    const filtered = applyFilter()
    filteredUserList.value = filtered
    pagination.total = filtered.length
    loading.value = false
  }, 300)
}

// 搜索
const searchUsers = () => {
  loadUsers()
  ElMessage.success(`查询完成，共找到 ${filteredUserList.value.length} 条记录`)
}

// 重置筛选
const resetFilters = () => {
  filters.username = ''
  filters.role = ''
  filters.status = ''
  loadUsers()
  ElMessage.success('已重置筛选条件')
}

// 显示新增弹窗
const showAddDialog = () => {
  isAdd.value = true
  dialogTitle.value = '新增用户'
  Object.assign(userForm, {
    userId: null,
    username: '',
    realName: '',
    password: '',
    confirmPassword: '',
    phone: '',
    email: '',
    role: '',
    status: 'normal'
  })
  dialogVisible.value = true
}

// 编辑用户
const editUser = (row) => {
  isAdd.value = false
  dialogTitle.value = '编辑用户'
  Object.assign(userForm, {
    userId: row.userId,
    username: row.username,
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    role: row.role,
    status: row.status
  })
  dialogVisible.value = true
}

// 提交用户
const submitUser = async () => {
  await formRef.value?.validate()
  
  if (isAdd.value) {
    if (userForm.password !== userForm.confirmPassword) {
      ElMessage.error('两次输入的密码不一致')
      return
    }
    const newUser = {
      userId: allUsers.value.length + 1,
      username: userForm.username,
      realName: userForm.realName,
      phone: userForm.phone,
      email: userForm.email,
      role: userForm.role,
      status: userForm.status,
      createTime: new Date().toLocaleString()
    }
    allUsers.value.push(newUser)
    ElMessage.success('用户添加成功')
  } else {
    const index = allUsers.value.findIndex(u => u.userId === userForm.userId)
    if (index !== -1) {
      allUsers.value[index] = { ...allUsers.value[index], ...userForm }
      ElMessage.success('用户更新成功')
    }
  }
  dialogVisible.value = false
  loadUsers()
}

// 冻结用户
const freezeUser = (row) => {
  ElMessageBox.confirm(`确定要冻结用户 ${row.username} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 'frozen'
    ElMessage.success('用户已冻结')
    loadUsers()
  })
}

// 解冻用户
const unfreezeUser = (row) => {
  ElMessageBox.confirm(`确定要解冻用户 ${row.username} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 'normal'
    ElMessage.success('用户已解冻')
    loadUsers()
  })
}

// 删除用户
const deleteUser = (row) => {
  ElMessageBox.confirm(`确定要删除用户 ${row.username} 吗？此操作不可恢复！`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'error'
  }).then(() => {
    const index = allUsers.value.findIndex(u => u.userId === row.userId)
    if (index !== -1) {
      allUsers.value.splice(index, 1)
      ElMessage.success('用户已删除')
      loadUsers()
    }
  })
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
}

const handlePageChange = (val) => {
  pagination.pageNum = val
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-management {
  padding: 0;
}

.filter-card {
  border-radius: 16px;
  margin-bottom: 20px;
  border: 1px solid #e2e8f0;
}

.filter-card :deep(.el-card__body) {
  padding: 16px;
}

.user-list-card {
  border-radius: 16px;
  border: 1px solid #e2e8f0;
}

.user-table :deep(.el-table__header th) {
  background: #f8fafc;
  color: #475569;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>