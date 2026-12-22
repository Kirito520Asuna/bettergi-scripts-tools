<template>
  <div class="main-content">
    <div v-if="items.length > 0" class="card-list">
      <DomainCard
          v-for="(item, index) in items"
          :key="index"
          :item="item"
          @edit="emit('edit', index)"
          @delete="emit('delete', index)"
      />

      <!-- 新增占位卡片 -->
      <div class="card add-placeholder" @click="emit('add')">
        <div class="add-icon">+</div>
        <div class="add-text">新增{{ selectedType || '秘境' }}</div>
      </div>
    </div>

    <div v-else class="empty-tip">
      暂无秘境配置，点击右上角「新增」添加。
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
const emit = defineEmits(['edit', 'add', 'delete'])
</script>

<style scoped lang="scss">
/* 流式布局：嵌入面板内容区，不再依赖 fixed 侧栏偏移 */
.main-content {
  flex: 1;
  min-width: 0;
}

.card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}

/* 新增占位卡片 */
.add-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 150px;
  border: 2px dashed #cbd5e1;
  border-radius: 12px;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    border-color: #3b82f6;
    background: #f0f7ff;
    box-shadow: 0 8px 20px rgba(59, 130, 246, 0.12);
    transform: translateY(-2px);
  }
}

.add-icon {
  width: 36px;
  height: 36px;
  line-height: 36px;
  text-align: center;
  border-radius: 50%;
  background: #e2e8f0;
  color: #94a3b8;
  font-size: 1.4rem;
  font-weight: 300;
  margin-bottom: 8px;
  transition: all 0.25s ease;
}

.add-placeholder:hover .add-icon {
  background: #3b82f6;
  color: #fff;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.35);
}

.add-text {
  font-size: 0.88rem;
  font-weight: 600;
  color: #334155;
}

/* 空状态 */
.empty-tip {
  padding: 60px 20px;
  text-align: center;
  color: #94a3b8;
  background: #f8fafc;
  border-radius: 12px;
}
</style>