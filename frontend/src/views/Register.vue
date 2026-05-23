<template>
  <div class="register-page">
    <div class="register-bg">
      <div class="grid"></div>
    </div>

    <main class="register-main">
      <section class="register-intro">
        <el-tag effect="dark" type="primary" round>
          UAV Flight Plan Management System
        </el-tag>

        <h1>创建系统账号</h1>

        <p>
          接入飞行计划提交、审批协同与低空运行监管流程，
          让任务管理更清晰，飞行执行更可控。
        </p>

        <div class="intro-list">
          <div>
            <strong>计划流转</strong>
            <span>统一管理飞行任务信息</span>
          </div>
          <div>
            <strong>审批协同</strong>
            <span>连接操作人员与审批人员</span>
          </div>
          <div>
            <strong>安全监管</strong>
            <span>支撑飞行过程规范运行</span>
          </div>
        </div>
      </section>

      <section class="register-card">
        <div class="register-title">
          <div>
            <span>REGISTER</span>
            <h2>用户注册</h2>
          </div>
          <div class="register-logo">UAV</div>
        </div>

      <el-form :model="form" :rules="rules" ref="registerFormRef" label-position="top" size="large">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" clearable>
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" clearable>
            <template #prefix>
              <el-icon><UserFilled /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password>
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            @keyup.enter="handleRegister"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" class="register-btn" @click="handleRegister" :loading="loading">注册</el-button>
        </el-form-item>
        
        <div class="link-text">
          已有账号？ <router-link to="/login">去登录</router-link>
        </div>
      </el-form>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User, UserFilled } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  realName: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入密码', trigger: 'blur' }, { validator: validateConfirmPassword, trigger: 'blur' }]
}

const handleRegister = () => {
  registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true

    try {
      await register({
        username: form.username,
        realName: form.realName,
        password: form.password,
        role: 'OPERATOR'
      })

      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error) {
      console.error(error)
      ElMessage.error(error.message || '注册失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #06111f;
}

.register-bg {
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

.register-main {
  position: relative;
  z-index: 2;
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) 430px;
  align-items: center;
  gap: 64px;
  padding: 60px 9%;
}

.register-intro {
  color: #ffffff;
  max-width: 680px;
  text-shadow: 0 8px 24px rgba(0, 0, 0, 0.35);
}

.register-intro h1 {
  margin: 24px 0 18px;
  font-size: 50px;
  line-height: 1.15;
}

.register-intro > p {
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

.register-card {
  padding: 34px;
  border-radius: 30px;
  background: rgba(8, 25, 48, 0.42);
  border: 1px solid rgba(197, 235, 255, 0.28);
  box-shadow: 0 30px 90px rgba(0, 0, 0, 0.26);
  backdrop-filter: blur(8px);
}

.register-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 26px;
}

.register-title span {
  color: #67d9ff;
  font-size: 12px;
  letter-spacing: 1.8px;
  font-weight: 900;
}

.register-title h2 {
  margin: 8px 0 0;
  color: #ffffff;
  font-size: 28px;
}

.register-logo {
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

.register-btn {
  width: 100%;
  height: 46px;
  border-radius: 14px;
  font-weight: 800;
}

.link-text {
  text-align: right;
  font-size: 14px;
  color: rgba(235, 248, 255, 0.86);
  margin-top: 4px;
}

.link-text a {
  color: #67d9ff;
  font-weight: 700;
  text-decoration: none;
}

.register-card :deep(.el-form-item__label) {
  color: rgba(240, 248, 255, 0.92);
  font-weight: 700;
}

.register-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.16);
  box-shadow: 0 0 0 1px rgba(220, 244, 255, 0.26) inset;
  border-radius: 10px;
}

.register-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(72, 202, 228, 0.9) inset;
}

.register-card :deep(.el-input__inner) {
  color: #ffffff;
}

.register-card :deep(.el-input__inner::placeholder) {
  color: rgba(235, 248, 255, 0.55);
}

.register-card :deep(.el-input__prefix),
.register-card :deep(.el-input__suffix) {
  color: rgba(232, 247, 255, 0.72);
}

@media (max-width: 1100px) {
  .register-main {
    grid-template-columns: 1fr;
  }

  .intro-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .register-main {
    padding: 36px 20px;
  }

  .register-intro h1 {
    font-size: 36px;
  }

  .register-card {
    padding: 24px;
  }
}
</style>
