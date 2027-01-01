<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      append-to-body
      class="batch-drawer auto-plan-drawer"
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
              popper-class="config-edit-popper"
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
@use "@scss/auto-plan/section-theme" as *;
@use '@scss/common/common-theme' as *;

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

/* 抽屉标题：浅色青绿底上的蓝色标签 */
.drawer-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #1d4ed8;
  font-size: 1rem;
  font-weight: 700;
  letter-spacing: 0.5px;

  svg {
    color: #1d4ed8;
  }

  span {
    color: #1d4ed8;
  }
}

.drawer-content {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 6px 20px 20px;
  overflow-y: auto;
}

.batch-card {
  flex-shrink: 0;
  overflow: hidden;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  background: rgba(248, 250, 252, 0.82);
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 1px 6px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-bottom: 1px solid #cbd5e1;
  background: rgba(255, 255, 255, 0.52);
}

.result-key {
  padding: 2px 10px;
  border: 1px solid #bfdbfe;
  border-radius: 999px;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 0.78rem;
  font-weight: 700;
  line-height: 1.5;
}

.batch-item {
  padding: 8px 12px;

  & + .batch-item {
    padding-top: 0;
  }

  & > label {
    display: block;
    margin-bottom: 4px;
    color: #1d4ed8;
    font-size: 0.78rem;
    font-weight: 700;
    line-height: 1.2;
  }

  .limited-input {
    width: 100%;
    max-width: 360px;
    padding: 4px 8px;
    border: 1px solid #cbd5e1;
    border-radius: 5px;
    background: #f8fafc;
    color: #1e293b;
    font-size: 0.82rem;
    line-height: 1.5;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
    transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

    &::placeholder {
      color: #94a3b8;
    }

    &:hover {
      background: #ffffff;
    }

    &:focus {
      outline: none;
      background: #ffffff;
      border-color: #409eff;
      box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 0 4px rgba(64, 158, 255, 0.4);
    }
  }

  .count-input {
    width: 120px;
    max-width: 120px;
  }

  select {
    width: 100%;
    max-width: 360px;
    padding: 4px 8px;
    border: 1px solid #cbd5e1;
    border-radius: 5px;
    background: #f8fafc;
    color: #1e293b;
    font-size: 0.82rem;
    line-height: 1.5;
    color-scheme: light;
    cursor: pointer;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
    transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

    &:hover {
      background: #ffffff;
    }

    &:focus {
      outline: none;
      background: #ffffff;
      border-color: #409eff;
      box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 0 4px rgba(64, 158, 255, 0.4);
    }
  }
}

/* Boss 名称下拉：与输入框同宽比例 */
.boss-select {
  width: 100%;
  max-width: 420px;
}

/* 执行日展示盒：与只读值盒同款的浅色点击盒，选中蓝色高亮 */
.days-display {
  width: 100%;
  max-width: 420px;
  min-height: 28px;
  padding: 4px 8px;
  border: 1px solid #cbd5e1;
  border-radius: 5px;
  background: #f8fafc;
  color: #64748b;
  font-size: 0.82rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    border-color: #409eff;
    background: #ffffff;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 0 4px rgba(64, 158, 255, 0.35);
  }

  &.has-selection {
    border-color: #93c5fd;
    background: #eff6ff;
    color: #1d4ed8;
    font-weight: 600;
  }
}

/* 表单项通用样式 */
.form-group {
  margin-bottom: 0;

  &.switch {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 0;
  }

  label {
    font-size: 0.78rem;
  }
}

@include common-switch;

.limited-input {
  /* 禁止超出框限制*/
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
}

.drawer-submit-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 118px;

  svg {
    flex-shrink: 0;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .drawer-content {
    padding: 4px 12px 16px;
    gap: 12px;
  }

  .card-header {
    padding: 7px 10px;
  }

  .batch-item {
    padding: 8px 10px;

    & + .batch-item {
      padding-top: 0;
    }

    .limited-input,
    select,
    .days-display,
    .boss-select {
      max-width: 100%;
    }
  }
}

@media (max-width: 480px) {
  .drawer-content {
    padding: 4px 10px 12px;
  }

  .batch-item {
    padding: 7px 9px;

    & + .batch-item {
      padding-top: 0;
    }

    & > label {
      font-size: 0.74rem;
    }

    .limited-input,
    select,
    .days-display {
      padding: 3px 7px;
      font-size: 0.78rem;
    }
  }
}
</style>

<style lang="scss">
@use "../../../../assets/style/scss/auto-plan/drawer-theme" as *;

/* 浅色抽屉外壳：全局暗色已按 auto-plan-drawer 标记排除（global-popup） */
.el-drawer.batch-drawer.auto-plan-drawer {
  @include auto-plan-drawer-shell;
}
</style>
