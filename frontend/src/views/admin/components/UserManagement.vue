<template>
  <div class="user-management">
    <!-- 筛选栏 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-form :inline="true" :model="filters" @submit.prevent>
          <el-form-item label="用户名">
            <el-input v-model="filters.username" placeholder="请输入用户名" clearable style="width: 160px" @clear="searchUsers" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="filters.role" placeholder="全部角色" clearable style="width: 140px" @clear="searchUsers">
              <el-option label="管理员" value="admin" />
              <el-option label="操作人员" value="operator" />
              <el-option label="审批人员" value="approver" />
              <el-option label="监控人员" value="monitor" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 120px" @clear="searchUsers">
              <el-option label="正常" :value="1" />
              <el-option label="冻结" :value="0" />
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
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 用户列表 -->
    <el-card class="user-list-card" shadow="never">
      <el-table :data="userList" stripe v-loading="loading" class="user-table">
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.roleCode)" size="small" effect="light">
              {{ row.roleName || getRoleText(row.roleCode) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '冻结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              type="warning" link size="small"
              :disabled="row.userId === 1"
              @click="freezeUser(row)"
            >
              冻结
            </el-button>
            <el-tag v-else type="danger" size="small">已冻结</el-tag>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshLeft } from '@element-plus/icons-vue'
import { getAdminUserList, freezeUser as freezeUserApi } from '@/api/admin'

const loading = ref(false)

// 筛选条件
const filters = reactive({
  username: '',
  role: '',
  status: null
})

// 分页
const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

const userList = ref([])

// 角色映射
const getRoleText = (role) => {
  const map = { admin: '管理员', operator: '操作人员', approver: '审批人员', monitor: '监控人员' }
  return map[role?.toLowerCase()] || role
}

const getRoleTagType = (role) => {
  const map = { admin: 'danger', operator: 'info', approver: 'warning', monitor: 'success' }
  return map[role?.toLowerCase()] || 'info'
}

// 加载用户列表
const loadUsers = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (filters.username) params.username = filters.username
    if (filters.role) params.role = filters.role
    if (filters.status !== null && filters.status !== '') params.status = filters.status

    const data = await getAdminUserList(params)
    if (data) {
      userList.value = data.records || []
      pagination.total = data.total || 0
    } else {
      userList.value = []
      pagination.total = 0
    }
  } catch (e) {
    ElMessage.error(e.message || '加载用户列表失败')
    userList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 搜索
const searchUsers = () => {
  pagination.pageNum = 1
  loadUsers()
}

// 重置筛选
const resetFilters = () => {
  filters.username = ''
  filters.role = ''
  filters.status = null
  pagination.pageNum = 1
  loadUsers()
}

// 冻结用户
const freezeUser = (row) => {
  if (row.userId === 1) {
    ElMessage.warning('系统管理员账号不能被冻结')
    return
  }
  ElMessageBox.confirm(`确定要冻结用户 ${row.username} 吗？冻结后该用户将无法登录系统。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await freezeUserApi(row.userId)
      ElMessage.success('用户已冻结')
      loadUsers()
    } catch (e) {
      ElMessage.error(e.message || '冻结失败')
    }
  })
}

// 分页
const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.pageNum = 1
  loadUsers()
}

const handlePageChange = (val) => {
  pagination.pageNum = val
  loadUsers()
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
