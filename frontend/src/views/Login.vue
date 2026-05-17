<template>
  <!-- 初始化检查中，避免一瞬间空白或误显示角色页面 -->
  <div v-if="!authChecked" class="auth-loading"></div>

  <!-- 登录页面 -->
  <div v-else-if="!isLogin" class="login-page">
    <div class="login-bg">
      <div class="grid"></div>
    </div>

    <main class="login-main">
      <section class="login-intro">
        <el-tag effect="dark" type="primary" round>
          UAV Flight Plan Management System
        </el-tag>

        <h1>无人机飞行计划管理系统</h1>

        <p>
          以智能化低空管控为核心，构建飞行计划、任务协同与安全监管一体化平台，
          让每一次无人机飞行都更高效、更规范、更可控。
        </p>

        <div class="intro-list">
          <div>
            <strong>智控低空</strong>
            <span>汇聚飞行任务信息，提升低空运行管理效率</span>
          </div>

          <div>
            <strong>协同流转</strong>
            <span>连接计划提交、审批复核与任务执行全过程</span>
          </div>

          <div>
            <strong>安全护航</strong>
            <span>强化飞行状态感知，保障无人机任务稳定运行</span>
          </div>
        </div>
      </section>

      <section class="login-card">
        <div class="login-title">
          <div>
            <span>WELCOME</span>
            <h2>系统登录</h2>
          </div>
          <div class="login-logo">UAV</div>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          label-position="top"
          size="large"
        >
          <el-form-item label="账号" prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入账号"
              clearable
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              show-password
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><Key /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <div class="login-options">
            <el-checkbox v-model="rememberMe">记住账号</el-checkbox>
            <el-link type="primary" @click="goToRegister">注册账号</el-link>
          </div>

          <el-button
            type="primary"
            class="login-btn"
            :loading="loginLoading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form>

        <div class="test-account">
          <p>测试账号，统一密码：<strong>123456</strong></p>

          <div class="account-buttons">
            <el-button @click="fillAccount('operator')">
              操作人员
            </el-button>

            <el-button type="success" @click="fillAccount('approver')">
              审批人员
            </el-button>

            <el-button type="warning" @click="fillAccount('monitor')">
              监控人员
            </el-button>

            <el-button type="danger" @click="fillAccount('admin')">
              管理员
            </el-button>
          </div>

          <span>异常账号：freeze / disabled / deleted</span>
        </div>
      </section>
    </main>
  </div>

  <!-- 登录后页面 -->
  <div v-else class="role-page">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Key, User } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const authChecked = ref(false)
const isLogin = ref(false)

const loginLoading = ref(false)
const rememberMe = ref(false)
const loginFormRef = ref(null)

const loginForm = reactive({
  username: localStorage.getItem('uav_remember_username') || '',
  password: ''
})

const currentUser = reactive({
  username: '',
  name: '',
  role: '',
  roleName: ''
})

