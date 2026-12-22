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
.main-content {
  margin-left: 260px;          /* 关键修复：避免与左侧 fixed 重叠 */
  margin-top: 80px; /* 为固定头部预留空间 */
  flex: 1;
  padding: 24px 40px;
  overflow-y: auto;

  h1 {
    font-size: 26px;
    font-weight: 700;
    color: #4195ff;
    margin-bottom: 4px;
  }

  h2 {
    font-size: 16px;
    color: #e6a327;
    font-weight: 500;
    margin-bottom: 20px;
    margin-top: 0;
  }

  /* 空状态 */
  > div:last-child {
    margin-top: 120px;
    text-align: center;
    color: #94a3b8;
    font-size: 16px;
  }
}

.card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); /* 自适应列数 */
  gap: 20px; /* 卡片间距 */
  padding: 20px 0;
}

/* 卡片基础样式（新增占位卡片复用） */
.card {
  background: linear-gradient(135deg, #b6b2b6, #91dcd6);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
  }
}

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

/* 响应式 */
@media (max-width: 768px) {
  .main-content { margin-left: 220px; }
}
</style>