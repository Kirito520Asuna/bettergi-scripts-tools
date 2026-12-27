<template>
  <el-dialog
      v-model="visible"
      title="选择执行日期"
      width="480px"
      :close-on-click-modal="false"
      append-to-body
      class="days-dialog config-edit-sub-dialog"
  >
    <div class="dialog-content">
      <div class="checkbox-group">
        <label v-for="(dayName, idx) in weekDays" :key="idx" class="checkbox-label">
          <el-checkbox :label="idx" v-model="config.days">
            {{ dayName }}
          </el-checkbox>
        </label>
      </div>

      <div class="dialog-actions">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="emit('confirm')">确定</el-button>
        <el-button type="danger" plain size="small" @click="emit('clear')">清空</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
defineProps({
  /** 当前操作的计划配置（reactive 对象，直接修改 days 字段） */
  config: {type: Object, required: true},
  /** 星期名称列表 */
  weekDays: {type: Array, default: () => []},
})
const emit = defineEmits(['confirm', 'clear'])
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

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

/* 星期药丸：与 ConfigCard 只读值盒同源的浅灰底 + 蓝色选中态 */
.checkbox-group .checkbox-label {
  display: inline-flex;
  align-items: center;
  min-width: 82px;
  padding: 6px 10px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #f8fafc;
  color: #1e293b;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    border-color: #409eff;
    background: #ffffff;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 0 4px rgba(64, 158, 255, 0.35);
  }

  &:has(input:checked) {
    border-color: #409eff;
    background: #eff6ff;
    color: #1d4ed8;
    font-weight: 600;
  }

  :deep(.el-checkbox) {
    margin-right: 0;
    height: auto;
    --el-checkbox-text-color: #1e293b;
    --el-checkbox-checked-text-color: #1d4ed8;
  }

  :deep(.el-checkbox__label) {
    padding-left: 6px;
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
  align-items: center;
  gap: 10px;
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

  :deep(.el-button--primary) {
    border-color: transparent;
    background: #18c3e8;
    color: #000000;

    &:hover,
    &:focus {
      border-color: transparent;
      background: #28d0f4;
      color: #000000;
      box-shadow: 0 3px 10px rgba(24, 195, 232, 0.32);
    }
  }

  :deep(.el-button--danger.is-plain) {
    border-color: rgba(225, 144, 37, 0.55);
    background: rgba(225, 144, 37, 0.14);
    color: #b45309;

    &:hover,
    &:focus {
      border-color: transparent;
      background: #e19025;
      color: #000000;
    }
  }

  :deep(.el-button.is-disabled) {
    border-color: #cbd5e1;
    background: #e2e8f0;
    color: #94a3b8;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
  }
}

@media (max-width: 768px) {
  .checkbox-group {
    gap: 8px;
  }

  .checkbox-label {
    min-width: 74px;
    font-size: 0.8rem;
  }
}

@media (max-width: 480px) {
  .checkbox-group {
    gap: 6px;
  }

  .checkbox-label {
    min-width: 68px;
    padding: 5px 8px;
    font-size: 0.78rem;
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

/* 浅色外壳：全局暗色已按 config-edit-sub-dialog 标记排除（global-popup） */
.el-dialog.days-dialog {
  @include config-edit-shell;
}

/* 弹窗响应宽度 */
@media (max-width: 768px) {
  .el-dialog.days-dialog {
    width: 90% !important;
  }
}

@media (max-width: 480px) {
  .el-dialog.days-dialog {
    width: 95% !important;
  }
}
</style>