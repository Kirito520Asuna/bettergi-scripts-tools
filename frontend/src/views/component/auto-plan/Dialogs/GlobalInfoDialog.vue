<template>
  <el-dialog
      v-model="visible"
      title="全局配置"
      width="520px"
      :close-on-click-modal="false"
      append-to-body
      class="global-info-dialog config-edit-sub-dialog"
  >
    <div class="dialog-content" v-if="info">
      <div class="form-group">
        <label>UID:</label>
        <span class="uid-value">{{ info.uid }}</span>
      </div>
      <div class="form-group switch">
        <el-tooltip content="启用培养计划" placement="top">
          <el-switch
              class="switch-common"
              v-model="info.cultivate"
              active-text="启用培养计划"
              inactive-text="关闭培养计划"
              inline-prompt
          />
        </el-tooltip>
      </div>
    </div>
    <template #footer>
    <span class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="emit('confirm')">
        确定
      </el-button>
    </span>
    </template>
  </el-dialog>
</template>

<script setup>
defineProps({
  /** UID 全局信息（reactive 对象，直接修改 cultivate 字段） */
  info: {type: Object, default: null},
})
const emit = defineEmits(['confirm'])
const visible = defineModel({type: Boolean, default: false})
</script>

<style scoped lang="scss">
@use "@scss/auto-plan/section-theme" as *;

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
}

@include auto-plan-section-form;
@include auto-plan-switch;

.form-group {
  margin-bottom: 12px;

  &.switch {
    margin-top: 4px;
    margin-bottom: 4px;
  }
}

.uid-value {
  @include auto-plan-value-box;
  font-family: 'Consolas', 'Monaco', monospace;
  font-weight: 600;
  cursor: default;

  &:hover {
    border-color: #cbd5e1;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  }
}

.dialog-footer {
  display: inline-flex;
  gap: 10px;
}

@media (max-width: 768px) {
  .form-group {
    margin-bottom: 8px;

    label {
      font-size: 0.76rem;
    }
  }
}

@media (max-width: 480px) {
  .form-group {
    margin-bottom: 6px;

    label {
      font-size: 0.74rem;
    }
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

.el-dialog.global-info-dialog {
  @include config-edit-shell;
}

@media (max-width: 768px) {
  .el-dialog.global-info-dialog {
    width: 90% !important;
  }
}

@media (max-width: 480px) {
  .el-dialog.global-info-dialog {
    width: 95% !important;
  }
}
</style>