const loginRules = {
  username: [
    { required: true, message: '账号不能为空', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' }
  ]
}

const userDatabase = [
  {
    username: 'operator',
    password: '123456',
    name: '无人机操作人员',
    role: 'operator',
    status: 'normal'
  },
  {
    username: 'approver',
    password: '123456',
    name: '飞行计划审批人员',
    role: 'approver',
    status: 'normal'
  },
  {
    username: 'monitor',
    password: '123456',
    name: '飞行监控人员',
    role: 'monitor',
    status: 'normal'
  },
  {
    username: 'admin',
    password: '123456',
    name: '系统管理员',
    role: 'admin',
    status: 'normal'
  },
  {
    username: 'freeze',
    password: '123456',
    name: '冻结账号',
    role: 'operator',
    status: 'frozen'
  },
  {
    username: 'disabled',
    password: '123456',
    name: '禁用账号',
    role: 'operator',
    status: 'disabled'
  },
  {
    username: 'deleted',
    password: '123456',
    name: '删除账号',
    role: 'operator',
    status: 'deleted'
  }
]

const roleConfig = {
  operator: {
    roleName: '无人机操作人员',
    pageTitle: '操作人员界面',
    route: '/operator/home'
  },
  approver: {
    roleName: '审批人员',
    pageTitle: '审批人员界面',
    route: '/approver/home'
  },
  monitor: {
    roleName: '监控人员',
    pageTitle: '监控人员界面',
    route: '/monitor/home'
  },
  admin: {
    roleName: '系统管理员',
    pageTitle: '管理员界面',
    route: '/admin/home'
  }
}

function fillAccount(username) {
  loginForm.username = username
  loginForm.password = '123456'
}

function getRoleRoute(role) {
  return roleConfig[role]?.route || '/login'
}

function clearLoginState() {
  localStorage.removeItem('uav_token')
  localStorage.removeItem('uav_role')
  localStorage.removeItem('uav_user')
  sessionStorage.removeItem('uav_session_login')

  currentUser.username = ''
  currentUser.name = ''
  currentUser.role = ''
  currentUser.roleName = ''
}

function restoreCurrentUser() {
  const rawUser = localStorage.getItem('uav_user')

  if (!rawUser) return

  try {
    const savedUser = JSON.parse(rawUser)

    currentUser.username = savedUser.username || ''
    currentUser.name = savedUser.name || ''
    currentUser.role = savedUser.role || ''
    currentUser.roleName = savedUser.roleName || ''
  } catch {
    localStorage.removeItem('uav_user')
  }
}

/**
 * 认证检查：
 * 1. 没有 token / role / 本次会话登录标记时，不允许访问任何角色页面。
 * 2. 已登录但访问了别人的角色页面，会自动跳回自己的角色首页。
 * 3. 访问 /login 时，如果已登录，会自动进入自己的角色首页。
 */
async function checkAuthRoute() {
  const token = localStorage.getItem('uav_token')
  const role = localStorage.getItem('uav_role')
  const sessionLogin = sessionStorage.getItem('uav_session_login') === '1'

  if (!token || !role || !sessionLogin) {
    clearLoginState()
    isLogin.value = false

    if (route.path !== '/login') {
      await router.replace('/login')
    }

    authChecked.value = true
    return
  }

  const targetRoute = getRoleRoute(role)

  if (targetRoute === '/login') {
    clearLoginState()
    isLogin.value = false

    if (route.path !== '/login') {
      await router.replace('/login')
    }

    authChecked.value = true
    return
  }

  restoreCurrentUser()
  isLogin.value = true

  if (route.path === '/' || route.path === '/login') {
    await router.replace(targetRoute)
    authChecked.value = true
    return
  }

  if (route.path !== targetRoute) {
    await router.replace(targetRoute)
    authChecked.value = true
    return
  }

  authChecked.value = true
}

function handleLogin() {
  loginFormRef.value.validate((valid) => {
    if (!valid) return

    loginLoading.value = true

    setTimeout(async () => {
      try {
        const user = userDatabase.find((item) => item.username === loginForm.username)

        if (!user) {
          ElMessage.error('账号不存在')
          return
        }

        if (user.status === 'frozen') {
          ElMessage.error('该账号已被冻结，请联系管理员')
          return
        }

        if (user.status === 'disabled') {
          ElMessage.error('该账号已被禁用，请联系管理员')
          return
        }

        if (user.status === 'deleted') {
          ElMessage.error('该账号已被删除，无法登录')
          return
        }

        if (user.password !== loginForm.password) {
          ElMessage.error('账号或密码错误')
          return
        }

        const role = roleConfig[user.role]

        if (!role) {
          ElMessage.error('当前账号角色异常，无法进入系统')
          return
        }

        currentUser.username = user.username
        currentUser.name = user.name
        currentUser.role = user.role
        currentUser.roleName = role.roleName

        const token = `mock-token-${user.role}-${Date.now()}`

        localStorage.setItem('uav_token', token)
        localStorage.setItem('uav_role', user.role)
        localStorage.setItem(
          'uav_user',
          JSON.stringify({
            username: user.username,
            name: user.name,
            role: user.role,
            roleName: role.roleName
          })
        )

        sessionStorage.setItem('uav_session_login', '1')

        if (rememberMe.value) {
          localStorage.setItem('uav_remember_username', user.username)
        } else {
          localStorage.removeItem('uav_remember_username')
        }

        isLogin.value = true
        authChecked.value = true

        await router.replace(role.route)

        ElMessage.success(`登录成功，已进入${role.pageTitle}`)
      } catch {
        ElMessage.error('网络异常，请重新登录')
      } finally {
        loginLoading.value = false
      }
    }, 600)
  })
}

function goToRegister() {
  router.push('/register')
}

onMounted(() => {
  checkAuthRoute()
})

watch(
  () => route.path,
  () => {
    checkAuthRoute()
  }
)
</script>

<style scoped>
.auth-loading {
  min-height: 100vh;
  background:
    radial-gradient(circle at 82% 6%, rgba(125, 211, 252, 0.22), transparent 34%),
    linear-gradient(135deg, #f5fbff 0%, #eef8ff 50%, #e9f5ff 100%);
}

.login-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #06111f;
}

.login-bg {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(
      90deg,
      rgba(3, 13, 28, 0.56) 0%,
      rgba(3, 13, 28, 0.38) 42%,
      rgba(3, 13, 28, 0.16) 100%
    ),
    linear-gradient(
      180deg,
      rgba(3, 13, 28, 0.08) 0%,
      rgba(3, 13, 28, 0.18) 100%
    ),
    url("@/assets/images/login-bg2.jpg");
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

.grid {
  position: absolute;
  inset: 0;
  opacity: 0.34;
  background:
    linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 46px 46px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.75), transparent 85%);
}

