<template>
  <div class="message-notification-page">
    <!-- 发送通知卡片 -->
    <el-card class="send-card">
      <template #header>
        <div class="card-header">
          <h3>发送消息通知</h3>
          <el-tag type="info" effect="dark" round>管理员专用</el-tag>
        </div>
      </template>

      <el-form :model="form" label-width="100px" class="send-form">
        <el-form-item label="发送范围">
          <el-radio-group v-model="form.sendMode" @change="onModeChange">
            <el-radio-button value="all">
              <el-icon><Connection /></el-icon>
              全体成员
            </el-radio-button>
            <el-radio-button value="single">
              <el-icon><User /></el-icon>
              指定成员
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.sendMode === 'single'" label="接收人">
          <el-select
            v-model="form.userId"
            placeholder="请选择接收人"
            filterable
            clearable
            style="width: 320px"
          >
            <el-option
              v-for="u in userList"
              :key="u.userId"
              :label="`${u.realName}（${u.username}）— ${roleLabel(u.roleCode)}`"
              :value="u.userId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="通知标题">
          <el-input v-model="form.title" placeholder="请输入通知标题" maxlength="128" show-word-limit />
        </el-form-item>

        <el-form-item label="通知内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            placeholder="请输入通知内容"
            maxlength="512"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="sending" @click="handleSend">
            <el-icon><Promotion /></el-icon>
            {{ form.sendMode === 'all' ? '发送给全体成员' : '发送通知' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 发送记录 -->
    <el-card class="history-card">
      <template #header>
        <div class="card-header">
          <h3>最近发送记录</h3>
          <el-button @click="loadHistory">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table :data="historyList" stripe v-loading="historyLoading">
        <el-table-column prop="notifId" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="范围" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isBroadcast" type="warning" size="small">全体</el-tag>
            <el-tag v-else type="info" size="small">个人</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发送时间" width="170" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Connection, User, Promotion, Refresh } from '@element-plus/icons-vue'
import { sendToUser, broadcastNotification, getAllUsersSimple, getMyNotifications } from '@/api/notification'

const sending = ref(false)
const historyLoading = ref(false)
const userList = ref([])
const historyList = ref([])

const form = reactive({
  sendMode: 'all',
  userId: null,
  title: '',
  content: ''
})

const roleLabel = (code) => {
  const map = { ADMIN: '管理员', OPERATOR: '操作员', APPROVER: '审批员', MONITOR: '监控员' }
  return map[code] || code
}

const onModeChange = () => {
  if (form.sendMode === 'all') {
    form.userId = null
  }
}

const loadUsers = async () => {
  try {
    userList.value = await getAllUsersSimple()
  } catch {
    // ignore
  }
}

const loadHistory = async () => {
  historyLoading.value = true
  try {
    const result = await getMyNotifications({ pageNum: 1, pageSize: 20 })
    historyList.value = (result.records || []).map(r => ({
      ...r,
      isBroadcast: r.title && historyList.value.length > 0
        ? historyList.value.some(h => h.title === r.title && h.createTime === r.createTime)
        : false
    }))
  } catch {
    historyList.value = []
  } finally {
    historyLoading.value = false
  }
}

const handleSend = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入通知标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入通知内容')
    return
  }
  if (form.sendMode === 'single' && !form.userId) {
    ElMessage.warning('请选择接收人')
    return
  }

  sending.value = true
  try {
    if (form.sendMode === 'all') {
      const result = await broadcastNotification({
        title: form.title.trim(),
        content: form.content.trim(),
        type: '0'
      })
      ElMessage.success(`广播通知已发送，覆盖 ${result.sent} 名用户`)
    } else {
      await sendToUser({
        userId: form.userId,
        title: form.title.trim(),
        content: form.content.trim(),
        type: 0
      })
      ElMessage.success('通知已发送')
    }
    resetForm()
    loadHistory()
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  } finally {
    sending.value = false
  }
}

const resetForm = () => {
  form.sendMode = 'all'
  form.userId = null
  form.title = ''
  form.content = ''
}

onMounted(() => {
  loadUsers()
  loadHistory()
})
</script>

<style scoped>
.message-notification-page {
  max-width: 1000px;
  margin: 0 auto;
}

.send-card,
.history-card {
  border-radius: 16px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.send-form {
  margin-top: 8px;
}

.send-form :deep(.el-form-item__label) {
  font-weight: 500;
}

@media (max-width: 768px) {
  .send-form :deep(.el-select) {
    width: 100% !important;
  }
}
</style>
