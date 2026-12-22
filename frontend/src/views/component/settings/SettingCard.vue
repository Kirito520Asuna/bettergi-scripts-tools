<template>
  <div class="setting-card" @click="emit('click')">
    <div class="card-header">
      <h3 class="card-title">{{ title }}</h3>
      <div v-if="$slots.actions" class="card-actions">
        <slot name="actions"/>
      </div>
      <div class="card-icon">
        <slot name="icon">{{ icon }}</slot>
      </div>
    </div>
    <div v-if="summary" class="card-summary">
      <span>{{ summary }}</span>
      <span class="edit-hint">{{ hint }}</span>
    </div>
    <div v-if="$slots.default" class="card-content">
      <slot/>
    </div>
  </div>
</template>

<script setup>
/** 设置页通用卡片布局：标题 + 操作区/图标 + 摘要或自定义内容 */
defineProps({
  title: {type: String, default: ''},
  icon: {type: String, default: ''},
  /** 摘要文本（传入后渲染 card-summary 行） */
  summary: {type: String, default: ''},
  hint: {type: String, default: '点击修改'},
})
const emit = defineEmits(['click'])
</script>

<style scoped lang="scss">
.setting-card {
  width: 100%;
  background: whitesmoke;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.15);
  }
}

.card-header {
  background: linear-gradient(135deg, #667eea 0%, #13cec9 100%);
  color: white;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: transparent;
  background: linear-gradient(90deg, #ff6b6b, #ef006a);
  -webkit-background-clip: text;
  background-clip: text;
}

.card-icon {
  font-size: 24px;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-content {
  padding: 25px;
}

.card-summary {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
}

.edit-hint {
  color: #409eff;
  font-size: 14px;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }

  .card-actions {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .setting-card {
    border-radius: 12px;
  }

  .card-header {
    padding: 15px;
  }

  .card-content {
    padding: 20px;
  }
}
</style>