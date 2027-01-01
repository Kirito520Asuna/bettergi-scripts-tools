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
                               placeholder="运行次数"></el-input-number>
            </div>
            <el-switch class="switch-common"
                       v-model="element.open"
                       @change="emit('update-order')"
            />
          </div>
        </template>
      </draggable>

      <div class="dialog-actions">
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
}

.selector-title {
  margin-bottom: 8px;
  color: #1d4ed8;
  font-size: 0.78rem;
  font-weight: 700;
}

.draggable-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  padding: 7px 10px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #f8fafc;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    border-color: #409eff;
    background: #ffffff;
    box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.04), 0 0 4px rgba(64, 158, 255, 0.35);
  }
}

.drag-handle {
  margin-right: 2px;
  color: #64748b;
  font-size: 1.15rem;
  line-height: 1;
  cursor: move;
  transition: color 0.2s ease;

  &:hover {
    color: #1d4ed8;
  }
}

.physical-name {
  flex: 1;
  color: #1e293b;
  font-size: 0.82rem;
  font-weight: 600;
}

.physical-count {
  display: flex;
  align-items: center;
  gap: 6px;
}

.physical-count-label {
  color: #1d4ed8;
  font-size: 0.76rem;
  font-weight: 700;
  white-space: nowrap;
}

.physical-count-number {
  width: 104px !important;
}

:deep(.physical-count-number .el-input__wrapper) {
  min-height: 28px;
  padding: 2px 8px;
  border-radius: 5px;
  background: #f8fafc;
  box-shadow: 0 0 0 1px #cbd5e1 inset, inset 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: background 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    background: #ffffff;
  }

  &.is-focus {
    background: #ffffff;
    box-shadow: 0 0 0 1px #409eff inset, 0 0 4px rgba(64, 158, 255, 0.4);
  }
}

:deep(.physical-count-number .el-input__inner) {
  color: #1e293b;
  font-size: 0.82rem;
}

:deep(.physical-count-number .el-input-number__decrease),
:deep(.physical-count-number .el-input-number__increase) {
  border-color: #cbd5e1;
  background: #eef2f7;
  color: #475569;

  &:hover {
    color: #1d4ed8;
  }
}

@include common-switch;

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

/* 响应式设计 */
@media (max-width: 768px) {
  .draggable-item {
    gap: 8px;
    margin-bottom: 6px;
    padding: 6px 9px;
  }

  .drag-handle {
    font-size: 1.05rem;
  }

  .physical-name {
    font-size: 0.8rem;
  }

  .physical-count-number {
    width: 92px !important;
  }
}

@media (max-width: 480px) {
  .draggable-item {
    flex-wrap: wrap;
    gap: 6px;
    margin-bottom: 5px;
    padding: 5px 8px;
  }

  .drag-handle {
    font-size: 1rem;
  }

  .physical-name {
    font-size: 0.78rem;
  }

  .physical-count {
    order: 3;
    width: 100%;
    padding-left: 20px;
  }

  .physical-count-number {
    width: 88px !important;
  }
}
</style>

<style lang="scss">
@use "@scss/config-edit-light" as *;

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