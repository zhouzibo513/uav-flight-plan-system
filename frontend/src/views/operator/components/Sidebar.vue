<template>
  <aside class="side-nav">
    <div class="side-title">
      <div class="side-logo">UAV</div>
      <div>
        <h2>无人机飞行计划管理系统</h2>
        <p>UAV Flight Plan Management System</p>
      </div>
    </div>

    <nav class="menu-list">
      <button
        v-for="item in menuList"
        :key="item.key"
        :class="['menu-button', { active: activeMenu === item.key }]"
        @click="$emit('menu-change', item.key)"
      >
        <span class="menu-icon">{{ item.icon }}</span>
        <span>{{ item.name }}</span>
      </button>

      <button class="menu-button logout-menu-button" @click="$emit('logout')">
        <span class="menu-icon">⎋</span>
        <span>退出登录</span>
      </button>
    </nav>
  </aside>
</template>

<script setup>
defineProps({
  activeMenu: {
    type: String,
    default: 'dashboard'
  }
})

defineEmits(['menu-change', 'logout'])

const menuList = [
  { key: 'dashboard', name: '首页', icon: '▦' },
  { key: 'create', name: '新建飞行计划', icon: '✦' },
  { key: 'myPlans', name: '我的计划', icon: '📄' },
  { key: 'airspace', name: '空域校验', icon: '◎' },
  { key: 'drafts', name: '草稿箱', icon: '📝' },
  { key: 'profile', name: '个人中心', icon: '☻' }
]
</script>

<style scoped>
.side-nav {
  height: 100vh;
  padding: 18px 12px;
  background: linear-gradient(180deg, #e8f5ff 0%, #f3faff 50%, #f8fcff 100%);
  color: #0f2f4a;
  border-right: 1px solid rgba(14, 165, 233, 0.12);
  display: flex;
  flex-direction: column;
}

.side-title {
  min-height: 66px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 4px 18px;
  border-bottom: 1px solid rgba(14, 165, 233, 0.14);
}

.side-logo {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: linear-gradient(135deg, #38bdf8, #0ea5e9);
  color: #ffffff;
  display: grid;
  place-items: center;
  font-size: 13px;
  font-weight: 900;
  flex-shrink: 0;
}

.side-title h2 {
  margin: 0;
  font-size: 13px;
  line-height: 1.35;
  color: #0f2f4a;
  font-weight: 900;
}

.side-title p {
  margin: 4px 0 0;
  color: #6b879b;
  font-size: 10px;
  line-height: 1.3;
}

.menu-list {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.menu-button {
  height: 44px;
  border: none;
  border-radius: 14px;
  padding: 0 12px;
  background: transparent;
  color: #35566f;
  display: flex;
  align-items: center;
  gap: 10px;
  text-align: left;
  cursor: pointer;
  transition: 0.18s ease;
  font-weight: 700;
}

.menu-button:hover,
.menu-button.active {
  color: #ffffff;
  background: linear-gradient(90deg, #38bdf8, #0ea5e9);
}

.menu-icon {
  width: 28px;
  height: 28px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: rgba(14, 165, 233, 0.12);
  flex-shrink: 0;
}

.logout-menu-button {
  margin-top: 10px;
  color: #dc2626;
  background: rgba(254, 242, 242, 0.85);
  border: 1px solid rgba(248, 113, 113, 0.26);
}

.logout-menu-button .menu-icon {
  background: rgba(248, 113, 113, 0.16);
}

.logout-menu-button:hover {
  color: #ffffff;
  background: #ef4444;
}
</style>
