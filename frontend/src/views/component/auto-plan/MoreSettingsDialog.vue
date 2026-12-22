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
        <div class="form-group" style="margin-bottom: 24px;">
          <label style="display: block; margin-bottom: 8px; font-weight: 600;">战斗超时时间（秒）：</label>
          <input
              class="limited-input"
              v-model.number="config.autoLeyLineOutcrop.timeout"
              type="number"
              min="0"
              default="120"
              placeholder="0 = 不限制"
              style="width: 100%; max-width: 300px;"
          />
        </div>

        <div style="margin-bottom: 12px; font-weight: 600; color: #606266;">
          功能选项：
        </div>

        <div class="checkbox-grid">
          <div class="checkbox-grid-item">
            <el-checkbox v-model="config.autoLeyLineOutcrop.useFragileResin">
              使用脆弱树脂
            </el-checkbox>
          </div>
          <div class="checkbox-grid-item">
            <el-checkbox v-model="config.autoLeyLineOutcrop.useTransientResin">
              使用须臾树脂
            </el-checkbox>
          </div>
          <div class="checkbox-grid-item">
            <el-checkbox v-model="config.autoLeyLineOutcrop.isGoToSynthesizer">
              合成浓缩树脂
            </el-checkbox>
          </div>
        </div>
      </template>

      <!-- Boss 高级选项 -->
      <template v-else-if="config.runType === runTypes[3]">
        <div class="form-group" style="margin-bottom: 16px;">
          <label style="display: block; margin-bottom: 4px; font-weight: 600;">战斗策略名称：</label>
          <input
              class="limited-input"
              v-model="config.autoBoss.strategyName"
              placeholder="UI 选择的策略名称"
          />
        </div>

        <div class="form-group" style="margin-bottom: 16px;">
          <label style="display: block; margin-bottom: 4px; font-weight: 600;">自动战斗脚本路径（可选）：</label>
          <input
              class="limited-input"
              v-model="config.autoBoss.combatStrategyPath"
              placeholder="直接指定路径以覆盖 UI 选择"
          />
        </div>

        <div class="form-group" style="margin-bottom: 16px;">
          <label style="display: block; margin-bottom: 4px; font-weight: 600;">复活重试次数：</label>
          <el-input-number
              v-model="config.autoBoss.reviveRetryCount"
              :default-value="3"
              :min="0"
              :max="10"
              style="width: 120px"
          />
          <span style="color: #f56c6c; margin-left: 8px;">
      角色死亡后回神像恢复并重试
    </span>
        </div>

        <div class="form-group" style="margin-bottom: 16px;">
          <label style="display: block; margin-bottom: 4px; font-weight: 600;">战斗超时(秒)：</label>
          <el-input-number
              v-model="config.autoBoss.timeout"
              :default-value="240"
              :min="0"
              style="width: 120px"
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
          <div class="form-group" style="margin-bottom: 16px;">
            <label style="display: block; margin-bottom: 4px; font-weight: 600;">树脂补充选项：</label>
            <div style="display: flex; gap: 16px;">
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

      <div class="dialog-actions" style="margin-top: 28px; text-align: right;">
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
}

@media (max-width: 480px) {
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
}
</style>

<style lang="scss">
@use "@scss/config-edit-light.scss" as *;

/* 浅色外壳：全局暗色已按 config-edit-sub-dialog 标记排除（global-popup） */
.el-dialog.more-settings-dialog {
  @include config-edit-shell;
}

/* 弹窗响应宽度 */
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