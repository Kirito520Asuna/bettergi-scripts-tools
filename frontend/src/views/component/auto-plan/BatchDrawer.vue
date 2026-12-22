<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      append-to-body
      class="batch-drawer"
  >
    <template #header>
      <div class="drawer-title">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor"
             stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3"/>
          <path d="M1 14h6M9 8h6M17 16h6"/>
        </svg>
        <span>批量配置</span>
      </div>
    </template>
    <div class="drawer-content">
      <div class="batch-card">
        <div class="card-header">
          <label class="result-key">通用配置</label>
        </div>
        <div class="batch-item">
          <div class="form-group switch">
            <el-tooltip
                :content="'是否启用计划'"
                placement="top"
            >
              <el-switch
                  class="switch-common"
                  v-model="batch.common.enable"
                  active-text="启用计划"
                  inactive-text="忽略计划"
                  inline-prompt
              />
            </el-tooltip>
          </div>
        </div>
        <div class="batch-item">
          <div class="form-group switch">
            <el-tooltip
                :content="'是否批量修改选中配置的执行日'"
                placement="top"
            >
              <el-switch
                  class="switch-common"
                  v-model="batch.common.specifyDays"
                  active-text="启用指定执行日"
                  inactive-text="忽略指定执行日"
                  inline-prompt
              />
            </el-tooltip>
          </div>
        </div>
        <div class="batch-item" v-if="batch.common.specifyDays">
          <label>执行日：</label>
          <div
              class="days-display"
              :class="{ 'has-selection': batch.common.days?.length > 0 }"
              @click="emit('open-days')"
          >
            <span v-if="!batch.common.days?.length">每天执行（点击指定执行日期）</span>
            <span v-else>{{ batch.common.dayName || '已选择 ' + batch.common.days.length + ' 天' }}</span>
          </div>
        </div>
      </div>
      <div class="batch-card">
        <div class="card-header">
          <label class="result-key">秘境配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoDomain.partyName"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
      </div>

      <div class="batch-card">
        <div class="card-header">
          <label class="result-key">地脉配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoLeyLineOutcrop.team"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
        <div class="batch-item">
          <label>好感队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoLeyLineOutcrop.friendshipTeam"
                 placeholder="队伍1"/>
        </div>
      </div>
      <div class="batch-card">
        <div class="card-header">
          <label class="result-key">幽境配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoStygianOnslaught.fightTeamName"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
        <div class="batch-item">
          <label>指定刷取战场（可选）：</label>
          <select v-model="batch.autoStygianOnslaught.bossNum">
            <option :value="undefined">请选择</option>
            <option
                v-for="type in [{key:'战场一',value:1},{key:'战场二',value:2},{key:'战场三',value:3}] "
                :key="type.key"
                :value="type.value"
            >
              {{ type.key }}
            </option>
          </select>
        </div>
      </div>
      <div class="batch-card">
        <div class="card-header">
          <label class="result-key">BOSS配置</label>
        </div>
        <div class="batch-item">
          <label>Boss 名称（可选）：</label>
          <el-select
              v-model="batch.autoBoss.bossName"
              class="boss-select"
              placeholder="请选择或输入 Boss"
              allow-create
              filterable
              clearable
          >
            <el-option
                v-for="boss in bossList"
                :key="boss.name"
                :label="boss?.country ? '[' + boss.country + ']--' + boss.name : boss.name"
                :value="boss.name"
            />
          </el-select>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoBoss.teamName"
                 placeholder="切换到的队伍名称"/>
        </div>
        <div class="batch-item">
          <div class="form-group switch">
            <el-tooltip
                :content="'指定讨伐次数,关闭后刷至原粹树脂耗尽；未切换过则不修改'"
                placement="top"
            >
              <el-switch
                  class="switch-common"
                  v-model="batch.autoBoss.specifyRunCount"
                  active-text="启用指定讨伐次数"
                  inactive-text="忽略指定讨伐次数"
                  inline-prompt
              />
            </el-tooltip>
          </div>
        </div>
        <div class="batch-item" v-if="batch.autoBoss.specifyRunCount === true">
          <label>讨伐次数（可选）：</label>
          <input class="limited-input count-input" type="number" min="1" max="99"
                 v-model.number="batch.autoBoss.runCount" placeholder="1-99"/>
        </div>
      </div>
    </div>

    <!-- 可选：底部操作 -->
    <template #footer>
      <div class="drawer-footer">
        <el-button type="primary" class="drawer-submit-btn" @click="emit('submit')">
          <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor"
               stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 20h9"/>
            <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>
          </svg>
          批量修改
        </el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup>
defineProps({
  /** 批量修改表单数据（reactive 对象，直接修改字段） */
  batch: {type: Object, required: true},
  /** Boss 列表：供 Boss 名称下拉选择 */
  bossList: {type: Array, default: () => []},
})
const emit = defineEmits(['submit', 'open-days'])
const visible = defineModel({type: Boolean, default: false})
</script>

