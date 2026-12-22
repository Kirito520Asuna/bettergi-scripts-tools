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

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px 32px;
  margin-bottom: 12px;
}

.checkbox-label {
  min-width: 80px;
}

/* 星期药丸：浅色 pill，选中蓝色高亮 */
.checkbox-group .checkbox-label {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background: #ffffff;
  color: #606266;

  &:hover {
    background: #ecf5ff;
    border-color: #c6e2ff;
  }

  &:has(input:checked) {
    background: #ecf5ff;
    border-color: #409eff;
    color: #409eff;
  }
}

.el-button.is-disabled {
  background-color: #e0e0e0;
  color: #999;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .checkbox-group {
    gap: 12px 20px;
  }

  .checkbox-label {
    min-width: 70px;
    font-size: 0.9rem;
  }
}

@media (max-width: 480px) {
  .checkbox-group {
    gap: 10px 16px;
  }

  .checkbox-label {
    min-width: 65px;
    font-size: 0.85rem;
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light.scss" as *;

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