.login-main {
  position: relative;
  z-index: 2;
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.1fr 430px;
  align-items: center;
  gap: 64px;
  padding: 60px 9%;
}

.login-intro {
  color: white;
  max-width: 700px;
  text-shadow: 0 8px 24px rgba(0, 0, 0, 0.35);
}

.login-intro h1 {
  margin: 24px 0 18px;
  font-size: 52px;
  line-height: 1.15;
}

.login-intro > p {
  margin: 0;
  color: rgba(232, 247, 255, 0.94);
  font-size: 17px;
  line-height: 1.9;
}

.intro-list {
  margin-top: 38px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}

.intro-list div {
  padding: 20px;
  border-radius: 22px;
  background: rgba(8, 28, 52, 0.36);
  border: 1px solid rgba(194, 233, 255, 0.22);
  backdrop-filter: blur(5px);
  box-shadow: 0 18px 42px rgba(0, 0, 0, 0.18);
}

.intro-list strong {
  display: block;
  margin-bottom: 8px;
  color: #ffffff;
}

.intro-list span {
  color: rgba(222, 244, 255, 0.88);
  font-size: 13px;
}

.login-card {
  padding: 34px;
  border-radius: 30px;
  background: rgba(8, 25, 48, 0.42);
  border: 1px solid rgba(197, 235, 255, 0.28);
  box-shadow: 0 30px 90px rgba(0, 0, 0, 0.26);
  backdrop-filter: blur(8px);
}

.login-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 26px;
}

.login-title span {
  color: #67d9ff;
  font-size: 12px;
  letter-spacing: 1.8px;
  font-weight: 900;
}

.login-title h2 {
  margin: 8px 0 0;
  color: #ffffff;
  font-size: 28px;
}

.login-logo {
  width: 58px;
  height: 58px;
  border-radius: 20px;
  background: linear-gradient(135deg, #0077ff, #00b4d8);
  color: white;
  display: grid;
  place-items: center;
  font-weight: 900;
  box-shadow: 0 16px 34px rgba(0, 119, 255, 0.32);
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.login-options :deep(.el-checkbox__label) {
  color: rgba(235, 248, 255, 0.9);
}

.login-options :deep(.el-link) {
  font-weight: 600;
}

.login-btn {
  width: 100%;
  height: 46px;
  border-radius: 14px;
  font-weight: 800;
}

.test-account {
  margin-top: 22px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(6, 22, 42, 0.38);
  border: 1px solid rgba(197, 235, 255, 0.18);
}

.test-account p {
  margin: 0 0 12px;
  color: rgba(232, 247, 255, 0.92);
}

.test-account strong {
  color: #ffffff;
}

.account-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.account-buttons :deep(.el-button) { 
  height: 48px !important;
  min-height: 48px !important;
  max-height: 48px !important;
  line-height: 1 !important;
  font-size: 14px;
  font-weight: 500;
  border-radius: 12px;
  border: none !important;
  transition: all 0.3s ease;
  margin: 0 !important;
  padding: 0 !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  box-sizing: border-box;
}

/* 强制覆盖 Element Plus 按钮内部样式 */
.account-buttons :deep(.el-button span) {
  line-height: 1 !important;
  display: block;
}

.account-buttons .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
}

.test-account span {
  display: block;
  margin-top: 12px;
  color: rgba(220, 240, 255, 0.72);
  font-size: 13px;
}

.login-card :deep(.el-form-item__label) {
  color: rgba(240, 248, 255, 0.92);
  font-weight: 700;
}

.login-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.16);
  box-shadow: 0 0 0 1px rgba(220, 244, 255, 0.26) inset;
  border-radius: 10px;
}

.login-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(72, 202, 228, 0.9) inset;
}

.login-card :deep(.el-input__inner) {
  color: #ffffff;
}

.login-card :deep(.el-input__inner::placeholder) {
  color: rgba(235, 248, 255, 0.55);
}

.login-card :deep(.el-input__prefix),
.login-card :deep(.el-input__suffix) {
  color: rgba(232, 247, 255, 0.72);
}

.role-page {
  min-height: 100vh;
}

@media (max-width: 1100px) {
  .login-main {
    grid-template-columns: 1fr;
  }

  .intro-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .login-main {
    padding: 36px 20px;
  }

  .login-intro h1 {
    font-size: 36px;
  }

  .login-card {
    padding: 24px;
  }
}
</style>
