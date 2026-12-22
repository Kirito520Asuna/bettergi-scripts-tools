<template>
  <div class="sidebar">
    <div v-for="(items, type) in groupedData" :key="type" class="type-group">
      <div class="type-header" @click="emit('select', type)">
        {{ type }}
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 按 type 分组后的秘境数据：{ 类型: [秘境项] } */
  groupedData: {type: Object, default: () => ({})},
})
const emit = defineEmits(['select'])
</script>

<style scoped lang="scss">
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  width: 260px;
  height: 100vh;
  border-right: 1px solid rgba(0, 118, 255, 0.73);
  padding: 24px 16px;
  overflow-y: auto;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}

.type-group {
  margin-bottom: 8px;
}

.type-header {
  padding: 14px 20px;
  font-size: 15px;
  font-weight: 600;
  color: #04b8d8;
  background: linear-gradient(135deg, #b6b2b6, #cf6137);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);

  &:hover {
    background: linear-gradient(135deg, #b6b2b6, #ff4400);
    transform: translateX(4px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
}

/* 响应式 */
@media (max-width: 768px) {
  .sidebar { width: 220px; }
}
</style>