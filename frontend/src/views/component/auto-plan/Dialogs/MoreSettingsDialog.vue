<template>
  <el-dialog
      v-model="visible"
      :title="config.runType === runTypes[1] ? '地脉高级配置' : config.runType === runTypes[3] ? 'Boss高级配置' : '高级配置'"
      width="480px"
      :close-on-click-modal="false"
      append-to-body
      class="more-settings-dialog config-edit-sub-dialog"
  >
    <div class="dialog-content">
      <!-- 地脉高级选项 -->
      <template v-if="config.runType === runTypes[1]">
        <div class="form-group form-group-lg">
          <label>战斗超时时间（秒）：</label>
          <input
              class="limited-input"
              v-model.number="config.autoLeyLineOutcrop.timeout"
              type="number"
              min="0"
              default="120"
              placeholder="0 = 不限制"
          />
        </div>
        <div class="section-title">功能选项：</div>
        <div class="checkbox-grid">
          <div class="checkbox-list">
            <label class="checkbox-item">
              <el-checkbox v-model="config.autoLeyLineOutcrop.useFragileResin">
                使用脆弱树脂
              </el-checkbox>
            </label>

            <label class="checkbox-item">
              <el-checkbox v-model="config.autoLeyLineOutcrop.useTransientResin">
                使用须臾树脂
              </el-checkbox>
            </label>

            <label class="checkbox-item">
              <el-checkbox v-model="config.autoLeyLineOutcrop.isGoToSynthesizer">
                合成浓缩树脂
              </el-checkbox>
            </label>
          </div>
        </div>

      </template>
      <!-- Boss 高级选项 -->
      <template v-else-if="config.runType === runTypes[3]">
        <div class="form-group form-group-md">
          <label>战斗策略名称：</label>
          <input
              class="limited-input"
              v-model="config.autoBoss.strategyName"
              placeholder="UI 选择的策略名称"
          />
        </div>
        <div class="form-group form-group-md">
          <label>自动战斗脚本路径（可选）：</label>
          <input
              class="limited-input"
              v-model="config.autoBoss.combatStrategyPath"
              placeholder="直接指定路径以覆盖 UI 选择"
          />
        </div>
        <div class="form-group form-group-md">
          <label>复活重试次数：</label>
          <el-input-number
              v-model="config.autoBoss.reviveRetryCount"
              :default-value="3"
              :min="0"
              :max="10"
          />
          <span class="tip-text">角色死亡后回神像恢复并重试</span>
        </div>
        <div class="form-group form-group-md">
          <label>战斗超时(秒)：</label>
          <el-input-number
              v-model="config.autoBoss.timeout"
              :default-value="240"
              :min="0"
          />
        </div>
        <div class="form-group switch">
          <el-tooltip
              :content="'每轮后返回神像'"
              placement="top"
          >
            <el-switch
                class="switch-common"
                v-model="config.autoBoss.returnToStatueAfterEachRound"
                active-text="启用每轮后返回神像"
                inactive-text="忽略每轮后返回神像"
                inline-prompt
            />
          </el-tooltip>
          <el-tooltip
              :content="'奖励名称识别'"
              placement="top"
          >
            <el-switch
                class="switch-common"
                v-model="config.autoBoss.rewardRecognitionEnabled"
                active-text="启用奖励名称识别"
                inactive-text="忽略奖励名称识别"
                inline-prompt
            />
          </el-tooltip>
        </div>
        <!-- 树脂补充选项（仅在指定讨伐次数模式下显示） -->
        <template v-if="config.autoBoss.specifyRunCount">
          <div class="form-group form-group-md">
            <label>树脂补充选项：</label>
            <div class="checkbox-row">
              <el-checkbox v-model="config.autoBoss.useTransientResin">
                允许使用须臾树脂
              </el-checkbox>
              <el-checkbox v-model="config.autoBoss.useFragileResin">
                允许使用脆弱树脂
              </el-checkbox>
            </div>
          </div>
        </template>
      </template>
      <div class="dialog-actions">
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </div>
  </el-dialog>
</template>
<script setup>
defineProps({
  /** 当前操作的计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
})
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

.dialog-content {
  padding: 2px 0;

  .section-title {
    margin: 8px 0 4px;
    color: #1d4ed8;
    font-size: 0.78rem;
    font-weight: 700;
  }

  .tip-text {
    margin-left: 8px;
    color: #b45309;
    font-size: 0.74rem;
    font-weight: 600;
  }

  .checkbox-grid {
    padding: 8px 12px 10px;
    border: 1px solid #cbd5e1;
    border-radius: 8px;
    background: rgba(248, 250, 252, 0.75);
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  }

  .checkbox-list {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
    width: 100%;
    margin-top: 4px;
  }

  .checkbox-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0;

    :deep(.el-checkbox) {
      margin-right: 0;
      height: auto;
      --el-checkbox-text-color: #1e293b;
      --el-checkbox-checked-text-color: #1d4ed8;
    }

    :deep(.el-checkbox__label) {
      color: inherit;
      font-size: 0.82rem;
    }

    :deep(.el-checkbox__inner) {
      border-color: #94a3b8;
    }
  }

  .checkbox-row {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;

    :deep(.el-checkbox) {
      margin-right: 0;
      height: auto;
      --el-checkbox-text-color: #1e293b;
      --el-checkbox-checked-text-color: #1d4ed8;
    }

    :deep(.el-checkbox__label) {
      color: inherit;
      font-size: 0.82rem;
    }

    :deep(.el-checkbox__inner) {
      border-color: #94a3b8;
    }
  }

  .dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 18px;
    padding-top: 12px;
    border-top: 1px solid rgba(255, 255, 255, 0.55);

    :deep(.el-button) {
      height: auto;
      min-height: 30px;
      margin-left: 0;
      padding: 7px 16px;
      border: 1px solid #cbd5e1;
      border-radius: 7px;
      background: #f8fafc;
      color: #475569;
      font-size: 0.82rem;
      font-weight: 700;
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
      transition: all 0.22s ease;

      &:hover,
      &:focus {
        border-color: #409eff;
        background: #ffffff;
        color: #1d4ed8;
        transform: translateY(-1px);
      }
    }
  }
}

@include common-form-group;
@include common-switch;

.form-group {
  select,
  input {
    max-width: 320px;
  }
}

.limited-input {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 响应式 */
@media (max-width: 768px) {
  .form-group {
    margin-bottom: 4px;

    &.form-group-lg {
      margin-bottom: 12px;
    }

    &.form-group-md {
      margin-bottom: 8px;
    }

    label {
      font-size: 0.76rem;
    }

    select,
    input {
      padding: 3px 7px;
      font-size: 0.8rem;
    }
  }

  .checkbox-list {
    flex-wrap: wrap;
    justify-content: flex-start;
  }

  .checkbox-item {
    flex: 0 0 auto;
    justify-content: flex-start;
  }
}

@media (max-width: 480px) {
  .form-group {
    margin-bottom: 3px;

    &.form-group-lg {
      margin-bottom: 10px;
    }

    &.form-group-md {
      margin-bottom: 7px;
    }

    label {
      font-size: 0.74rem;
    }

    select,
    input {
      padding: 3px 6px;
      font-size: 0.78rem;
    }
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light.scss" as *;
.el-dialog.more-settings-dialog {
  @include config-edit-shell;
}
@media (max-width: 768px) {
  .el-dialog.more-settings-dialog {
    width: 90% !important;
  }
}
@media (max-width: 480px) {
  .el-dialog.more-settings-dialog {
    width: 95% !important;
  }
}
</style>