<template>
  <el-dialog
      v-model="visible"
      title="全局配置"
      width="520px"
      :close-on-click-modal="false"
      append-to-body
      class="global-info-dialog"
  >
    <div class="dialog-content" v-if="info">
      <div class="form-group">
        <label>UID:</label>
        <span>{{ info.uid }}</span>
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
@use '@scss/auto-plan-dark-glass.scss' as glass;

@include glass.popup('.global-info-dialog');
</style>