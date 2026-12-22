<template>
  <div class="api-group-card">
    <div class="group-header" @click="emit('toggle')">
      <div class="group-icon">📡</div>
      <h3 class="group-title">{{ group.name }}</h3>
      <span v-if="expandMode === 'click'" class="expand-icon" :class="{ 'rotated': expanded }">▼</span>
      <el-icon v-else class="view-icon"><View /></el-icon>
    </div>

    <transition v-if="expandMode === 'click'" name="expand">
      <div v-if="expanded" class="api-list">
        <ApiItemCard v-for="(item, index) in group.list" :key="index" :item="item"/>
      </div>
    </transition>

    <div v-if="expandMode === 'click' && expanded && (!group.list || group.list.length === 0)" class="empty-state">
      <el-empty description="暂无可用 API" :image-size="100"/>
    </div>
  </div>
</template>

<script setup>
import {View} from '@element-plus/icons-vue'
import ApiItemCard from "./ApiItemCard.vue";

defineProps({
  /** API 分组：{ name, list } */
  group: {type: Object, required: true},
  /** 展开模式：click / dialog */
  expandMode: {type: String, default: 'dialog'},
  expanded: {type: Boolean, default: false},
})
const emit = defineEmits(['toggle'])
</script>

<style scoped lang="scss">
.api-group-card {
  background: rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.35);
  transition: transform 0.3s ease, box-shadow 0.3s ease, border-color 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 48px rgba(0, 0, 0, 0.45);
    border-color: rgba(64, 158, 255, 0.35);
  }
}

.group-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 0;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.3s ease;
  user-select: none;

  &:hover {
    background: rgba(64, 158, 255, 0.12);
  }
}

.group-icon {
  font-size: 2rem;
}

.group-title {
  margin: 0;
  font-size: 1.5rem;
  color: #f3f4f6;
  font-weight: 600;
  flex: 1;
}

.expand-icon {
  font-size: 1rem;
  color: #9ca3af;
  transition: transform 0.3s ease;

  &.rotated {
    transform: rotate(180deg);
  }
}

.view-icon {
  font-size: 1.3rem;
  color: #7dd3fc;
}

.api-list {
  display: grid;
  gap: 16px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 2px solid rgba(255, 255, 255, 0.08);
}

.empty-state {
  padding: 40px 0;

  :deep(.el-empty__description p) {
    color: #9ca3af;
  }
}

.expand-enter-active,
.expand-leave-active {
  transition: all 0.3s ease;
  overflow: hidden;
}

.expand-enter-from,
.expand-leave-to {
  opacity: 0;
  max-height: 0;
  margin-top: 0;
  padding-top: 0;
}

.expand-enter-to,
.expand-leave-from {
  opacity: 1;
  max-height: 2000px;
}
</style>