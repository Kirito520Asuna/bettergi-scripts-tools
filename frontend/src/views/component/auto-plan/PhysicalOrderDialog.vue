<template>
  <el-dialog
      v-model="visible"
      title="调整树脂使用顺序与启用状态"
      width="520px"
      direction="rtl"
      :close-on-click-modal="false"
      append-to-body
      class="physical-order-dialog config-edit-sub-dialog"
  >
    <div class="dialog-content">
      <div class="selector-title" v-if="showDragTitle">拖拽调整顺序</div>
      <draggable
          :list="physical"
          item-key="name"
          handle=".draggable-item"
          @end="emit('update-order')"
      >
        <template #item="{ element }">
          <div class="draggable-item">
            <span class="drag-handle">☰</span>
            <span class="physical-name">{{ element.name }}</span>
            <div class="physical-count" v-if="showCount">
              <span class="physical-count-label">运行次数:</span>
              <el-input-number class="physical-count-number" width="10px" v-model="element.count" min="0"
                               placeholder="运行次数" style="width: 100px;"></el-input-number>
            </div>
            <el-switch class="switch-common"
                       v-model="element.open"
                       @change="emit('update-order')"
            />
          </div>
        </template>
      </draggable>

      <div class="dialog-actions" style="margin-top: 24px; text-align: right;">
        <el-button @click="visible = false">关闭</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import draggable from 'vuedraggable'

defineProps({
  /** 树脂使用顺序数组（reactive 数组，拖拽时原地修改） */
  physical: {type: Array, required: true},
  /** 是否显示每项的运行次数输入框（幽境模式） */
  showCount: {type: Boolean, default: false},
  /** 是否显示"拖拽调整顺序"标题（秘境模式） */
  showDragTitle: {type: Boolean, default: false},
})
const emit = defineEmits(['update-order'])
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

.drag-handle {
  cursor: move;
  margin-right: 12px;
  font-size: 1.2rem;
  color: #999;
}

.draggable-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 8px;
}

.draggable-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  margin-bottom: 8px;
}

.drag-handle {
  cursor: move;
  font-size: 1.3rem;
  color: #909399;
}

.physical-name {
  font-weight: 500;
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
  .draggable-item {
    padding: 6px 10px;
    gap: 8px;
    margin-bottom: 6px;
    border-radius: 5px;
  }

  .drag-handle {
    font-size: 1.1rem;
    margin-right: 8px;
  }

  .physical-name {
    font-size: 0.9rem;
  }
}

@media (max-width: 480px) {
  .draggable-item {
    padding: 5px 8px;
    gap: 6px;
    margin-bottom: 5px;
    border-radius: 4px;
    border-width: 0.5px;
  }

  .drag-handle {
    font-size: 1rem;
    margin-right: 6px;
  }

  .physical-name {
    font-size: 0.85rem;
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light.scss" as *;

/* 浅色外壳：全局暗色已按 config-edit-sub-dialog 标记排除（global-popup） */
.el-dialog.physical-order-dialog {
  @include config-edit-shell;
}

/* 弹窗响应宽度 */
@media (max-width: 768px) {
  .el-dialog.physical-order-dialog {
    width: 90% !important;
  }
}

@media (max-width: 480px) {
  .el-dialog.physical-order-dialog {
    width: 95% !important;
  }
}
</style>