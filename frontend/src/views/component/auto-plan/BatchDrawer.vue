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
      <span style="font-weight: bold; color: #409eff;">批量配置</span>
    </template>
    <div class="drawer-content">
      <div class="batch-card" style="margin-top: 24px;">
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
      </div>
      <div class="batch-card" style="margin-top: 24px;">
        <div class="card-header">
          <label class="result-key">秘境配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoDomain.partyName"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
      </div>

      <div class="batch-card" style="margin-top: 24px;">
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
      <div class="batch-card" style="margin-top: 24px;">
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
    </div>

    <!-- 可选：底部操作 -->
    <template #footer>
      <div style="text-align: right;">
        <el-button @click="emit('submit')">📝批量修改</el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup>
defineProps({
  /** 批量修改表单数据（reactive 对象，直接修改字段） */
  batch: {type: Object, required: true},
})
const emit = defineEmits(['submit'])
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

/* 抽屉自定义样式 */
.batch-drawer {
  min-width: 60% !important;
}

.drawer-content {
  padding: 0 16px 24px;
  height: 100%;
  overflow-y: auto;
  backdrop-filter: blur(6px);
}

.batch-card {
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  background: #e8e8e8;
  backdrop-filter: blur(10px); /* 毛玻璃效果 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #29cbc5, #cf12e3);
  border-bottom: 1px solid #e9ecef;
}

.result-key {
  background-color: #ffffff;
  color: #000000;
  padding: 10px 15px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  display: inline-block;
  font-weight: bold;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

.result-key {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
  color: #303133;
}

.batch-item {
  margin-bottom: 4px;
  padding: 16px;
  border-radius: 8px;
  transition: all 0.3s ease;

  label {
    font-weight: 500;
    color: #495057;
    margin-bottom: 8px;
    display: block;
  }

  .limited-input {
    width: 20%;
    padding: 10px 12px;
    border: 1px solid #ced4da;
    border-radius: 4px;
    transition: border-color 0.3s ease;

    &:focus {
      outline: none;
      border-color: #409eff;
      box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
    }
  }

  select {
    width: 25%;
    padding: 10px 12px;
    border: 1px solid #ced4da;
    border-radius: 4px;
    background-color: #fff;
    transition: border-color 0.3s ease;
    cursor: pointer;

    &:focus {
      outline: none;
      border-color: #409eff;
      box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
    }

    &:hover {
      border-color: #409eff;
    }
  }
}

/* 表单项通用样式 */
.form-group {
  margin-bottom: 8px;

  &.switch {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  label {
    font-size: 0.9rem;
    color: #606266;
  }

  select,
  input {
    align-items: center;
    width: 60%;
    padding: 8px;
    border: 1px solid #dcdfe6;
    border-radius: 6px;
    font-size: 1rem;
    transition: border-color 0.3s ease;
  }

  input {
    width: 40% !important;
  }

  select:focus,
  input:focus {
    border-color: #409eff;
    outline: none;
    box-shadow: 0 0 5px rgba(64, 158, 255, 0.5);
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

.el-button.is-disabled {
  background-color: #e0e0e0;
  color: #999;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .batch-drawer {
    min-width: 90% !important;
  }

  .batch-card {
    border-radius: 8px;
  }

  .card-header {
    padding: 10px 12px;
  }

  .result-key {
    padding: 8px 12px;
    font-size: 0.9rem;
  }

  .result-key {
    font-size: 1rem;
  }

  .form-group {
    margin-bottom: 6px;

    label {
      font-size: 0.85rem;
    }

    select,
    input {
      width: 60%;
      padding: 7px;
      font-size: 0.9rem;
      border-radius: 5px;
    }

    input {
      width: 40% !important;
    }
  }

  .batch-item {
    padding: 12px;
    margin-bottom: 3px;
    border-radius: 7px;

    label {
      font-size: 0.9rem;
      margin-bottom: 6px;
    }

    .limited-input,
    select {
      width: 100%;
      padding: 8px 10px;
      font-size: 0.9rem;
      border-radius: 5px;
    }
  }
}

@media (max-width: 480px) {
  .batch-drawer {
    min-width: 95% !important;
  }

  .batch-card {
    border-radius: 6px;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.05);
  }

  .card-header {
    padding: 8px 10px;
  }

  .result-key {
    padding: 7px 10px;
    font-size: 0.85rem;
    border-radius: 6px;
  }

  .result-key {
    font-size: 0.95rem;
  }

  .form-group {
    margin-bottom: 5px;

    label {
      font-size: 0.8rem;
    }

    select,
    input {
      width: 60%;
      padding: 6px;
      font-size: 0.85rem;
      border-radius: 4px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
    }

    input {
      width: 40% !important;
    }

    select:focus,
    input:focus {
      box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
    }
  }

  .batch-item {
    padding: 10px;
    margin-bottom: 2px;
    border-radius: 6px;

    label {
      font-size: 0.85rem;
      margin-bottom: 5px;
    }

    .limited-input,
    select {
      padding: 7px 9px;
      font-size: 0.85rem;
      border-radius: 4px;

      &:focus {
        box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
      }
    }

    select:hover {
      border-color: #409eff;
    }
  }
}
</style>

<style lang="scss">
@use '@scss/auto-plan-dark-glass.scss' as glass;

@include glass.popup('.batch-drawer', true);
</style>