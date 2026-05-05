<template>
  <div class="approver-page">
    <!-- 左侧菜单 -->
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
          @click="activeMenu = item.key"
        >
          <span class="menu-icon">{{ item.icon }}</span>
          <span>{{ item.name }}</span>
        </button>

        <button class="menu-button logout-menu-button" @click="logout">
          <span class="menu-icon">⎋</span>
          <span>退出登录</span>
        </button>
      </nav>
    </aside>

    <!-- 右侧主体 -->
    <main class="approver-main">
      <section class="page-content">
        <!-- 首页 -->
        <div v-show="activeMenu === 'dashboard'" class="section-page dashboard-page">
          <div class="summary-row">
            <div class="summary-item">
              <span>待审批计划</span>
              <strong>{{ overview.pendingCount }}</strong>
              <p>等待当前账号处理</p>
            </div>

            <div class="summary-item">
              <span>今日已处理</span>
              <strong>{{ overview.todayHandledCount }}</strong>
              <p>通过、驳回或退回补充</p>
            </div>

            <div class="summary-item">
              <span>风险预警</span>
              <strong>{{ highRiskCount }}</strong>
              <p>高风险待审批计划</p>
            </div>

            <div class="summary-item">
              <span>时效预警</span>
              <strong>{{ timeoutCount }}</strong>
              <p>超时或即将超时计划</p>
            </div>
          </div>

          <div class="dashboard-layout">
            <section class="flat-section pending-section">
              <div class="section-title-row">
                <div>
                  <span>PENDING APPROVAL</span>
                  <h2>待审批计划</h2>
                </div>

                <el-button type="primary" link @click="activeMenu = 'pending'">
                  查看全部
                </el-button>
              </div>

              <el-table
                v-loading="loading.pending"
                :data="pendingPlans.slice(0, 5)"
                stripe
                class="clean-table"
                height="430"
                empty-text="暂无待审批计划"
              >
                <el-table-column prop="code" label="计划编号" width="150" />
                <el-table-column prop="type" label="任务类型" width="110" />
                <el-table-column prop="submitter" label="提交人" width="110" />
                <el-table-column prop="area" label="飞行区域" min-width="150" />

                <el-table-column label="风险等级" width="110">
                  <template #default="{ row }">
                    <el-tag :type="evaluatePlanRisk(row).tag">
                      {{ evaluatePlanRisk(row).level }}
                    </el-tag>
                  </template>
                </el-table-column>

                <el-table-column label="操作" width="110" fixed="right">
                  <template #default="{ row }">
                    <el-button type="primary" link @click="openReview(row)">审核</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </section>

            <section class="flat-section process-section">
              <div class="section-title-row">
                <div>
                  <span>AUDIT PROCESS</span>
                  <h2>审批流程</h2>
                </div>
              </div>

              <div class="process-list">
                <div class="process-item">
                  <b>01</b>
                  <p>接收操作人员提交的飞行计划，进入待审批列表</p>
                </div>

                <div class="process-item">
                  <b>02</b>
                  <p>查看计划详情，核对无人机、驾驶员、空域与时间信息</p>
                </div>

                <div class="process-item">
                  <b>03</b>
                  <p>结合风险研判结果，填写审批意见</p>
                </div>

                <div class="process-item">
                  <b>04</b>
                  <p>审批结果同步给操作人员，并记录审批日志</p>
                </div>
              </div>
            </section>
          </div>
        </div>

        <!-- 待审批计划 -->
        <div v-show="activeMenu === 'pending'" class="section-page table-page">
          <div class="section-title-row top-title">
            <div>
              <span>PLAN AUDIT</span>
              <h2>待审批计划</h2>
            </div>

            <div class="header-actions">
              <el-button @click="refreshPageData">刷新列表</el-button>
            </div>
          </div>

          <div class="table-panel">
            <el-table
              v-loading="loading.pending"
              :data="pendingPlans"
              stripe
              class="clean-table"
              height="620"
              empty-text="暂无待审批计划"
            >
              <el-table-column prop="code" label="计划编号" width="150" />
              <el-table-column prop="name" label="计划名称" min-width="170" />
              <el-table-column prop="type" label="任务类型" width="110" />
              <el-table-column prop="submitter" label="提交人" width="110" />
              <el-table-column prop="area" label="飞行区域" min-width="150" />
              <el-table-column prop="height" label="高度/m" width="90" />
              <el-table-column prop="submitTime" label="提交时间" width="160" />

              <el-table-column label="风险等级" width="110">
                <template #default="{ row }">
                  <el-tag :type="evaluatePlanRisk(row).tag">
                    {{ evaluatePlanRisk(row).level }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column label="时效状态" width="110">
                <template #default="{ row }">
                  <el-tag :type="getTimeoutStatus(row.submitTime).tag">
                    {{ getTimeoutStatus(row.submitTime).label }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag type="warning">{{ row.status }}</el-tag>
                </template>
              </el-table-column>

              <el-table-column label="操作" width="190" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link @click="openReview(row)">审核</el-button>
                  <el-button type="success" link @click="quickApprove(row)">通过</el-button>
                  <el-button type="danger" link @click="quickReject(row)">驳回</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 风险研判 -->
        <div v-show="activeMenu === 'risk'" class="section-page risk-page">
          <div class="section-title-row top-title">
            <div>
              <span>RISK ASSESSMENT</span>
              <h2>飞行计划风险研判</h2>
            </div>

            <div class="header-actions">
              <el-input
                v-model="riskKeyword"
                placeholder="搜索计划编号 / 区域 / 提交人"
                clearable
                class="search-input"
              />

              <el-select
                v-model="riskLevelFilter"
                placeholder="风险等级"
                clearable
                class="risk-select"
              >
                <el-option label="高风险" value="高风险" />
                <el-option label="中风险" value="中风险" />
                <el-option label="低风险" value="低风险" />
              </el-select>
            </div>
          </div>

          <div class="risk-summary-grid">
            <div class="risk-summary-card">
              <span>高风险计划</span>
              <strong>{{ highRiskCount }}</strong>
              <p>建议优先审核</p>
            </div>

            <div class="risk-summary-card">
              <span>时效预警</span>
              <strong>{{ timeoutCount }}</strong>
              <p>存在超时或即将超时</p>
            </div>

            <div class="risk-summary-card">
              <span>待研判总数</span>
              <strong>{{ riskPlans.length }}</strong>
              <p>当前筛选结果</p>
            </div>
          </div>

          <div class="table-panel risk-table-panel">
            <el-table
              :data="riskPlans"
              stripe
              class="clean-table"
              height="520"
              empty-text="暂无风险研判数据"
            >
              <el-table-column prop="code" label="计划编号" width="150" />
              <el-table-column prop="name" label="计划名称" min-width="170" />
              <el-table-column prop="type" label="任务类型" width="110" />
              <el-table-column prop="submitter" label="提交人" width="110" />
              <el-table-column prop="area" label="飞行区域" min-width="160" />
              <el-table-column prop="height" label="高度/m" width="90" />

              <el-table-column label="风险等级" width="110">
                <template #default="{ row }">
                  <el-tag :type="row.riskTag">{{ row.riskLevel }}</el-tag>
                </template>
              </el-table-column>

              <el-table-column label="风险原因" min-width="220">
                <template #default="{ row }">
                  {{ row.riskReason }}
                </template>
              </el-table-column>

              <el-table-column label="时效状态" width="110">
                <template #default="{ row }">
                  <el-tag :type="row.timeoutStatus.tag">
                    {{ row.timeoutStatus.label }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link @click="openRiskReview(row)">
                    进入审批
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 审批记录 -->
        <div v-show="activeMenu === 'history'" class="section-page table-page">
          <div class="section-title-row top-title">
            <div>
              <span>AUDIT HISTORY</span>
              <h2>审批记录</h2>
            </div>

            <div class="header-actions">
              <el-input
                v-model="historyKeyword"
                placeholder="搜索计划编号 / 提交人 / 区域"
                clearable
                class="search-input"
              />
            </div>
          </div>

          <div class="table-panel">
            <el-table
              v-loading="loading.history"
              :data="filteredHistoryPlans"
              stripe
              class="clean-table"
              height="620"
              empty-text="暂无审批记录"
            >
              <el-table-column prop="code" label="计划编号" width="150" />
              <el-table-column prop="name" label="计划名称" min-width="170" />
              <el-table-column prop="type" label="任务类型" width="110" />
              <el-table-column prop="submitter" label="提交人" width="110" />
              <el-table-column prop="area" label="飞行区域" min-width="150" />
              <el-table-column prop="auditTime" label="审批时间" width="160" />

              <el-table-column label="审批结果" width="110">
                <template #default="{ row }">
                  <el-tag :type="row.tag">{{ row.status }}</el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="opinion" label="审批意见" min-width="220" />

              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 流程跟踪 -->
        <div v-show="activeMenu === 'tracking'" class="section-page">
          <div class="section-title-row top-title">
            <div>
              <span>FLOW TRACKING</span>
              <h2>审批流程跟踪</h2>
            </div>
          </div>

          <div class="tracking-layout">
            <section class="flat-section tracking-list">
              <el-table
                :data="allPlansForTracking"
                stripe
                class="clean-table"
                height="610"
                empty-text="暂无可跟踪计划"
                @row-click="selectTrackingPlan"
              >
                <el-table-column prop="code" label="计划编号" width="150" />
                <el-table-column prop="name" label="计划名称" min-width="170" />
                <el-table-column prop="submitter" label="提交人" width="110" />

                <el-table-column label="当前状态" width="120">
                  <template #default="{ row }">
                    <el-tag :type="row.tag">{{ row.status }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </section>

            <section class="flat-section tracking-detail">
              <div class="section-title-row">
                <div>
                  <span>TIMELINE</span>
                  <h2>{{ currentTrackingPlan?.code || '请选择计划' }}</h2>
                </div>
              </div>

              <el-timeline v-if="currentTrackingPlan">
                <el-timeline-item
                  v-for="item in currentTrackingPlan.flow"
                  :key="item.time + item.title"
                  :timestamp="item.time"
                  :type="item.type"
                  placement="top"
                >
                  <h4>{{ item.title }}</h4>
                  <p>{{ item.desc }}</p>
                </el-timeline-item>
              </el-timeline>

              <el-empty v-else description="点击左侧计划查看流程" />
            </section>
          </div>
        </div>

        <!-- 个人中心 -->
        <div v-show="activeMenu === 'profile'" class="section-page">
          <div class="profile-page">
            <section class="profile-header">
              <div class="profile-user">
                <div class="profile-avatar">
                  <span>APV</span>
                </div>

                <div class="profile-title">
                  <span>APPROVER PROFILE</span>
                  <h2>{{ profileForm.realName || '审批人员' }}</h2>
                  <p>负责飞行计划合规性审核、审批意见维护和审批流程跟踪。</p>

                  <div class="profile-tags">
                    <el-tag type="success">账号正常</el-tag>
                    <el-tag>审批人员</el-tag>
                    <el-tag type="info">{{ profileForm.department || '飞行审批组' }}</el-tag>
                  </div>
                </div>
              </div>

              <div class="profile-actions">
                <el-button v-if="!profileEditMode" type="primary" @click="startEditProfile">
                  编辑资料
                </el-button>
                <el-button v-if="profileEditMode" @click="cancelEditProfile">取消</el-button>
                <el-button v-if="profileEditMode" type="success" @click="saveProfile">
                  保存修改
                </el-button>
              </div>
            </section>

            <section class="profile-stat-grid">
              <div class="profile-stat-card">
                <span>待审批</span>
                <strong>{{ overview.pendingCount }}</strong>
                <p>当前待处理计划</p>
              </div>

              <div class="profile-stat-card">
                <span>已处理</span>
                <strong>{{ historyPlans.length }}</strong>
                <p>累计审批记录</p>
              </div>

              <div class="profile-stat-card">
                <span>通过率</span>
                <strong>{{ approvalRate }}%</strong>
                <p>已完成审批计划的通过情况</p>
              </div>

              <div class="profile-stat-card">
                <span>实时状态</span>
                <strong>{{ wsConnected ? '在线' : '离线' }}</strong>
                <p>审批消息接收状态</p>
              </div>
            </section>

            <section class="profile-layout">
              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>BASIC INFO</span>
                    <h2>个人资料</h2>
                  </div>
                </div>

                <el-form :model="profileForm" label-width="96px">
                  <el-row :gutter="18">
                    <el-col :span="12">
                      <el-form-item label="登录账号">
                        <el-input v-model="profileForm.username" disabled />
                      </el-form-item>
                    </el-col>

                    <el-col :span="12">
                      <el-form-item label="真实姓名">
                        <el-input
                          v-model="profileForm.realName"
                          :disabled="!profileEditMode"
                          placeholder="请输入真实姓名"
                        />
                      </el-form-item>
                    </el-col>

                    <el-col :span="12">
                      <el-form-item label="联系电话">
                        <el-input
                          v-model="profileForm.phone"
                          :disabled="!profileEditMode"
                          placeholder="请输入联系电话"
                        />
                      </el-form-item>
                    </el-col>

                    <el-col :span="12">
                      <el-form-item label="邮箱">
                        <el-input
                          v-model="profileForm.email"
                          :disabled="!profileEditMode"
                          placeholder="请输入邮箱"
                        />
                      </el-form-item>
                    </el-col>

                    <el-col :span="12">
                      <el-form-item label="所属部门">
                        <el-input
                          v-model="profileForm.department"
                          :disabled="!profileEditMode"
                          placeholder="请输入所属部门"
                        />
                      </el-form-item>
                    </el-col>

                    <el-col :span="12">
                      <el-form-item label="审批层级">
                        <el-input
                          v-model="profileForm.level"
                          :disabled="!profileEditMode"
                          placeholder="例如：一级审批"
                        />
                      </el-form-item>
                    </el-col>
                  </el-row>
                </el-form>
              </div>

              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>PERMISSION</span>
                    <h2>审批权限</h2>
                  </div>
                </div>

                <div class="permission-list">
                  <div>
                    <strong>待审批计划查看</strong>
                    <el-tag type="success">已授权</el-tag>
                  </div>
                  <div>
                    <strong>风险研判辅助</strong>
                    <el-tag type="success">已授权</el-tag>
                  </div>
                  <div>
                    <strong>通过 / 驳回 / 退回补充</strong>
                    <el-tag type="success">已授权</el-tag>
                  </div>
                  <div>
                    <strong>审批流程跟踪</strong>
                    <el-tag type="success">已授权</el-tag>
                  </div>
                </div>
              </div>
            </section>
          </div>
        </div>
      </section>
    </main>

    <!-- 审核弹窗 -->
    <el-dialog
      v-model="reviewVisible"
      title="飞行计划审批"
      width="900px"
      destroy-on-close
    >
      <div v-if="currentPlan" class="review-dialog-body">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="计划编号">{{ currentPlan.code }}</el-descriptions-item>
          <el-descriptions-item label="计划名称">{{ currentPlan.name }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">{{ currentPlan.type }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ currentPlan.submitter }}</el-descriptions-item>
          <el-descriptions-item label="飞行区域">{{ currentPlan.area }}</el-descriptions-item>
          <el-descriptions-item label="飞行高度">{{ currentPlan.height }} m</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ currentPlan.startTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ currentPlan.endTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="关联无人机">{{ currentPlan.drone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="驾驶员">{{ currentPlan.pilot || '-' }}</el-descriptions-item>
          <el-descriptions-item label="任务描述" :span="2">
            {{ currentPlan.description || '-' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="review-warning">
          <el-alert
            :title="currentPlan.airspaceResult || '请根据飞行区域、时间、高度、无人机与驾驶员信息进行综合审核'"
            type="info"
            show-icon
            :closable="false"
          />
        </div>

        <div class="review-risk-panel">
          <div class="risk-panel-header">
            <div>
              <span>RISK ANALYSIS</span>
              <h3>系统辅助研判</h3>
            </div>

            <el-tag :type="evaluatePlanRisk(currentPlan).tag">
              {{ evaluatePlanRisk(currentPlan).level }}
            </el-tag>
          </div>

          <div class="risk-panel-content">
            <p>
              <strong>风险原因：</strong>
              {{ evaluatePlanRisk(currentPlan).reason }}
            </p>
            <p>
              <strong>处理建议：</strong>
              {{ evaluatePlanRisk(currentPlan).suggestion }}
            </p>
            <p>
              <strong>时效状态：</strong>
              {{ getTimeoutStatus(currentPlan.submitTime).label }}
            </p>
          </div>
        </div>

        <div class="opinion-template-panel">
          <span>审批意见模板</span>
          <div class="template-buttons">
            <el-button
              v-for="item in opinionTemplates"
              :key="item.label"
              size="small"
              plain
              @click="useOpinionTemplate(item.value)"
            >
              {{ item.label }}
            </el-button>
          </div>
        </div>

        <el-form :model="auditForm" label-width="90px" class="audit-form">
          <el-form-item label="审批意见">
            <el-input
              v-model="auditForm.opinion"
              type="textarea"
              :rows="4"
              placeholder="请输入审批意见。通过时可填写确认说明，驳回或退回补充时必须填写原因。"
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="reviewVisible = false">关闭</el-button>
        <el-button @click="saveOpinion">暂存意见</el-button>
        <el-button type="warning" @click="returnSupplement">退回补充</el-button>
        <el-button type="danger" @click="rejectPlan">驳回</el-button>
        <el-button type="success" @click="approvePlan">通过</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="审批记录详情" width="760px">
      <el-descriptions v-if="detailPlan" :column="2" border>
        <el-descriptions-item label="计划编号">{{ detailPlan.code }}</el-descriptions-item>
        <el-descriptions-item label="计划名称">{{ detailPlan.name }}</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ detailPlan.submitter }}</el-descriptions-item>
        <el-descriptions-item label="审批结果">{{ detailPlan.status }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ detailPlan.auditTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批人员">{{ profileForm.realName || '审批人员' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">
          {{ detailPlan.opinion || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const API_BASE = '/api'
const USE_LOCAL_MOCK_WHEN_API_FAILED = true

const OPERATOR_MOCK_KEY = 'uav_operator_mock_data'
const APPROVER_MOCK_KEY = 'uav_approver_mock_data'

const API = {
  overview: `${API_BASE}/approver/overview`,
  pendingPlans: `${API_BASE}/approver/plans/pending`,
  historyPlans: `${API_BASE}/approver/plans/history`,
  planDetail: (id) => `${API_BASE}/approver/plans/${id}`,
  approve: (id) => `${API_BASE}/approver/plans/${id}/approve`,
  reject: (id) => `${API_BASE}/approver/plans/${id}/reject`,
  returnSupplement: (id) => `${API_BASE}/approver/plans/${id}/return-supplement`,
  saveOpinion: (id) => `${API_BASE}/approver/plans/${id}/opinion`,
  profile: `${API_BASE}/approver/profile`
}

/**
 * WebSocket 协议预留：
 *
 * 连接地址：
 *   ws://localhost:8080/ws/approval?token=xxx&role=approver
 *
 * 后端推送给前端：
 *   {
 *     "type": "PLAN_SUBMITTED",
 *     "requestId": "uuid",
 *     "timestamp": "2026-05-05 16:30:00",
 *     "data": { ...飞行计划对象... }
 *   }
 *
 *   {
 *     "type": "PLAN_STATUS_CHANGED",
 *     "requestId": "uuid",
 *     "timestamp": "2026-05-05 16:35:00",
 *     "data": {
 *       "id": "plan-id",
 *       "status": "已通过"
 *     }
 *   }
 *
 * 前端发送给后端：
 *   {
 *     "type": "APPROVAL_ACTION",
 *     "requestId": "uuid",
 *     "timestamp": "2026-05-05 16:40:00",
 *     "data": {
 *       "planId": "plan-id",
 *       "action": "APPROVE | REJECT | RETURN_SUPPLEMENT | SAVE_OPINION",
 *       "opinion": "审批意见"
 *     }
 *   }
 */
const WS_URL = getWsUrl()

let ws = null
let reconnectTimer = null
let reconnectCount = 0

const wsConnected = ref(false)

const activeMenu = ref('dashboard')
const reviewVisible = ref(false)
const detailVisible = ref(false)
const profileEditMode = ref(false)
const currentPlan = ref(null)
const detailPlan = ref(null)
const currentTrackingPlan = ref(null)
const historyKeyword = ref('')
const riskKeyword = ref('')
const riskLevelFilter = ref('')

const loading = reactive({
  overview: false,
  pending: false,
  history: false,
  profile: false
})

const overview = reactive({
  pendingCount: 0,
  todayHandledCount: 0,
  approvedCount: 0,
  rejectedCount: 0
})

const auditForm = reactive({
  opinion: ''
})

const profileForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  department: '',
  level: ''
})

const profileBackup = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  department: '',
  level: ''
})

const pendingPlans = ref([])
const historyPlans = ref([])

const menuList = [
  { key: 'dashboard', name: '首页', icon: '▦' },
  { key: 'pending', name: '待审批计划', icon: '◈' },
  { key: 'risk', name: '风险研判', icon: '⚠' },
  { key: 'history', name: '审批记录', icon: '☷' },
  { key: 'tracking', name: '流程跟踪', icon: '◎' },
  { key: 'profile', name: '个人中心', icon: '☻' }
]

const opinionTemplates = [
  {
    label: '同意通过',
    value: '计划信息完整，飞行区域、时间、高度和任务说明符合审批要求，同意通过。'
  },
  {
    label: '区域需补充',
    value: '飞行区域描述不够明确，请补充具体航线、起降点和作业范围后重新提交。'
  },
  {
    label: '高度需调整',
    value: '当前飞行高度存在一定安全风险，建议降低飞行高度或补充安全保障措施。'
  },
  {
    label: '时间需调整',
    value: '当前计划时间与低空运行管控要求存在冲突，请调整飞行时间后重新提交。'
  },
  {
    label: '驳回原因',
    value: '计划信息暂不满足审批要求，存在安全或合规风险，本次不予通过。'
  }
]

const filteredHistoryPlans = computed(() => {
  const keyword = historyKeyword.value.trim()

  if (!keyword) return historyPlans.value

  return historyPlans.value.filter((item) => {
    return [item.code, item.name, item.submitter, item.area, item.status]
      .filter(Boolean)
      .some((value) => String(value).includes(keyword))
  })
})

const allPlansForTracking = computed(() => {
  return [...pendingPlans.value, ...historyPlans.value]
})

const approvalRate = computed(() => {
  if (!historyPlans.value.length) return 0

  const approved = historyPlans.value.filter((item) => item.status === '已通过').length
  return Math.round((approved / historyPlans.value.length) * 100)
})

const riskPlans = computed(() => {
  return pendingPlans.value
    .map((item) => {
      const risk = evaluatePlanRisk(item)

      return {
        ...item,
        riskLevel: risk.level,
        riskTag: risk.tag,
        riskScore: risk.score,
        riskReason: risk.reason,
        riskSuggestion: risk.suggestion,
        timeoutStatus: getTimeoutStatus(item.submitTime)
      }
    })
    .filter((item) => {
      const keyword = riskKeyword.value.trim()
      const matchKeyword =
        !keyword ||
        [item.code, item.name, item.area, item.submitter, item.type]
          .filter(Boolean)
          .some((value) => String(value).includes(keyword))

      const matchLevel = !riskLevelFilter.value || item.riskLevel === riskLevelFilter.value

      return matchKeyword && matchLevel
    })
})

const highRiskCount = computed(() => {
  return pendingPlans.value.filter((item) => evaluatePlanRisk(item).level === '高风险').length
})

const timeoutCount = computed(() => {
  return pendingPlans.value.filter((item) => getTimeoutStatus(item.submitTime).level !== '正常').length
})

function getWsUrl() {
  const token = localStorage.getItem('uav_token') || ''
  const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
  return `${protocol}://${window.location.host}/ws/approval?token=${encodeURIComponent(
    token
  )}&role=approver`
}

function createRequestId() {
  return `REQ-${Date.now()}-${Math.random().toString(16).slice(2)}`
}

function nowText() {
  const now = new Date()
  const pad = (num) => String(num).padStart(2, '0')

  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(
    now.getHours()
  )}:${pad(now.getMinutes())}`
}

function todayDateText() {
  return nowText().slice(0, 10)
}

async function request(url, options = {}) {
  const token = localStorage.getItem('uav_token') || ''

  try {
    const response = await fetch(url, {
      headers: {
        'Content-Type': 'application/json',
        Authorization: token ? `Bearer ${token}` : '',
        ...options.headers
      },
      ...options
    })

    const contentType = response.headers.get('content-type') || ''

    if (!response.ok) {
      throw new Error(`请求失败：${response.status}`)
    }

    if (!contentType.includes('application/json')) {
      throw new Error('接口返回内容不是 JSON')
    }

    const result = await response.json()

    if (result.code && result.code !== 200) {
      throw new Error(result.message || '接口请求失败')
    }

    return result.data ?? result
  } catch (error) {
    if (USE_LOCAL_MOCK_WHEN_API_FAILED) {
      return mockRequest(url, options)
    }

    throw error
  }
}

function getDefaultOperatorMockData() {
  return {
    plans: [],
    drafts: [],
    drones: [],
    pilots: [],
    taskTypes: [],
    profile: {}
  }
}

function getOperatorMockData() {
  const raw = localStorage.getItem(OPERATOR_MOCK_KEY)

  if (!raw) {
    const data = getDefaultOperatorMockData()
    localStorage.setItem(OPERATOR_MOCK_KEY, JSON.stringify(data))
    return data
  }

  try {
    return {
      ...getDefaultOperatorMockData(),
      ...JSON.parse(raw)
    }
  } catch {
    const data = getDefaultOperatorMockData()
    localStorage.setItem(OPERATOR_MOCK_KEY, JSON.stringify(data))
    return data
  }
}

function saveOperatorMockData(data) {
  localStorage.setItem(OPERATOR_MOCK_KEY, JSON.stringify(data))
}

function getDefaultApproverMockData() {
  return {
    history: [],
    opinions: {},
    profile: {
      username: 'approver',
      realName: '审批人员',
      phone: '',
      email: '',
      department: '飞行审批组',
      level: '一级审批'
    }
  }
}

function getApproverMockData() {
  const raw = localStorage.getItem(APPROVER_MOCK_KEY)

  if (!raw) {
    const data = getDefaultApproverMockData()
    localStorage.setItem(APPROVER_MOCK_KEY, JSON.stringify(data))
    return data
  }

  try {
    return {
      ...getDefaultApproverMockData(),
      ...JSON.parse(raw)
    }
  } catch {
    const data = getDefaultApproverMockData()
    localStorage.setItem(APPROVER_MOCK_KEY, JSON.stringify(data))
    return data
  }
}

function saveApproverMockData(data) {
  localStorage.setItem(APPROVER_MOCK_KEY, JSON.stringify(data))
}

async function mockRequest(url, options = {}) {
  const method = (options.method || 'GET').toUpperCase()
  const path = url.replace(API_BASE, '')
  const body = options.body ? JSON.parse(options.body) : {}
  const operatorDb = getOperatorMockData()
  const approverDb = getApproverMockData()

  const pendingList = operatorDb.plans.filter((item) => {
    const status = item.status || item.approvalStatus
    return status === '待审批'
  })

  if (path === '/approver/overview' && method === 'GET') {
    const todayHandled = approverDb.history.filter((item) => {
      const time = item.auditTime || item.updatedTime || ''
      return time.startsWith(todayDateText())
    })

    return {
      pendingCount: pendingList.length,
      todayHandledCount: todayHandled.length,
      approvedCount: approverDb.history.filter((item) => item.status === '已通过').length,
      rejectedCount: approverDb.history.filter((item) => item.status === '已驳回').length
    }
  }

  if (path === '/approver/plans/pending' && method === 'GET') {
    return pendingList
  }

  if (path === '/approver/plans/history' && method === 'GET') {
    return approverDb.history
  }

  const detailMatch = path.match(/^\/approver\/plans\/([^/]+)$/)
  if (detailMatch && method === 'GET') {
    const id = detailMatch[1]
    return (
      operatorDb.plans.find((item) => item.id === id) ||
      approverDb.history.find((item) => item.id === id) ||
      {}
    )
  }

  const approveMatch = path.match(/^\/approver\/plans\/([^/]+)\/approve$/)
  if (approveMatch && method === 'POST') {
    return updateMockPlanStatus(approveMatch[1], '已通过', body.opinion || '审批通过')
  }

  const rejectMatch = path.match(/^\/approver\/plans\/([^/]+)\/reject$/)
  if (rejectMatch && method === 'POST') {
    return updateMockPlanStatus(rejectMatch[1], '已驳回', body.opinion || '计划驳回')
  }

  const returnMatch = path.match(/^\/approver\/plans\/([^/]+)\/return-supplement$/)
  if (returnMatch && method === 'POST') {
    return updateMockPlanStatus(returnMatch[1], '退回补充', body.opinion || '请补充材料后重新提交')
  }

  const opinionMatch = path.match(/^\/approver\/plans\/([^/]+)\/opinion$/)
  if (opinionMatch && method === 'PUT') {
    approverDb.opinions[opinionMatch[1]] = body.opinion || ''
    saveApproverMockData(approverDb)
    return true
  }

  if (path === '/approver/profile' && method === 'GET') {
    return approverDb.profile
  }

  if (path === '/approver/profile' && method === 'PUT') {
    approverDb.profile = {
      ...approverDb.profile,
      ...body
    }
    saveApproverMockData(approverDb)
    return approverDb.profile
  }

  return {}
}

function updateMockPlanStatus(planId, status, opinion) {
  const operatorDb = getOperatorMockData()
  const approverDb = getApproverMockData()

  const index = operatorDb.plans.findIndex((item) => item.id === planId)

  if (index === -1) return {}

  const plan = operatorDb.plans[index]

  operatorDb.plans[index] = {
    ...plan,
    status,
    approvalStatus: status,
    remark: opinion,
    auditOpinion: opinion,
    auditTime: nowText()
  }

  const historyRecord = {
    ...operatorDb.plans[index],
    status,
    approvalStatus: status,
    opinion,
    auditTime: nowText()
  }

  approverDb.history.unshift(historyRecord)

  saveOperatorMockData(operatorDb)
  saveApproverMockData(approverDb)

  return historyRecord
}

function normalizePlan(item) {
  const status = item.status || item.approvalStatus || '待审批'

  return {
    id: item.id,
    code: item.code || item.planCode || item.planNo || '-',
    name: item.name || item.planName || '未命名计划',
    type: item.type || item.taskType || '-',
    area: item.area || item.flightArea || '-',
    height: item.height || item.flightHeight || 0,
    submitter: item.submitter || item.submitterName || item.operatorName || item.createdBy || '操作人员',
    submitTime: item.submitTime || item.createdTime || item.createTime || '-',
    startTime: item.startTime || '',
    endTime: item.endTime || '',
    drone: item.drone || item.droneCode || '',
    pilot: item.pilot || item.pilotName || '',
    description: item.description || item.taskDescription || '',
    status,
    tag: getStatusTag(status),
    opinion: item.opinion || item.auditOpinion || item.remark || '',
    auditTime: item.auditTime || '',
    airspaceResult: item.airspaceResult || item.checkResult || '',
    flow: buildFlow(item, status)
  }
}

function getStatusTag(status) {
  const map = {
    待审批: 'warning',
    已通过: 'success',
    已驳回: 'danger',
    退回补充: 'warning',
    已撤回: 'info'
  }

  return map[status] || 'info'
}

function evaluatePlanRisk(plan) {
  let score = 0
  const reasons = []

  const height = Number(plan.height || 0)
  const area = String(plan.area || '')
  const type = String(plan.type || '')
  const airspaceResult = String(plan.airspaceResult || '')

  if (height >= 300) {
    score += 40
    reasons.push('飞行高度较高')
  } else if (height >= 180) {
    score += 25
    reasons.push('飞行高度偏高')
  }

  if (area.includes('禁飞') || area.includes('管制') || area.includes('机场')) {
    score += 40
    reasons.push('飞行区域存在敏感空域特征')
  }

  if (type.includes('应急') || type.includes('运输')) {
    score += 15
    reasons.push('任务类型需要重点核验')
  }

  if (airspaceResult.includes('异常') || airspaceResult.includes('不通过')) {
    score += 35
    reasons.push('空域校验存在异常')
  }

  if (score >= 60) {
    return {
      level: '高风险',
      tag: 'danger',
      score,
      reason: reasons.join('、') || '存在多项风险因素',
      suggestion: '建议重点核查空域、飞行高度、任务必要性和安全保障措施。'
    }
  }

  if (score >= 30) {
    return {
      level: '中风险',
      tag: 'warning',
      score,
      reason: reasons.join('、') || '存在部分风险因素',
      suggestion: '建议补充核对飞行区域、时间窗口和驾驶员资质信息。'
    }
  }

  return {
    level: '低风险',
    tag: 'success',
    score,
    reason: reasons.join('、') || '未发现明显风险',
    suggestion: '可按常规流程进行审批。'
  }
}

function getTimeoutStatus(submitTime) {
  if (!submitTime || submitTime === '-') {
    return {
      label: '未知',
      level: '正常',
      tag: 'info'
    }
  }

  const submitDate = new Date(String(submitTime).replace(/-/g, '/'))
  const now = new Date()
  const diffHours = (now - submitDate) / 1000 / 60 / 60

  if (Number.isNaN(diffHours)) {
    return {
      label: '未知',
      level: '正常',
      tag: 'info'
    }
  }

  if (diffHours >= 24) {
    return {
      label: '超时',
      level: '超时',
      tag: 'danger'
    }
  }

  if (diffHours >= 8) {
    return {
      label: '即将超时',
      level: '即将超时',
      tag: 'warning'
    }
  }

  return {
    label: '正常',
    level: '正常',
    tag: 'success'
  }
}

function buildFlow(item, status) {
  const submitTime = item.submitTime || item.createdTime || item.createTime || '-'
  const auditTime = item.auditTime || '-'
  const opinion = item.opinion || item.auditOpinion || item.remark || ''

  const flow = [
    {
      time: submitTime,
      title: '计划提交',
      desc: `${item.submitter || item.submitterName || item.operatorName || '操作人员'} 提交飞行计划`,
      type: 'primary'
    },
    {
      time: submitTime,
      title: '进入审批节点',
      desc: '系统将计划推送至审批人员待审批列表',
      type: 'warning'
    }
  ]

  if (status !== '待审批') {
    flow.push({
      time: auditTime,
      title: `审批结果：${status}`,
      desc: opinion || '审批人员已完成处理',
      type: status === '已通过' ? 'success' : 'danger'
    })
  }

  return flow
}

async function loadOverview() {
  loading.overview = true

  try {
    const data = await request(API.overview)
    overview.pendingCount = data.pendingCount ?? 0
    overview.todayHandledCount = data.todayHandledCount ?? 0
    overview.approvedCount = data.approvedCount ?? 0
    overview.rejectedCount = data.rejectedCount ?? 0
  } finally {
    loading.overview = false
  }
}

async function loadPendingPlans() {
  loading.pending = true

  try {
    const data = await request(API.pendingPlans)
    const list = Array.isArray(data) ? data : data.records || data.list || []
    pendingPlans.value = list.map(normalizePlan)
  } finally {
    loading.pending = false
  }
}

async function loadHistoryPlans() {
  loading.history = true

  try {
    const data = await request(API.historyPlans)
    const list = Array.isArray(data) ? data : data.records || data.list || []
    historyPlans.value = list.map(normalizePlan)
  } finally {
    loading.history = false
  }
}

async function loadProfile() {
  loading.profile = true

  try {
    const data = await request(API.profile)

    Object.assign(profileForm, {
      username: data.username || '',
      realName: data.realName || data.name || '',
      phone: data.phone || '',
      email: data.email || '',
      department: data.department || '',
      level: data.level || data.approvalLevel || ''
    })
  } finally {
    loading.profile = false
  }
}

async function refreshPageData() {
  await Promise.all([loadOverview(), loadPendingPlans(), loadHistoryPlans()])
}

async function loadAllData() {
  await Promise.allSettled([loadOverview(), loadPendingPlans(), loadHistoryPlans(), loadProfile()])

  if (!currentTrackingPlan.value && allPlansForTracking.value.length) {
    currentTrackingPlan.value = allPlansForTracking.value[0]
  }
}

async function openReview(row) {
  auditForm.opinion = row.opinion || ''
  currentPlan.value = row

  try {
    const data = await request(API.planDetail(row.id))
    currentPlan.value = normalizePlan(data)
    auditForm.opinion = currentPlan.value.opinion || ''
  } catch {
    currentPlan.value = row
  }

  reviewVisible.value = true
}

function openRiskReview(row) {
  openReview(row)
}

async function viewDetail(row) {
  detailPlan.value = row

  try {
    const data = await request(API.planDetail(row.id))
    detailPlan.value = normalizePlan(data)
  } catch {
    detailPlan.value = row
  }

  detailVisible.value = true
}

function validateOpinion(required = true) {
  if (required && !auditForm.opinion.trim()) {
    ElMessage.warning('请先填写审批意见')
    return false
  }

  return true
}

function useOpinionTemplate(text) {
  auditForm.opinion = text
}

async function saveOpinion() {
  if (!currentPlan.value) return

  try {
    await request(API.saveOpinion(currentPlan.value.id), {
      method: 'PUT',
      body: JSON.stringify({
        opinion: auditForm.opinion
      })
    })

    sendApprovalWsAction('SAVE_OPINION', currentPlan.value.id, auditForm.opinion)
    ElMessage.success('审批意见已暂存')
  } catch (error) {
    ElMessage.error(error.message || '暂存失败')
  }
}

async function approvePlan() {
  if (!currentPlan.value) return

  const opinion = auditForm.opinion.trim() || '计划信息完整，符合审批要求，同意通过。'

  try {
    await ElMessageBox.confirm('确认通过该飞行计划吗？', '审批通过', {
      confirmButtonText: '确认通过',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request(API.approve(currentPlan.value.id), {
      method: 'POST',
      body: JSON.stringify({
        opinion
      })
    })

    sendApprovalWsAction('APPROVE', currentPlan.value.id, opinion)

    reviewVisible.value = false
    await refreshPageData()
    ElMessage.success('审批已通过')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '审批失败')
    }
  }
}

async function rejectPlan() {
  if (!currentPlan.value || !validateOpinion(true)) return

  try {
    await ElMessageBox.confirm('确认驳回该飞行计划吗？', '审批驳回', {
      confirmButtonText: '确认驳回',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request(API.reject(currentPlan.value.id), {
      method: 'POST',
      body: JSON.stringify({
        opinion: auditForm.opinion
      })
    })

    sendApprovalWsAction('REJECT', currentPlan.value.id, auditForm.opinion)

    reviewVisible.value = false
    await refreshPageData()
    ElMessage.success('计划已驳回')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '驳回失败')
    }
  }
}

async function returnSupplement() {
  if (!currentPlan.value || !validateOpinion(true)) return

  try {
    await ElMessageBox.confirm('确认退回给操作人员补充材料吗？', '退回补充', {
      confirmButtonText: '确认退回',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request(API.returnSupplement(currentPlan.value.id), {
      method: 'POST',
      body: JSON.stringify({
        opinion: auditForm.opinion
      })
    })

    sendApprovalWsAction('RETURN_SUPPLEMENT', currentPlan.value.id, auditForm.opinion)

    reviewVisible.value = false
    await refreshPageData()
    ElMessage.success('已退回补充')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '退回失败')
    }
  }
}

async function quickApprove(row) {
  currentPlan.value = row
  auditForm.opinion = '计划信息完整，符合审批要求，同意通过。'
  await approvePlan()
}

async function quickReject(row) {
  currentPlan.value = row

  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '快速驳回', {
      confirmButtonText: '确认驳回',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '例如：飞行区域说明不足，请补充后重新提交'
    })

    auditForm.opinion = value
    await rejectPlan()
  } catch {
    // 用户取消，不处理
  }
}

function selectTrackingPlan(row) {
  currentTrackingPlan.value = row
}

function startEditProfile() {
  Object.assign(profileBackup, profileForm)
  profileEditMode.value = true
}

function cancelEditProfile() {
  Object.assign(profileForm, profileBackup)
  profileEditMode.value = false
}

async function saveProfile() {
  if (!profileForm.realName) {
    ElMessage.warning('真实姓名不能为空')
    return
  }

  try {
    await request(API.profile, {
      method: 'PUT',
      body: JSON.stringify(profileForm)
    })

    profileEditMode.value = false
    await loadProfile()
    ElMessage.success('个人资料已保存')
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

function connectApprovalWs() {
  try {
    ws = new WebSocket(WS_URL)

    ws.onopen = () => {
      wsConnected.value = true
      reconnectCount = 0
    }

    ws.onmessage = (event) => {
      handleWsMessage(event.data)
    }

    ws.onerror = () => {
      wsConnected.value = false
    }

    ws.onclose = () => {
      wsConnected.value = false
      scheduleReconnect()
    }
  } catch {
    wsConnected.value = false
  }
}

function scheduleReconnect() {
  clearTimeout(reconnectTimer)

  const delay = Math.min(3000 + reconnectCount * 1000, 10000)
  reconnectCount += 1

  reconnectTimer = setTimeout(() => {
    connectApprovalWs()
  }, delay)
}

function handleWsMessage(raw) {
  try {
    const message = JSON.parse(raw)
    const type = message.type
    const data = message.data || {}

    if (type === 'HEARTBEAT') {
      sendWsMessage({
        type: 'PONG',
        requestId: message.requestId || createRequestId(),
        timestamp: nowText(),
        data: {}
      })
      return
    }

    if (type === 'PLAN_SUBMITTED') {
      const plan = normalizePlan(data)
      const exists = pendingPlans.value.some((item) => item.id === plan.id)

      if (!exists) {
        pendingPlans.value.unshift(plan)
        overview.pendingCount += 1
        ElMessage.success(`收到新的待审批计划：${plan.code}`)
      }

      return
    }

    if (type === 'PLAN_STATUS_CHANGED') {
      refreshPageData()
    }
  } catch {
    console.warn('WebSocket 消息解析失败')
  }
}

function sendWsMessage(message) {
  if (!ws || ws.readyState !== WebSocket.OPEN) return

  ws.send(JSON.stringify(message))
}

function sendApprovalWsAction(action, planId, opinion) {
  sendWsMessage({
    type: 'APPROVAL_ACTION',
    requestId: createRequestId(),
    timestamp: nowText(),
    data: {
      planId,
      action,
      opinion
    }
  })
}

function logout() {
  localStorage.removeItem('uav_token')
  localStorage.removeItem('uav_role')
  localStorage.removeItem('uav_user')
  sessionStorage.removeItem('uav_session_login')
  window.location.href = '/'
}

onMounted(() => {
  loadAllData()
  connectApprovalWs()
})

onBeforeUnmount(() => {
  clearTimeout(reconnectTimer)

  if (ws) {
    ws.close()
    ws = null
  }
})
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.approver-page {
  height: 100vh;
  display: grid;
  grid-template-columns: 230px 1fr;
  background:
    radial-gradient(circle at 82% 6%, rgba(125, 211, 252, 0.22), transparent 34%),
    linear-gradient(135deg, #f5fbff 0%, #eef8ff 50%, #e9f5ff 100%);
  overflow: hidden;
}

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

.approver-main {
  height: 100vh;
  padding: 18px 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.page-content {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.section-page {
  height: 100%;
  overflow-y: auto;
  padding-right: 4px;
}

.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.summary-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  flex-shrink: 0;
}

.summary-item {
  min-height: 104px;
  padding: 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.64);
  border: 1px solid rgba(14, 165, 233, 0.08);
}

.summary-item span {
  color: #68859a;
}

.summary-item strong {
  display: block;
  margin: 8px 0;
  font-size: 26px;
  color: #0f2f4a;
}

.summary-item p {
  margin: 0;
  color: #8aa0b2;
}

.dashboard-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(420px, 0.9fr);
  gap: 14px;
  flex: 1;
  min-height: 0;
  align-items: stretch;
}

.flat-section {
  min-height: 0;
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.58);
  border: 1px solid rgba(14, 165, 233, 0.08);
}

.pending-section,
.process-section {
  height: 100%;
}

.section-title-row {
  margin-bottom: 14px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title-row span {
  color: #0284c7;
  font-size: 12px;
  letter-spacing: 1.6px;
  font-weight: 900;
}

.section-title-row h2 {
  margin: 6px 0 0;
  color: #0f2f4a;
  font-size: 20px;
}

.top-title {
  margin-bottom: 18px;
}

.process-section {
  display: flex;
  flex-direction: column;
}

.process-list {
  display: grid;
  gap: 12px;
}

.process-item {
  min-height: 72px;
  padding: 14px;
  border-radius: 16px;
  background: rgba(241, 248, 255, 0.82);
  display: flex;
  gap: 12px;
  align-items: center;
}

.process-item b {
  width: 38px;
  height: 38px;
  border-radius: 14px;
  background: linear-gradient(135deg, #38bdf8, #0ea5e9);
  color: white;
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.process-item p {
  margin: 0;
  color: #35526c;
  line-height: 1.6;
}

.table-page {
  display: flex;
  flex-direction: column;
}

.table-panel {
  flex: 1;
  min-height: 0;
  padding: 0;
  border-radius: 18px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.36);
  border: 1px solid rgba(14, 165, 233, 0.06);
}

.clean-table {
  width: 100%;
  background: transparent;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input {
  width: 280px;
}

.risk-select {
  width: 140px;
}

.risk-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.risk-summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.risk-summary-card {
  min-height: 104px;
  padding: 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.58);
  border: 1px solid rgba(14, 165, 233, 0.08);
}

.risk-summary-card span {
  color: #68859a;
}

.risk-summary-card strong {
  display: block;
  margin: 8px 0;
  font-size: 26px;
  color: #0f2f4a;
}

.risk-summary-card p {
  margin: 0;
  color: #8aa0b2;
}

.risk-table-panel {
  flex: 1;
  min-height: 0;
}

.tracking-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(420px, 0.95fr);
  gap: 16px;
  height: calc(100% - 56px);
}

.tracking-list,
.tracking-detail {
  height: 100%;
}

.tracking-detail h4 {
  margin: 0 0 6px;
  color: #0f2f4a;
}

.tracking-detail p {
  margin: 0;
  color: #68859a;
}

/* 个人中心 */
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.profile-header {
  padding: 22px 24px;
  border-radius: 22px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.68), rgba(226, 246, 255, 0.68));
  border: 1px solid rgba(14, 165, 233, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
}

.profile-user {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-avatar {
  width: 70px;
  height: 70px;
  border-radius: 24px;
  background:
    radial-gradient(circle at 30% 20%, rgba(255, 255, 255, 0.4), transparent 32%),
    linear-gradient(135deg, #38bdf8, #0ea5e9);
  display: grid;
  place-items: center;
  flex-shrink: 0;
  box-shadow: 0 18px 36px rgba(14, 165, 233, 0.22);
}

.profile-avatar span {
  color: #ffffff;
  font-size: 20px;
  font-weight: 900;
}

.profile-title > span {
  color: #0284c7;
  font-size: 12px;
  letter-spacing: 1.6px;
  font-weight: 900;
}

.profile-title h2 {
  margin: 8px 0 6px;
  color: #0f2f4a;
  font-size: 26px;
}

.profile-title p {
  margin: 0;
  color: #68859a;
  line-height: 1.7;
}

.profile-tags {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.profile-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.profile-stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.profile-stat-card {
  padding: 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.58);
  border: 1px solid rgba(14, 165, 233, 0.08);
}

.profile-stat-card span {
  color: #68859a;
}

.profile-stat-card strong {
  display: block;
  margin: 8px 0;
  color: #0f2f4a;
  font-size: 26px;
}

.profile-stat-card p {
  margin: 0;
  color: #8aa0b2;
}

.profile-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(420px, 0.9fr);
  gap: 16px;
  align-items: stretch;
}

.profile-panel {
  min-height: 260px;
  padding: 20px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.54);
  border: 1px solid rgba(14, 165, 233, 0.08);
}

.permission-list {
  display: grid;
  gap: 12px;
}

.permission-list > div {
  min-height: 58px;
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(241, 248, 255, 0.82);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.permission-list strong {
  color: #0f2f4a;
}

.review-dialog-body {
  display: grid;
  gap: 16px;
}

.review-warning {
  margin-top: 4px;
}

.review-risk-panel {
  padding: 16px;
  border-radius: 16px;
  background: rgba(241, 248, 255, 0.9);
  border: 1px solid rgba(14, 165, 233, 0.12);
}

.risk-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.risk-panel-header span {
  color: #0284c7;
  font-size: 12px;
  letter-spacing: 1.4px;
  font-weight: 900;
}

.risk-panel-header h3 {
  margin: 5px 0 0;
  color: #0f2f4a;
}

.risk-panel-content {
  margin-top: 12px;
  display: grid;
  gap: 8px;
}

.risk-panel-content p {
  margin: 0;
  color: #35526c;
  line-height: 1.7;
}

.opinion-template-panel {
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.62);
  border: 1px solid rgba(14, 165, 233, 0.08);
}

.opinion-template-panel > span {
  display: block;
  margin-bottom: 10px;
  color: #0284c7;
  font-size: 12px;
  letter-spacing: 1.4px;
  font-weight: 900;
}

.template-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.audit-form {
  margin-top: 4px;
}

:deep(.el-table) {
  background: transparent;
}

:deep(.el-table__inner-wrapper::before) {
  background-color: rgba(14, 165, 233, 0.08);
}

:deep(.el-table th.el-table__cell) {
  background: rgba(242, 249, 255, 0.85);
  color: #5d748a;
  font-weight: 800;
}

:deep(.el-table tr) {
  background: rgba(255, 255, 255, 0.42);
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: rgba(247, 252, 255, 0.58);
}

:deep(.el-table td.el-table__cell),
:deep(.el-table th.el-table__cell.is-leaf) {
  border-bottom: 1px solid rgba(14, 165, 233, 0.08);
}

@media (max-width: 1200px) {
  .approver-page {
    grid-template-columns: 1fr;
    height: auto;
    min-height: 100vh;
    overflow: visible;
  }

  .side-nav {
    height: auto;
  }

  .approver-main {
    height: auto;
    min-height: 100vh;
  }

  .summary-row,
  .risk-summary-grid,
  .profile-stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-layout,
  .tracking-layout,
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .tracking-layout {
    height: auto;
  }

  .profile-header {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 768px) {
  .approver-main {
    padding: 16px;
  }

  .summary-row,
  .risk-summary-grid,
  .profile-stat-grid {
    grid-template-columns: 1fr;
  }

  .profile-user {
    align-items: flex-start;
    flex-direction: column;
  }

  .profile-actions {
    width: 100%;
    flex-direction: column;
  }

  .profile-actions .el-button {
    width: 100%;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
  }

  .search-input,
  .risk-select {
    width: 100%;
  }
}
</style>