<style scoped lang="scss">
/* 隐藏所有滚动条，但保持可滚动功能 */
* {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}

*::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}

/* 抽屉标题：渐变文字 + 发光图标 */
.drawer-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 1.05rem;
  font-weight: 700;
  letter-spacing: 0.5px;

  svg {
    color: #22d3ee;
    filter: drop-shadow(0 0 6px rgba(34, 211, 238, 0.6));
  }

  span {
    background: linear-gradient(90deg, #22d3ee, #818cf8 55%, #e879f9);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }
}

.drawer-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 4px 20px 24px;
  height: 100%;
  overflow-y: auto;
}

.batch-card {
  flex-shrink: 0;
  overflow: hidden;
}

/* 卡片头：青→蓝→紫渐变带 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(120deg, #06b6d4, #3b82f6 52%, #a21caf);
}

.batch-item {
  padding: 12px 16px;

  & + .batch-item {
    padding-top: 0;
  }

  label {
    display: block;
    margin-bottom: 8px;
    font-weight: 500;
  }

  .limited-input {
    width: 20%;
    padding: 10px 12px;
    border-radius: 10px;
    transition: border-color 0.2s ease, box-shadow 0.2s ease;

    &:focus {
      outline: none;
      border-color: #38bdf8;
      box-shadow: 0 0 0 2px rgba(56, 189, 248, 0.25);
    }
  }

  .count-input {
    width: 120px;
  }

  select {
    width: 25%;
    padding: 10px 12px;
    border-radius: 10px;
    cursor: pointer;
    color-scheme: dark;
    transition: border-color 0.2s ease, box-shadow 0.2s ease;

    &:focus {
      outline: none;
      border-color: #38bdf8;
      box-shadow: 0 0 0 2px rgba(56, 189, 248, 0.25);
    }

    &:hover {
      border-color: #38bdf8;
    }
  }
}

/* Boss 名称下拉：与输入框同宽比例 */
.boss-select {
  width: 40%;
}

/* 执行日展示盒：暗玻璃点击盒，选中青色高亮 */
.days-display {
  width: 40%;
  min-height: 40px;
  padding: 10px 12px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  background: rgba(0, 0, 0, 0.35);
  color: #e5e7eb;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    border-color: #38bdf8;
    box-shadow: 0 0 0 2px rgba(56, 189, 248, 0.25);
  }

  &.has-selection {
    color: #7dd3fc;
    font-weight: 500;
  }
}

/* 表单项通用样式 */
.form-group {
  margin-bottom: 8px;

  &.switch {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 0;
  }

  label {
    font-size: 0.9rem;
  }

  select,
  input {
    width: 60%;
    padding: 8px 10px;
    border-radius: 8px;
    font-size: 1rem;
    transition: border-color 0.2s ease, box-shadow 0.2s ease;
  }

  input {
    width: 40% !important;
  }

  select:focus,
  input:focus {
    outline: none;
    border-color: #38bdf8;
    box-shadow: 0 0 0 2px rgba(56, 189, 248, 0.25);
  }
}

.limited-input {
  /* 禁止超出框限制*/
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.switch-common {
  --el-switch-on-color: #04f8e1;
  --el-switch-off-color: #787878;
}

/* 讓 switch 看起來更精緻（可選） */
:deep(.el-switch__core) {
  border-color: rgba(96, 165, 250, 0.5) !important;
}

:deep(.el-switch.is-checked .el-switch__core) {
  border-color: #60a5fa !important;
  background-color: #3b82f6 !important;
}

/* 底部提交：蓝渐变胶囊，醒目 */
.drawer-footer {
  display: flex;
  justify-content: flex-end;
  padding: 0 8px 8px;
}

.drawer-submit-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: auto;
  border: none;
  border-radius: 999px;
  padding: 10px 28px;
  font-size: 0.95rem;
  font-weight: 600;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4);
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-1px);
    background: linear-gradient(135deg, #60a5fa, #3b82f6);
    box-shadow: 0 6px 18px rgba(37, 99, 235, 0.55);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .drawer-content {
    padding: 4px 12px 16px;
    gap: 14px;
  }

  .card-header {
    padding: 10px 12px;
  }

  .batch-item {
    padding: 10px 12px;

    .limited-input,
    select {
      width: 100%;
      padding: 8px 10px;
      font-size: 0.9rem;
    }
  }

  .boss-select {
    width: 100%;
  }

  .days-display {
    width: 100%;
    padding: 8px 10px;
    font-size: 0.9rem;
  }

  .form-group {
    select,
    input {
      width: 60%;
      padding: 7px;
      font-size: 0.9rem;
    }

    input {
      width: 40% !important;
    }
  }
}

@media (max-width: 480px) {
  .batch-item {
    .limited-input,
    select {
      padding: 7px 9px;
      font-size: 0.85rem;
    }
  }

  .drawer-submit-btn {
    padding: 9px 22px;
  }
}
</style>