<template>
  <div class="main-content">
    <div v-if="items.length > 0" class="card-list">
      <DomainCard
          v-for="(item, index) in items"
          :key="index"
          :item="item"
          @edit="emit('edit', index)"
      />

      <!-- 新增占位卡片 -->
      <div class="card add-placeholder" @click="emit('add')">
        <div class="add-icon">+</div>
        <div class="add-text">新增{{ selectedType || '秘境' }}</div>
      </div>
    </div>

    <div v-else class="empty-tip">
      请选择一个类型以查看内容。
    </div>
  </div>
</template>

<script setup>
import DomainCard from "@component/auto-plan-domain/DomainCard.vue";

defineProps({
  /** 当前类型下的秘境列表 */
  items: {type: Array, default: () => []},
  /** 当前选中的类型名称 */
  selectedType: {type: String, default: ''},
})
const emit = defineEmits(['edit', 'add'])
</script>

<style scoped lang="scss">
@use "@scss/auto_plan_domain.scss";

/* 新增占位卡片样式 */
.add-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 150px;
  border: 2px dashed #91dcd6;
  background: transparent;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-placeholder:hover {
  border-color: #00ffff;
  background: rgba(0, 255, 255, 0.1);
}

.add-icon {
  font-size: 48px;
  color: #91dcd6;
  margin-bottom: 8px;
}

.add-text {
  font-size: 16px;
  color: #91dcd6;
  font-weight: 600;
}
</style>