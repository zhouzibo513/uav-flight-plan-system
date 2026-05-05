<template>
  <div class="operator-page">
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
    <main class="operator-main">
      <section class="page-content">
        <!-- 首页 -->
        <div v-show="activeMenu === 'dashboard'" class="section-page dashboard-page">
          <div class="summary-row">
            <div class="summary-item">
              <span>我的计划</span>
              <strong>{{ totalPlanCount }}</strong>
              <p>累计创建计划</p>
            </div>

            <div class="summary-item">
              <span>待审批</span>
              <strong>{{ pendingPlanCount }}</strong>
              <p>等待审批处理</p>
            </div>

            <div class="summary-item">
              <span>草稿箱</span>
              <strong>{{ draftCount }}</strong>
              <p>未提交计划</p>
            </div>

            <div class="summary-item">
              <span>空域校验</span>
              <strong>{{ latestAirspaceStatus }}</strong>
              <p>最近一次校验结果</p>
            </div>
          </div>

          <div class="dashboard-layout">
            <div class="flat-section recent-section">
              <div class="section-title-row">
                <div>
                  <span>RECENT PLANS</span>
                  <h2>最近提交计划</h2>
                </div>

                <el-button type="primary" link @click="activeMenu = 'myPlans'">
                  查看全部
                </el-button>
              </div>

              <el-table
                v-loading="loading.plans"
                :data="recentPlans"
                stripe
                class="clean-table"
                height="430"
                empty-text="暂无最近提交计划"
              >
                <el-table-column prop="code" label="计划编号" width="160" />
                <el-table-column prop="type" label="任务类型" width="130" />
                <el-table-column prop="area" label="飞行区域" min-width="160" />
                <el-table-column prop="time" label="计划时间" min-width="170" />
                <el-table-column label="状态" width="120">
                  <template #default="{ row }">
                    <el-tag :type="row.tag">{{ row.status }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="flat-section process-section">
              <div class="section-title-row">
                <div>
                  <span>PROCESS</span>
                  <h2>提交流程</h2>
                </div>
              </div>

              <div class="process-list">
                <div class="process-item">
                  <b>01</b>
                  <p>填写计划名称、任务类型、飞行区域、飞行时间、飞行高度和任务描述</p>
                </div>

                <div class="process-item">
                  <b>02</b>
                  <p>关联无人机和驾驶员信息</p>
                </div>

                <div class="process-item">
                  <b>03</b>
                  <p>执行空域环境合规性校验</p>
                </div>

                <div class="process-item">
                  <b>04</b>
                  <p>预览计划并提交审批</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 新建飞行计划 -->
        <div v-show="activeMenu === 'create'" class="section-page">
          <div class="section-title-row top-title">
            <div>
              <span>CREATE PLAN</span>
              <h2>{{ editingDraftId ? '继续编辑草稿' : '计划信息填写' }}</h2>
            </div>

            <div class="header-actions">
              <el-button @click="saveDraft">保存草稿</el-button>
              <el-button type="primary" @click="openPreview">计划预览</el-button>
            </div>
          </div>

          <div class="plain-form">
            <el-form
              ref="planFormRef"
              :model="planForm"
              :rules="planRules"
              label-width="110px"
            >
              <el-row :gutter="22">
                <el-col :span="12">
                  <el-form-item label="计划名称" prop="name">
                    <el-input v-model="planForm.name" placeholder="请输入计划名称" />
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="任务类型" prop="type">
                    <el-select
                      v-model="planForm.type"
                      placeholder="请选择任务类型"
                      class="full-input"
                    >
                      <el-option
                        v-for="item in taskTypeOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="飞行区域" prop="area">
                    <el-input v-model="planForm.area" placeholder="请输入飞行区域" />
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="飞行高度" prop="height">
                    <el-input-number
                      v-model="planForm.height"
                      :min="10"
                      :max="500"
                      controls-position="right"
                      class="full-input"
                    />
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="开始时间" prop="startTime">
                    <el-date-picker
                      v-model="planForm.startTime"
                      type="datetime"
                      placeholder="选择开始时间"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      class="full-input"
                    />
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="结束时间" prop="endTime">
                    <el-date-picker
                      v-model="planForm.endTime"
                      type="datetime"
                      placeholder="选择结束时间"
                      value-format="YYYY-MM-DD HH:mm:ss"
                      class="full-input"
                    />
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="关联无人机" prop="drone">
                    <el-select
                      v-model="planForm.drone"
                      placeholder="请选择无人机"
                      class="full-input"
                    >
                      <el-option
                        v-for="item in availableDroneOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                        :disabled="item.disabled"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>

                <el-col :span="12">
                  <el-form-item label="驾驶员" prop="pilot">
                    <el-select
                      v-model="planForm.pilot"
                      placeholder="请选择驾驶员"
                      class="full-input"
                    >
                      <el-option
                        v-for="item in pilotOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>

                <el-col :span="24">
                  <el-form-item label="任务描述" prop="description">
                    <el-input
                      v-model="planForm.description"
                      type="textarea"
                      :rows="5"
                      placeholder="请输入任务描述"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <div class="form-actions">
                <el-button @click="resetPlanForm">重置</el-button>
                <el-button type="success" @click="checkAirspace">空域校验</el-button>
                <el-button type="primary" @click="submitPlan">提交审批</el-button>
              </div>
            </el-form>

            <el-alert
              v-if="airspaceResult"
              class="result-alert"
              :title="airspaceResult.title"
              :type="airspaceResult.type"
              :description="airspaceResult.desc"
              show-icon
              :closable="false"
            />
          </div>
        </div>

        <!-- 我的计划 -->
        <div v-show="activeMenu === 'myPlans'" class="section-page table-page">
          <div class="section-title-row top-title">
            <div>
              <span>MY PLANS</span>
              <h2>我的飞行计划</h2>
            </div>
          </div>

          <div class="table-panel">
            <el-table
              v-loading="loading.plans"
              :data="myPlans"
              stripe
              class="clean-table"
              height="560"
              empty-text="暂无飞行计划"
            >
              <el-table-column prop="code" label="计划编号" width="160" />
              <el-table-column prop="name" label="计划名称" min-width="170" />
              <el-table-column prop="type" label="任务类型" width="120" />
              <el-table-column prop="area" label="飞行区域" min-width="150" />
              <el-table-column prop="submitTime" label="提交时间" width="170" />
              <el-table-column label="审批状态" width="120">
                <template #default="{ row }">
                  <el-tag :type="row.tag">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="remark" label="备注" min-width="170" />
              <el-table-column label="操作" width="160" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link @click="viewPlanDetail(row)">查看</el-button>
                  <el-button
                    v-if="row.status === '待审批'"
                    type="danger"
                    link
                    @click="withdrawPlan(row)"
                  >
                    撤回
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 空域校验 -->
        <div v-show="activeMenu === 'airspace'" class="section-page">
          <div class="section-title-row top-title">
            <div>
              <span>AIRSPACE CHECK</span>
              <h2>空域环境校验</h2>
            </div>
          </div>

          <div class="plain-form airspace-form">
            <el-form :model="airspaceForm" label-width="110px">
              <el-form-item label="飞行区域">
                <el-input v-model="airspaceForm.area" placeholder="请输入飞行区域" />
              </el-form-item>

              <el-form-item label="计划高度">
                <el-input-number
                  v-model="airspaceForm.height"
                  :min="10"
                  :max="500"
                  controls-position="right"
                  class="full-input"
                />
              </el-form-item>

              <el-form-item label="计划时间">
                <el-date-picker
                  v-model="airspaceForm.time"
                  type="datetimerange"
                  range-separator="至"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  class="full-input"
                />
              </el-form-item>

              <div class="form-actions">
                <el-button type="primary" @click="checkAirspaceOnly">开始校验</el-button>
              </div>
            </el-form>

            <el-alert
              v-if="airspaceOnlyResult"
              class="result-alert"
              :title="airspaceOnlyResult.title"
              :type="airspaceOnlyResult.type"
              :description="airspaceOnlyResult.desc"
              show-icon
              :closable="false"
            />
          </div>
        </div>

        <!-- 草稿箱 -->
        <div v-show="activeMenu === 'drafts'" class="section-page table-page">
          <div class="section-title-row top-title">
            <div>
              <span>DRAFTS</span>
              <h2>计划草稿箱</h2>
            </div>
          </div>

          <div class="table-panel">
            <el-table
              v-loading="loading.drafts"
              :data="draftPlans"
              stripe
              class="clean-table"
              height="560"
              empty-text="暂无草稿"
            >
              <el-table-column prop="name" label="草稿名称" min-width="180" />
              <el-table-column prop="type" label="任务类型" width="120" />
              <el-table-column prop="area" label="飞行区域" min-width="160" />
              <el-table-column prop="updateTime" label="最近保存时间" width="170" />
              <el-table-column label="操作" width="180">
                <template #default="{ row }">
                  <el-button type="primary" link @click="editDraft(row)">
                    继续编辑
                  </el-button>
                  <el-button type="danger" link @click="deleteDraft(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>

        <!-- 个人中心 -->
        <div v-show="activeMenu === 'profile'" class="section-page">
          <div class="profile-page">
            <section class="profile-header">
              <div class="profile-user">
                <div class="profile-avatar">
                  <span>UAV</span>
                </div>

                <div class="profile-title">
                  <span>OPERATOR PROFILE</span>
                  <h2>{{ profileForm.realName || '无人机操作人员' }}</h2>
                  <p>
                    当前账号用于飞行计划创建、空域校验、无人机关联和本人计划状态跟踪。
                  </p>

                  <div class="profile-tags">
                    <el-tag type="success">账号正常</el-tag>
                    <el-tag>操作人员</el-tag>
                    <el-tag type="info">{{ profileForm.department || '飞行计划管理' }}</el-tag>
                  </div>
                </div>
              </div>

              <div class="profile-actions">
                <el-button v-if="!profileEditMode" type="primary" @click="startEditProfile">
                  编辑资料
                </el-button>
                <el-button v-if="profileEditMode" @click="cancelEditProfile">
                  取消
                </el-button>
                <el-button v-if="profileEditMode" type="success" @click="saveProfile">
                  保存修改
                </el-button>
              </div>
            </section>

            <section class="profile-stat-grid">
              <div class="profile-stat-card">
                <span>累计计划</span>
                <strong>{{ totalPlanCount }}</strong>
                <p>当前账号下的飞行计划总数</p>
              </div>

              <div class="profile-stat-card">
                <span>审批通过率</span>
                <strong>{{ approvalRate }}%</strong>
                <p>已完成审批计划的通过情况</p>
              </div>

              <div class="profile-stat-card">
                <span>绑定无人机</span>
                <strong>{{ boundDrones.length }}</strong>
                <p>当前可关联使用的无人机数量</p>
              </div>

              <div class="profile-stat-card">
                <span>安全状态</span>
                <strong>{{ riskRecord }}</strong>
                <p>当前飞行任务风险状态</p>
              </div>
            </section>

            <section class="profile-layout">
              <div class="profile-panel profile-form-panel">
                <div class="section-title-row">
                  <div>
                    <span>BASIC INFO</span>
                    <h2>个人资料</h2>
                  </div>
                </div>

                <el-form :model="profileForm" label-width="96px" class="profile-form">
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
                      <el-form-item label="所属单位">
                        <el-input
                          v-model="profileForm.department"
                          :disabled="!profileEditMode"
                          placeholder="请输入所属单位"
                        />
                      </el-form-item>
                    </el-col>

                    <el-col :span="12">
                      <el-form-item label="常用基地">
                        <el-input
                          v-model="profileForm.base"
                          :disabled="!profileEditMode"
                          placeholder="请输入常用起降基地"
                        />
                      </el-form-item>
                    </el-col>

                    <el-col :span="24">
                      <el-form-item label="个人说明">
                        <el-input
                          v-model="profileForm.description"
                          :disabled="!profileEditMode"
                          type="textarea"
                          :rows="3"
                          placeholder="请输入个人说明"
                        />
                      </el-form-item>
                    </el-col>
                  </el-row>
                </el-form>
              </div>

              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>SECURITY</span>
                    <h2>账号安全</h2>
                  </div>
                </div>

                <div class="security-list">
                  <div class="security-item">
                    <div>
                      <strong>登录密码</strong>
                      <p>建议定期修改密码，保护账号安全</p>
                    </div>
                    <el-button type="primary" plain @click="passwordVisible = true">
                      修改密码
                    </el-button>
                  </div>

                  <div class="security-item">
                    <div>
                      <strong>手机号绑定</strong>
                      <p>{{ profileForm.phone || '暂未填写手机号' }}</p>
                    </div>
                    <el-tag :type="profileForm.phone ? 'success' : 'warning'">
                      {{ profileForm.phone ? '已绑定' : '未绑定' }}
                    </el-tag>
                  </div>

                  <div class="security-item">
                    <div>
                      <strong>账号状态</strong>
                      <p>当前账号可正常提交飞行计划</p>
                    </div>
                    <el-tag type="success">正常</el-tag>
                  </div>
                </div>
              </div>
            </section>

            <section class="profile-layout">
              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>BOUND UAV</span>
                    <h2>绑定无人机</h2>
                  </div>
                  <el-button type="primary" link @click="addDroneVisible = true">
                    新增绑定
                  </el-button>
                </div>

                <el-table
                  v-loading="loading.drones"
                  :data="boundDrones"
                  class="clean-table"
                  height="250"
                  empty-text="暂无绑定无人机"
                >
                  <el-table-column prop="code" label="无人机编号" width="130" />
                  <el-table-column prop="model" label="型号" min-width="140" />
                  <el-table-column prop="purpose" label="适用任务" min-width="140" />
                  <el-table-column label="状态" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.tag">{{ row.status }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120">
                    <template #default="{ row }">
                      <el-button type="danger" link @click="removeDrone(row)">
                        解绑
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>CERTIFICATION</span>
                    <h2>飞行资质</h2>
                  </div>
                </div>

                <div class="certificate-list">
                  <div
                    v-for="item in certificates"
                    :key="item.name"
                    class="certificate-item"
                  >
                    <div>
                      <strong>{{ item.name }}</strong>
                      <p>{{ item.desc }}</p>
                    </div>
                    <el-tag :type="item.tag">{{ item.status }}</el-tag>
                  </div>
                </div>
              </div>
            </section>

            <section class="profile-layout">
              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>EMERGENCY CONTACT</span>
                    <h2>紧急联系人</h2>
                  </div>

                  <el-button
                    v-if="!contactEditMode"
                    type="primary"
                    link
                    @click="startEditContact"
                  >
                    编辑
                  </el-button>
                  <div v-if="contactEditMode" class="small-actions">
                    <el-button type="primary" link @click="cancelContact">取消</el-button>
                    <el-button type="success" link @click="saveContact">保存</el-button>
                  </div>
                </div>

                <el-form :model="emergencyContact" label-width="96px">
                  <el-form-item label="联系人">
                    <el-input
                      v-model="emergencyContact.name"
                      :disabled="!contactEditMode"
                      placeholder="请输入联系人姓名"
                    />
                  </el-form-item>

                  <el-form-item label="联系电话">
                    <el-input
                      v-model="emergencyContact.phone"
                      :disabled="!contactEditMode"
                      placeholder="请输入联系人电话"
                    />
                  </el-form-item>

                  <el-form-item label="关系">
                    <el-input
                      v-model="emergencyContact.relation"
                      :disabled="!contactEditMode"
                      placeholder="例如：项目负责人 / 安全员"
                    />
                  </el-form-item>
                </el-form>
              </div>

              <div class="profile-panel">
                <div class="section-title-row">
                  <div>
                    <span>MESSAGE SETTING</span>
                    <h2>消息提醒</h2>
                  </div>
                </div>

                <div class="message-setting-list">
                  <div>
                    <div>
                      <strong>审批结果提醒</strong>
                      <p>计划通过或驳回时提醒</p>
                    </div>
                    <el-switch v-model="messageSetting.approval" @change="saveMessageSetting" />
                  </div>

                  <div>
                    <div>
                      <strong>空域风险提醒</strong>
                      <p>空域校验异常时提醒</p>
                    </div>
                    <el-switch v-model="messageSetting.airspace" @change="saveMessageSetting" />
                  </div>

                  <div>
                    <div>
                      <strong>设备状态提醒</strong>
                      <p>无人机待保养或不可用时提醒</p>
                    </div>
                    <el-switch v-model="messageSetting.device" @change="saveMessageSetting" />
                  </div>
                </div>
              </div>
            </section>
          </div>
        </div>
      </section>
    </main>

    <!-- 计划预览弹窗 -->
    <el-dialog v-model="previewVisible" title="飞行计划预览" width="680px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="计划名称">{{ planForm.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ planForm.type || '-' }}</el-descriptions-item>
        <el-descriptions-item label="飞行区域">{{ planForm.area || '-' }}</el-descriptions-item>
        <el-descriptions-item label="飞行高度">{{ planForm.height }} m</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ planForm.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ planForm.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="关联无人机">{{ planForm.drone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="驾驶员">{{ planForm.pilot || '-' }}</el-descriptions-item>
        <el-descriptions-item label="任务描述" :span="2">
          {{ planForm.description || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="submitPlan">确认提交</el-button>
      </template>
    </el-dialog>

    <!-- 计划详情弹窗 -->
    <el-dialog v-model="planDetailVisible" title="飞行计划详情" width="720px">
      <el-descriptions v-if="currentPlanDetail" :column="2" border>
        <el-descriptions-item label="计划编号">{{ currentPlanDetail.code }}</el-descriptions-item>
        <el-descriptions-item label="计划名称">{{ currentPlanDetail.name }}</el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ currentPlanDetail.type }}</el-descriptions-item>
        <el-descriptions-item label="飞行区域">{{ currentPlanDetail.area }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentPlanDetail.submitTime }}</el-descriptions-item>
        <el-descriptions-item label="审批状态">{{ currentPlanDetail.status }}</el-descriptions-item>
        <el-descriptions-item label="飞行高度">{{ currentPlanDetail.height || '-' }} m</el-descriptions-item>
        <el-descriptions-item label="关联无人机">{{ currentPlanDetail.drone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="驾驶员">{{ currentPlanDetail.pilot || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentPlanDetail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="任务描述" :span="2">
          {{ currentPlanDetail.description || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="planDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="passwordVisible" title="修改密码" width="460px">
      <el-form :model="passwordForm" label-width="90px">
        <el-form-item label="原密码">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
            placeholder="请输入原密码"
          />
        </el-form-item>

        <el-form-item label="新密码">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="请输入新密码"
          />
        </el-form-item>

        <el-form-item label="确认密码">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 新增绑定无人机弹窗 -->
    <el-dialog v-model="addDroneVisible" title="新增绑定无人机" width="520px">
      <el-form :model="newDroneForm" label-width="100px">
        <el-form-item label="无人机编号">
          <el-input v-model="newDroneForm.code" placeholder="请输入无人机编号" />
        </el-form-item>

        <el-form-item label="无人机型号">
          <el-input v-model="newDroneForm.model" placeholder="请输入无人机型号" />
        </el-form-item>

        <el-form-item label="适用任务">
          <el-select
            v-model="newDroneForm.purpose"
            placeholder="请选择适用任务"
            class="full-input"
          >
            <el-option
              v-for="item in taskTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="addDroneVisible = false">取消</el-button>
        <el-button type="primary" @click="addDrone">确认绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const API_BASE = '/api'

const USE_LOCAL_MOCK_WHEN_API_FAILED = true
const MOCK_STORAGE_KEY = 'uav_operator_mock_data'

const API = {
  overview: `${API_BASE}/operator/overview`,

  plans: `${API_BASE}/operator/plans`,
  planDetail: (id) => `${API_BASE}/operator/plans/${id}`,
  withdrawPlan: (id) => `${API_BASE}/operator/plans/${id}/withdraw`,

  drafts: `${API_BASE}/operator/drafts`,
  draftDetail: (id) => `${API_BASE}/operator/drafts/${id}`,

  airspaceCheck: `${API_BASE}/operator/airspace/check`,

  profile: `${API_BASE}/operator/profile`,
  password: `${API_BASE}/operator/password`,

  contact: `${API_BASE}/operator/emergency-contact`,
  messageSetting: `${API_BASE}/operator/message-settings`,

  drones: `${API_BASE}/operator/drones`,
  bindDrone: `${API_BASE}/operator/drones/bind`,
  unbindDrone: (id) => `${API_BASE}/operator/drones/${id}/unbind`,

  pilots: `${API_BASE}/operator/pilots`,
  taskTypes: `${API_BASE}/dict/task-types`,
  certificates: `${API_BASE}/operator/certificates`
}

const activeMenu = ref('dashboard')
const previewVisible = ref(false)
const planDetailVisible = ref(false)
const passwordVisible = ref(false)
const addDroneVisible = ref(false)
const profileEditMode = ref(false)
const contactEditMode = ref(false)
const planFormRef = ref(null)
const airspaceResult = ref(null)
const airspaceOnlyResult = ref(null)
const editingDraftId = ref(null)
const currentPlanDetail = ref(null)

const loading = reactive({
  overview: false,
  plans: false,
  drafts: false,
  profile: false,
  drones: false
})

const menuList = [
  { key: 'dashboard', name: '首页', icon: '▦' },
  { key: 'create', name: '新建飞行计划', icon: '✦' },
  { key: 'myPlans', name: '我的计划', icon: '📄' },
  { key: 'airspace', name: '空域校验', icon: '◎' },
  { key: 'drafts', name: '草稿箱', icon: '📝' },
  { key: 'profile', name: '个人中心', icon: '☻' }
]

const overview = reactive({
  totalPlanCount: 0,
  pendingPlanCount: 0,
  draftCount: 0,
  latestAirspaceStatus: '暂无'
})

const myPlans = ref([])
const draftPlans = ref([])
const recentPlans = ref([])
const boundDrones = ref([])
const pilotOptions = ref([])
const taskTypeOptions = ref([])
const certificates = ref([])

const profileForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  department: '',
  base: '',
  description: ''
})

const profileBackup = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  department: '',
  base: '',
  description: ''
})

const emergencyContact = reactive({
  name: '',
  phone: '',
  relation: ''
})

const contactBackup = reactive({
  name: '',
  phone: '',
  relation: ''
})

const messageSetting = reactive({
  approval: true,
  airspace: true,
  device: true
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const newDroneForm = reactive({
  code: '',
  model: '',
  purpose: ''
})

const planForm = reactive({
  name: '',
  type: '',
  area: '',
  height: 120,
  startTime: '',
  endTime: '',
  drone: '',
  pilot: '',
  description: ''
})

const airspaceForm = reactive({
  area: '',
  height: 120,
  time: []
})

const planRules = {
  name: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  area: [{ required: true, message: '请输入飞行区域', trigger: 'blur' }],
  height: [{ required: true, message: '请输入飞行高度', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  drone: [{ required: true, message: '请选择无人机', trigger: 'change' }],
  pilot: [{ required: true, message: '请选择驾驶员', trigger: 'change' }],
  description: [{ required: true, message: '请输入任务描述', trigger: 'blur' }]
}

const totalPlanCount = computed(() => overview.totalPlanCount ?? 0)
const pendingPlanCount = computed(() => overview.pendingPlanCount ?? 0)
const draftCount = computed(() => overview.draftCount ?? 0)
const latestAirspaceStatus = computed(() => overview.latestAirspaceStatus || '暂无')

const approvalRate = computed(() => {
  const finishedPlans = myPlans.value.filter(
    (item) => item.status === '已通过' || item.status === '已驳回'
  )

  if (!finishedPlans.length) return 0

  const approved = finishedPlans.filter((item) => item.status === '已通过').length
  return Math.round((approved / finishedPlans.length) * 100)
})

const riskRecord = computed(() => {
  const rejected = myPlans.value.filter((item) => item.status === '已驳回').length
  return rejected > 0 ? '需关注' : '正常'
})

const availableDroneOptions = computed(() => {
  return boundDrones.value.map((item) => ({
    label: `${item.code || ''} ${item.model || ''} / ${item.status || '未知'}`,
    value: item.code,
    disabled: item.status !== '可用'
  }))
})

function getDefaultMockData() {
  return {
    plans: [],
    drafts: [],
    drones: [
      {
        id: 'drone-001',
        code: 'UAV-001',
        model: 'M350 RTK',
        purpose: '巡检任务',
        status: '可用'
      },
      {
        id: 'drone-002',
        code: 'UAV-002',
        model: 'M30T',
        purpose: '应急任务',
        status: '可用'
      }
    ],
    pilots: [
      { id: 'pilot-001', name: '张明', certificate: 'AOPA 证书有效' },
      { id: 'pilot-002', name: '李航', certificate: 'AOPA 证书有效' }
    ],
    taskTypes: [
      { label: '巡检任务', value: '巡检任务' },
      { label: '测绘任务', value: '测绘任务' },
      { label: '应急任务', value: '应急任务' },
      { label: '运输任务', value: '运输任务' }
    ],
    profile: {
      username: 'operator',
      realName: '无人机操作人员',
      phone: '',
      email: '',
      department: '低空飞行任务组',
      base: '',
      description: ''
    },
    contact: {
      name: '',
      phone: '',
      relation: ''
    },
    messageSetting: {
      approval: true,
      airspace: true,
      device: true
    },
    certificates: [
      {
        name: '实名信息认证',
        desc: '用于确认操作人员身份信息',
        status: '已认证',
        tag: 'success'
      },
      {
        name: '无人机驾驶员资质',
        desc: 'AOPA / UTC 等证书信息',
        status: '有效',
        tag: 'success'
      }
    ],
    latestAirspaceStatus: '暂无'
  }
}

function getMockData() {
  const raw = localStorage.getItem(MOCK_STORAGE_KEY)

  if (!raw) {
    const data = getDefaultMockData()
    localStorage.setItem(MOCK_STORAGE_KEY, JSON.stringify(data))
    return data
  }

  try {
    return {
      ...getDefaultMockData(),
      ...JSON.parse(raw)
    }
  } catch {
    const data = getDefaultMockData()
    localStorage.setItem(MOCK_STORAGE_KEY, JSON.stringify(data))
    return data
  }
}

function saveMockData(data) {
  localStorage.setItem(MOCK_STORAGE_KEY, JSON.stringify(data))
}

function nowText() {
  const now = new Date()
  const pad = (num) => String(num).padStart(2, '0')

  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(
    now.getHours()
  )}:${pad(now.getMinutes())}`
}

function createPlanCode(list) {
  const now = new Date()
  const pad = (num) => String(num).padStart(2, '0')
  const date = `${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}`
  const index = String(list.length + 1).padStart(3, '0')
  return `FP${date}${index}`
}

async function mockRequest(url, options = {}) {
  const db = getMockData()
  const method = (options.method || 'GET').toUpperCase()
  const path = url.replace(API_BASE, '')
  const body = options.body ? JSON.parse(options.body) : {}

  if (path === '/operator/overview' && method === 'GET') {
    return {
      totalPlanCount: db.plans.length + db.drafts.length,
      pendingPlanCount: db.plans.filter((item) => item.status === '待审批').length,
      draftCount: db.drafts.length,
      latestAirspaceStatus: db.latestAirspaceStatus || '暂无',
      recentPlans: db.plans.slice(0, 5)
    }
  }

  if (path === '/operator/plans' && method === 'GET') {
    return db.plans
  }

  if (path === '/operator/plans' && method === 'POST') {
    const newPlan = {
      id: `plan-${Date.now()}`,
      planCode: createPlanCode(db.plans),
      planName: body.planName,
      taskType: body.taskType,
      flightArea: body.flightArea,
      flightHeight: body.flightHeight,
      startTime: body.startTime,
      endTime: body.endTime,
      droneCode: body.droneCode,
      pilotName: body.pilotName,
      taskDescription: body.taskDescription,
      createdTime: nowText(),
      approvalStatus: '待审批',
      remark: '等待审批人员处理'
    }

    db.plans.unshift(newPlan)
    saveMockData(db)
    return newPlan
  }

  const planDetailMatch = path.match(/^\/operator\/plans\/([^/]+)$/)
  if (planDetailMatch && method === 'GET') {
    return db.plans.find((item) => item.id === planDetailMatch[1]) || {}
  }

  const withdrawMatch = path.match(/^\/operator\/plans\/([^/]+)\/withdraw$/)
  if (withdrawMatch && method === 'POST') {
    const id = withdrawMatch[1]
    const index = db.plans.findIndex((item) => item.id === id)

    if (index !== -1) {
      const plan = db.plans[index]
      db.plans.splice(index, 1)

      db.drafts.unshift({
        id: `draft-${Date.now()}`,
        planName: plan.planName,
        taskType: plan.taskType,
        flightArea: plan.flightArea,
        flightHeight: plan.flightHeight,
        startTime: plan.startTime,
        endTime: plan.endTime,
        droneCode: plan.droneCode,
        pilotName: plan.pilotName,
        taskDescription: plan.taskDescription,
        updatedTime: nowText()
      })

      saveMockData(db)
    }

    return true
  }

  if (path === '/operator/drafts' && method === 'GET') {
    return db.drafts
  }

  if (path === '/operator/drafts' && method === 'POST') {
    const draft = {
      id: `draft-${Date.now()}`,
      planName: body.planName || '未命名草稿',
      taskType: body.taskType || '',
      flightArea: body.flightArea || '',
      flightHeight: body.flightHeight,
      startTime: body.startTime,
      endTime: body.endTime,
      droneCode: body.droneCode,
      pilotName: body.pilotName,
      taskDescription: body.taskDescription,
      updatedTime: nowText()
    }

    db.drafts.unshift(draft)
    saveMockData(db)
    return draft
  }

  const draftMatch = path.match(/^\/operator\/drafts\/([^/]+)$/)
  if (draftMatch && method === 'PUT') {
    const id = draftMatch[1]
    const index = db.drafts.findIndex((item) => item.id === id)

    if (index !== -1) {
      db.drafts[index] = {
        ...db.drafts[index],
        planName: body.planName || '未命名草稿',
        taskType: body.taskType || '',
        flightArea: body.flightArea || '',
        flightHeight: body.flightHeight,
        startTime: body.startTime,
        endTime: body.endTime,
        droneCode: body.droneCode,
        pilotName: body.pilotName,
        taskDescription: body.taskDescription,
        updatedTime: nowText()
      }
    }

    saveMockData(db)
    return db.drafts[index] || {}
  }

  if (draftMatch && method === 'DELETE') {
    const id = draftMatch[1]
    db.drafts = db.drafts.filter((item) => item.id !== id)
    saveMockData(db)
    return true
  }

  if (path === '/operator/airspace/check' && method === 'POST') {
    let result

    if ((body.flightArea || '').includes('禁飞') || Number(body.flightHeight) > 300) {
      result = {
        type: 'error',
        title: '空域校验未通过',
        desc: '当前飞行区域或高度存在风险，请修改后重新校验。'
      }
      db.latestAirspaceStatus = '异常'
    } else if (Number(body.flightHeight) > 180) {
      result = {
        type: 'warning',
        title: '需要人工复核',
        desc: '当前飞行高度较高，建议提交审批人员进一步确认。'
      }
      db.latestAirspaceStatus = '待复核'
    } else {
      result = {
        type: 'success',
        title: '空域校验通过',
        desc: '当前空域条件满足飞行计划申请要求。'
      }
      db.latestAirspaceStatus = '正常'
    }

    saveMockData(db)
    return result
  }

  if (path === '/operator/profile' && method === 'GET') {
    return db.profile
  }

  if (path === '/operator/profile' && method === 'PUT') {
    db.profile = { ...db.profile, ...body }
    saveMockData(db)
    return db.profile
  }

  if (path === '/operator/password' && method === 'PUT') {
    return true
  }

  if (path === '/operator/emergency-contact' && method === 'GET') {
    return db.contact
  }

  if (path === '/operator/emergency-contact' && method === 'PUT') {
    db.contact = { ...db.contact, ...body }
    saveMockData(db)
    return db.contact
  }

  if (path === '/operator/message-settings' && method === 'GET') {
    return db.messageSetting
  }

  if (path === '/operator/message-settings' && method === 'PUT') {
    db.messageSetting = { ...db.messageSetting, ...body }
    saveMockData(db)
    return db.messageSetting
  }

  if (path === '/operator/drones' && method === 'GET') {
    return db.drones
  }

  if (path === '/operator/drones/bind' && method === 'POST') {
    const drone = {
      id: `drone-${Date.now()}`,
      code: body.droneCode,
      model: body.droneModel,
      purpose: body.purpose,
      status: '可用'
    }

    db.drones.push(drone)
    saveMockData(db)
    return drone
  }

  const unbindMatch = path.match(/^\/operator\/drones\/([^/]+)\/unbind$/)
  if (unbindMatch && method === 'DELETE') {
    db.drones = db.drones.filter((item) => item.id !== unbindMatch[1])
    saveMockData(db)
    return true
  }

  if (path === '/operator/pilots' && method === 'GET') {
    return db.pilots
  }

  if (path === '/dict/task-types' && method === 'GET') {
    return db.taskTypes
  }

  if (path === '/operator/certificates' && method === 'GET') {
    return db.certificates
  }

  return {}
}

async function request(url, options = {}) {
  const token = localStorage.getItem('uav_token')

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

function getStatusTag(status) {
  const map = {
    待审批: 'warning',
    已通过: 'success',
    已驳回: 'danger',
    已撤回: 'info'
  }

  return map[status] || 'info'
}

function getCertificateTag(status) {
  if (status === '已认证' || status === '有效' || status === '已完成') return 'success'
  if (status === '待审核' || status === '即将过期') return 'warning'
  if (status === '异常' || status === '已过期') return 'danger'
  return 'info'
}

function normalizePlan(item) {
  return {
    id: item.id,
    code: item.code || item.planCode,
    name: item.name || item.planName,
    type: item.type || item.taskType,
    area: item.area || item.flightArea,
    submitTime: item.submitTime || item.createdTime,
    status: item.status || item.approvalStatus,
    tag: getStatusTag(item.status || item.approvalStatus),
    remark: item.remark || item.comment || '',
    height: item.height || item.flightHeight,
    startTime: item.startTime,
    endTime: item.endTime,
    drone: item.drone || item.droneCode,
    pilot: item.pilot || item.pilotName,
    description: item.description || item.taskDescription
  }
}

function normalizeDraft(item) {
  return {
    id: item.id,
    name: item.name || item.planName,
    type: item.type || item.taskType,
    area: item.area || item.flightArea,
    height: item.height || item.flightHeight || 120,
    startTime: item.startTime || '',
    endTime: item.endTime || '',
    drone: item.drone || item.droneCode || '',
    pilot: item.pilot || item.pilotName || '',
    description: item.description || item.taskDescription || '',
    updateTime: item.updateTime || item.updatedTime || ''
  }
}

function buildPlanPayload() {
  return {
    planName: planForm.name,
    taskType: planForm.type,
    flightArea: planForm.area,
    flightHeight: planForm.height,
    startTime: planForm.startTime,
    endTime: planForm.endTime,
    droneCode: planForm.drone,
    pilotName: planForm.pilot,
    taskDescription: planForm.description
  }
}

async function loadAllData() {
  await Promise.allSettled([
    loadOverview(),
    loadPlans(),
    loadDrafts(),
    loadProfile(),
    loadDrones(),
    loadPilots(),
    loadTaskTypes(),
    loadCertificates(),
    loadEmergencyContact(),
    loadMessageSetting()
  ])
}

async function loadOverview() {
  loading.overview = true

  try {
    const data = await request(API.overview)

    overview.totalPlanCount = data.totalPlanCount ?? 0
    overview.pendingPlanCount = data.pendingPlanCount ?? 0
    overview.draftCount = data.draftCount ?? 0
    overview.latestAirspaceStatus = data.latestAirspaceStatus || '暂无'

    if (Array.isArray(data.recentPlans)) {
      recentPlans.value = data.recentPlans.map(normalizePlan).map((item) => ({
        ...item,
        time: item.submitTime
      }))
    }
  } finally {
    loading.overview = false
  }
}

async function loadPlans() {
  loading.plans = true

  try {
    const data = await request(API.plans)
    const list = Array.isArray(data) ? data : data.records || data.list || []

    myPlans.value = list.map(normalizePlan)

    if (!recentPlans.value.length) {
      recentPlans.value = myPlans.value.slice(0, 5).map((item) => ({
        ...item,
        time: item.submitTime
      }))
    }
  } finally {
    loading.plans = false
  }
}

async function loadDrafts() {
  loading.drafts = true

  try {
    const data = await request(API.drafts)
    const list = Array.isArray(data) ? data : data.records || data.list || []

    draftPlans.value = list.map(normalizeDraft)
  } finally {
    loading.drafts = false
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
      base: data.base || data.commonBase || '',
      description: data.description || ''
    })
  } finally {
    loading.profile = false
  }
}

async function loadEmergencyContact() {
  const data = await request(API.contact)

  Object.assign(emergencyContact, {
    name: data.name || '',
    phone: data.phone || '',
    relation: data.relation || ''
  })
}

async function loadMessageSetting() {
  const data = await request(API.messageSetting)

  Object.assign(messageSetting, {
    approval: Boolean(data.approval),
    airspace: Boolean(data.airspace),
    device: Boolean(data.device)
  })
}

async function loadDrones() {
  loading.drones = true

  try {
    const data = await request(API.drones)
    const list = Array.isArray(data) ? data : data.records || data.list || []

    boundDrones.value = list.map((item) => ({
      id: item.id,
      code: item.code || item.droneCode,
      model: item.model || item.droneModel,
      purpose: item.purpose || item.taskType,
      status: item.status || '未知',
      tag: item.status === '可用' ? 'success' : 'warning'
    }))
  } finally {
    loading.drones = false
  }
}

async function loadPilots() {
  const data = await request(API.pilots)
  const list = Array.isArray(data) ? data : data.records || data.list || []

  pilotOptions.value = list.map((item) => ({
    label: item.label || `${item.name || item.pilotName}${item.certificate ? ` / ${item.certificate}` : ''}`,
    value: item.value || item.name || item.pilotName
  }))
}

async function loadTaskTypes() {
  const data = await request(API.taskTypes)
  const list = Array.isArray(data) ? data : data.records || data.list || []

  taskTypeOptions.value = list.map((item) => ({
    label: item.label || item.name,
    value: item.value || item.name
  }))
}

async function loadCertificates() {
  const data = await request(API.certificates)
  const list = Array.isArray(data) ? data : data.records || data.list || []

  certificates.value = list.map((item) => ({
    name: item.name,
    desc: item.desc || item.description,
    status: item.status,
    tag: item.tag || getCertificateTag(item.status)
  }))
}

function resetPlanForm() {
  planForm.name = ''
  planForm.type = ''
  planForm.area = ''
  planForm.height = 120
  planForm.startTime = ''
  planForm.endTime = ''
  planForm.drone = ''
  planForm.pilot = ''
  planForm.description = ''
  airspaceResult.value = null
  editingDraftId.value = null
}

function openPreview() {
  planFormRef.value.validate((valid) => {
    if (!valid) return
    previewVisible.value = true
  })
}

async function submitPlan() {
  planFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      await ElMessageBox.confirm('确认提交该飞行计划至审批流程吗？', '提交审批', {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'warning'
      })

      await request(API.plans, {
        method: 'POST',
        body: JSON.stringify(buildPlanPayload())
      })

      if (editingDraftId.value) {
        await request(API.draftDetail(editingDraftId.value), {
          method: 'DELETE'
        })
      }

      previewVisible.value = false
      resetPlanForm()

      await Promise.all([loadOverview(), loadPlans(), loadDrafts()])

      activeMenu.value = 'myPlans'
      ElMessage.success('飞行计划已提交')
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '提交失败')
      }
    }
  })
}

async function saveDraft() {
  if (!planForm.name && !planForm.type && !planForm.area) {
    ElMessage.warning('请至少填写计划名称、任务类型或飞行区域后再保存草稿')
    return
  }

  try {
    const method = editingDraftId.value ? 'PUT' : 'POST'
    const url = editingDraftId.value ? API.draftDetail(editingDraftId.value) : API.drafts

    await request(url, {
      method,
      body: JSON.stringify(buildPlanPayload())
    })

    resetPlanForm()
    await Promise.all([loadOverview(), loadDrafts()])

    activeMenu.value = 'drafts'
    ElMessage.success(editingDraftId.value ? '草稿已更新' : '草稿已保存')
  } catch (error) {
    ElMessage.error(error.message || '保存草稿失败')
  }
}

function editDraft(row) {
  planForm.name = row.name || ''
  planForm.type = row.type || ''
  planForm.area = row.area || ''
  planForm.height = row.height || 120
  planForm.startTime = row.startTime || ''
  planForm.endTime = row.endTime || ''
  planForm.drone = row.drone || ''
  planForm.pilot = row.pilot || ''
  planForm.description = row.description || ''
  editingDraftId.value = row.id
  activeMenu.value = 'create'
}

async function deleteDraft(row) {
  try {
    await ElMessageBox.confirm('确认删除该草稿吗？', '删除草稿', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request(API.draftDetail(row.id), {
      method: 'DELETE'
    })

    await Promise.all([loadOverview(), loadDrafts()])
    ElMessage.success('草稿已删除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除草稿失败')
    }
  }
}

async function viewPlanDetail(row) {
  try {
    const data = await request(API.planDetail(row.id))
    currentPlanDetail.value = normalizePlan(data)
  } catch {
    currentPlanDetail.value = row
  }

  planDetailVisible.value = true
}

async function withdrawPlan(row) {
  try {
    await ElMessageBox.confirm('确认撤回该待审批计划吗？撤回后会转入草稿箱。', '撤回计划', {
      confirmButtonText: '确认撤回',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request(API.withdrawPlan(row.id), {
      method: 'POST'
    })

    await Promise.all([loadOverview(), loadPlans(), loadDrafts()])
    ElMessage.success('计划已撤回')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '撤回失败')
    }
  }
}

async function checkAirspace() {
  if (!planForm.area) {
    ElMessage.warning('请先填写飞行区域')
    return
  }

  try {
    const data = await request(API.airspaceCheck, {
      method: 'POST',
      body: JSON.stringify({
        flightArea: planForm.area,
        flightHeight: planForm.height,
        startTime: planForm.startTime,
        endTime: planForm.endTime
      })
    })

    airspaceResult.value = {
      type: data.type || 'success',
      title: data.title || '空域校验完成',
      desc: data.desc || data.description || ''
    }

    await loadOverview()
  } catch (error) {
    ElMessage.error(error.message || '空域校验失败')
  }
}

async function checkAirspaceOnly() {
  if (!airspaceForm.area) {
    ElMessage.warning('请输入飞行区域')
    return
  }

  try {
    const data = await request(API.airspaceCheck, {
      method: 'POST',
      body: JSON.stringify({
        flightArea: airspaceForm.area,
        flightHeight: airspaceForm.height,
        timeRange: airspaceForm.time
      })
    })

    airspaceOnlyResult.value = {
      type: data.type || 'success',
      title: data.title || '校验完成',
      desc: data.desc || data.description || ''
    }

    await loadOverview()
  } catch (error) {
    ElMessage.error(error.message || '空域校验失败')
  }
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

  if (!profileForm.phone) {
    ElMessage.warning('联系电话不能为空')
    return
  }

  if (profileForm.email && !profileForm.email.includes('@')) {
    ElMessage.warning('邮箱格式不正确')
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
    ElMessage.error(error.message || '保存个人资料失败')
  }
}

function startEditContact() {
  Object.assign(contactBackup, emergencyContact)
  contactEditMode.value = true
}

function cancelContact() {
  Object.assign(emergencyContact, contactBackup)
  contactEditMode.value = false
}

async function saveContact() {
  if (!emergencyContact.name || !emergencyContact.phone) {
    ElMessage.warning('请完善紧急联系人信息')
    return
  }

  try {
    await request(API.contact, {
      method: 'PUT',
      body: JSON.stringify(emergencyContact)
    })

    contactEditMode.value = false
    await loadEmergencyContact()
    ElMessage.success('紧急联系人已保存')
  } catch (error) {
    ElMessage.error(error.message || '保存紧急联系人失败')
  }
}

async function saveMessageSetting() {
  try {
    await request(API.messageSetting, {
      method: 'PUT',
      body: JSON.stringify(messageSetting)
    })

    ElMessage.success('消息提醒设置已更新')
  } catch (error) {
    ElMessage.error(error.message || '保存消息设置失败')
  }
}

async function changePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请完整填写密码信息')
    return
  }

  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于 6 位')
    return
  }

  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }

  try {
    await request(API.password, {
      method: 'PUT',
      body: JSON.stringify({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
    })

    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordVisible.value = false
    ElMessage.success('密码修改成功')
  } catch (error) {
    ElMessage.error(error.message || '密码修改失败')
  }
}

async function addDrone() {
  if (!newDroneForm.code || !newDroneForm.model || !newDroneForm.purpose) {
    ElMessage.warning('请完整填写无人机信息')
    return
  }

  try {
    await request(API.bindDrone, {
      method: 'POST',
      body: JSON.stringify({
        droneCode: newDroneForm.code,
        droneModel: newDroneForm.model,
        purpose: newDroneForm.purpose
      })
    })

    newDroneForm.code = ''
    newDroneForm.model = ''
    newDroneForm.purpose = ''
    addDroneVisible.value = false

    await Promise.all([loadDrones(), loadOverview()])
    ElMessage.success('无人机绑定成功')
  } catch (error) {
    ElMessage.error(error.message || '无人机绑定失败')
  }
}

async function removeDrone(row) {
  try {
    await ElMessageBox.confirm('确认解除该无人机绑定吗？', '解除绑定', {
      confirmButtonText: '确认解绑',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request(API.unbindDrone(row.id), {
      method: 'DELETE'
    })

    await Promise.all([loadDrones(), loadOverview()])
    ElMessage.success('已解除绑定')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '解除绑定失败')
    }
  }
}

function logout() {
  localStorage.removeItem('uav_token')
  localStorage.removeItem('uav_role')
  window.location.href = '/'
}

onMounted(() => {
  loadAllData()
})
</script>

<style scoped>
*,
*::before,
*::after {
  box-sizing: border-box;
}

.operator-page {
  height: 100vh;
  display: grid;
  grid-template-columns: 230px 1fr;
  background:
    radial-gradient(circle at 82% 6%, rgba(125, 211, 252, 0.2), transparent 34%),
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

.operator-main {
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
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(360px, 0.9fr);
  gap: 14px;
  flex: 1;
  min-height: 0;
  align-items: stretch;
}

.flat-section {
  width: 100%;
  min-width: 0;
  min-height: 0;
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.58);
  border: 1px solid rgba(14, 165, 233, 0.08);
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
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-self: stretch;
  align-self: stretch;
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

.plain-form {
  max-width: none;
}

.airspace-form {
  max-width: 760px;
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

.full-input {
  width: 100%;
}

.form-actions,
.header-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.small-actions {
  display: flex;
  gap: 8px;
}

.result-alert {
  margin-top: 18px;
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
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(420px, 0.9fr);
  gap: 16px;
  align-items: stretch;
}

.profile-panel {
  width: 100%;
  min-width: 0;
  min-height: 260px;
  padding: 20px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.54);
  border: 1px solid rgba(14, 165, 233, 0.08);
  display: flex;
  flex-direction: column;
  justify-self: stretch;
  align-self: stretch;
}

.profile-form {
  margin-top: 8px;
}

.security-list,
.message-setting-list {
  display: grid;
  gap: 12px;
}

.certificate-list {
  flex: 1;
  display: grid;
  gap: 12px;
  align-content: start;
}

.security-item,
.certificate-item,
.message-setting-list > div {
  min-height: 72px;
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(241, 248, 255, 0.82);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
}

.security-item strong,
.certificate-item strong,
.message-setting-list strong {
  color: #0f2f4a;
}

.security-item p,
.certificate-item p,
.message-setting-list p {
  margin: 5px 0 0;
  color: #68859a;
  font-size: 13px;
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
  .operator-page {
    grid-template-columns: 1fr;
    height: auto;
    min-height: 100vh;
    overflow: visible;
  }

  .side-nav {
    height: auto;
  }

  .operator-main {
    height: auto;
    min-height: 100vh;
  }

  .summary-row,
  .profile-stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-layout,
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .profile-header {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 768px) {
  .operator-main {
    padding: 16px;
  }

  .summary-row,
  .profile-stat-grid,
  .profile-layout {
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

  .form-actions,
  .header-actions {
    flex-direction: column;
    width: 100%;
  }

  .form-actions .el-button,
  .header-actions .el-button {
    width: 100%;
  }
}
</style>