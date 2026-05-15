<template>
  <div class="app-header">
    <div class="header-left">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="header-right">
      <el-popover placement="bottom" width="300" trigger="click">
        <template #reference>
          <el-badge is-dot class="notification-icon">
            <el-icon :size="20" style="cursor: pointer"><Bell /></el-icon>
          </el-badge>
        </template>
        <div class="notification-content">
          <h4>消息通知</h4>
          <el-empty description="暂无新消息" :image-size="60" />
        </div>
      </el-popover>
      <el-dropdown @command="handleDropdownCommand">
        <span class="user-info">
          <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <span class="username">操作人员</span>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { Bell } from '@element-plus/icons-vue'

defineProps({
  currentTitle: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['command'])

const handleDropdownCommand = (command) => {
  emit('command', command)
}
</script>

<style>
.app-header {
  height: 100%;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
}
</style>
