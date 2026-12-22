<template>
  <el-dialog
      v-model="visible"
      title="调整树脂使用顺序与启用状态"
      width="520px"
      direction="rtl"
      :close-on-click-modal="false"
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
@use '@scss/auto_plan_config.scss';
</style>