<template>
  <div class="create-plan-page">
    <el-card class="plan-card">
      <template #header>
        <div class="card-header">
          <div>
            <span class="header-title">新建飞行计划</span>
            <p class="header-subtitle">按步骤填写关键信息，快速生成一份完整的任务计划。</p>
          </div>
          <div class="header-tip">建议先确认飞行区域和时间区间，再补充任务说明。</div>
        </div>
      </template>

      <div class="plan-layout">
        <section class="plan-panel plan-panel-primary">
          <div class="panel-title">
            <span>基础信息</span>
            <p>填写计划名称、类型、区域与执行时间。</p>
          </div>

          <el-form :model="planForm" label-position="top" class="plan-form">
            <div class="form-grid">
              <el-form-item label="计划名称">
                <el-input v-model="planForm.name" placeholder="请输入计划名称" />
              </el-form-item>
              <el-form-item label="任务类型">
                <el-select v-model="planForm.type" placeholder="请选择任务类型" style="width: 100%">
                  <el-option label="电力巡检" value="电力巡检" />
                  <el-option label="航拍测绘" value="航拍测绘" />
                  <el-option label="物流配送" value="物流配送" />
                  <el-option label="农业植保" value="农业植保" />
                </el-select>
              </el-form-item>
              <el-form-item label="飞行区域">
                <el-input v-model="planForm.area" placeholder="请输入飞行区域" />
              </el-form-item>
              <el-form-item label="计划时间">
                <el-date-picker
                  v-model="planForm.time"
                  type="datetimerange"
                  range-separator="至"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  style="width: 100%"
                />
              </el-form-item>
            </div>

            <el-form-item label="任务描述">
              <el-input
                v-model="planForm.description"
                type="textarea"
                :rows="5"
                maxlength="500"
                show-word-limit
                placeholder="请输入任务描述，例如任务目标、注意事项和执行要求"
              />
            </el-form-item>

            <el-form-item class="action-row">
              <el-button type="primary" size="large" @click="$emit('submit')">提交计划</el-button>
              <el-button size="large" @click="$emit('save-draft')">保存草稿</el-button>
            </el-form-item>
          </el-form>
        </section>

        <aside class="plan-panel plan-panel-side">
          <div class="panel-title">
            <span>填写提示</span>
            <p>让计划更完整，也更容易通过审批。</p>
          </div>
          <ul class="tips-list">
            <li>计划时间使用起止范围，确保飞行窗口更清晰。</li>
            <li>飞行区域尽量精确到区县或具体地标。</li>
            <li>任务描述里补充高度、航线或特殊限制更实用。</li>
          </ul>
        </aside>
      </div>
    </el-card>
  </div>
</template>

<script setup>
defineProps({
  planForm: {
    type: Object,
    default: () => ({})
  }
})

defineEmits(['submit', 'save-draft'])
</script>

<style scoped>
.create-plan-page {
  max-width: 1120px;
  margin: 0 auto;
}

.plan-card {
  border: none;
  border-radius: 24px;
  background:
    radial-gradient(circle at top left, rgba(102, 126, 234, 0.08), transparent 28%),
    radial-gradient(circle at top right, rgba(79, 172, 254, 0.08), transparent 26%),
    linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.08);
}

.plan-card :deep(.el-card__header) {
  padding: 24px 28px 0;
  border-bottom: none;
}

.plan-card :deep(.el-card__body) {
  padding: 24px 28px 28px;
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.header-title {
  display: block;
  font-size: 22px;
  line-height: 1.2;
  font-weight: 800;
  color: #0f172a;
}

.header-subtitle {
  margin: 8px 0 0;
  color: #64748b;
  font-size: 14px;
  line-height: 1.7;
}

.header-tip {
  padding: 12px 16px;
  border-radius: 16px;
  background: rgba(59, 130, 246, 0.08);
  color: #1d4ed8;
  font-size: 13px;
  line-height: 1.6;
  white-space: nowrap;
}

.plan-form {
  margin-top: 0;
}

.plan-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(280px, 0.9fr);
  gap: 20px;
}

.plan-panel {
  border-radius: 20px;
  padding: 22px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.16);
}

.plan-panel-side {
  background: linear-gradient(180deg, rgba(239, 246, 255, 0.95) 0%, rgba(248, 251, 255, 0.95) 100%);
}

.panel-title {
  margin-bottom: 18px;
}

.panel-title span {
  display: block;
  color: #0f172a;
  font-size: 16px;
  font-weight: 800;
}

.panel-title p {
  margin: 6px 0 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 4px 16px;
}

.form-grid :deep(.el-form-item) {
  margin-bottom: 18px;
}

.action-row {
  margin-top: 8px;
}

.tips-list {
  margin: 0;
  padding-left: 18px;
  color: #334155;
  line-height: 1.9;
}

.tips-list li + li {
  margin-top: 10px;
}

@media (max-width: 1080px) {
  .plan-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .plan-card :deep(.el-card__header),
  .plan-card :deep(.el-card__body) {
    padding-left: 18px;
    padding-right: 18px;
  }

  .card-header {
    flex-direction: column;
  }

  .header-tip {
    white-space: normal;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .plan-panel {
    padding: 18px;
  }
}
</style>
