<template>
  <header class="panel-header">
    <div class="header-left">
      <span class="header-icon">{{ item && item.icon ? item.icon : "✨" }}</span>
      <div class="header-text">
        <h2 class="header-title">{{ item ? item.name || item.label : "" }}</h2>
        <p v-if="item" class="header-desc">{{ item.description || item.desc }}</p>
      </div>
      <slot />
    </div>

    <div class="header-actions">
      <button
        v-for="action in actions"
        :key="action.key"
        :class="'btn btn-' + (action.variant || action.key)"
        :disabled="action.disabled"
        @click="action.onClick && action.onClick()"
      >
        <span v-if="action.icon" class="btn-icon">{{ action.icon }}</span>
        {{ action.title }}
      </button>
      <slot name="actions" />
    </div>
  </header>
</template>

<script setup>
defineProps({
  /** 当前分类项：提供 icon / name / description */
  item: { type: Object, default: null },
  /** 操作按钮：[{ key, title, icon, variant, disabled, onClick }] */
  actions: { type: Array, default: () => [] }
})
</script>

<style scoped lang="scss">
$brand: #3b82f6;
$line: #e2e8f0;

.panel-header {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding-bottom: 16px;
  border-bottom: 1px solid $line;

  .header-left {
    display: flex;
    align-items: center;
    gap: 14px;
    min-width: 0;
  }

  .header-icon {
    flex: none;
    width: 44px;
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 1.8rem;
    background: #f1f5f9;
    border-radius: 12px;
  }

  .header-text {
    min-width: 0;
  }

  .header-title {
    margin: 0 0 4px;
    font-size: 1.35rem;
    font-weight: 700;
    color: #0f172a;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .header-desc {
    margin: 0;
    font-size: 0.86rem;
    color: #64748b;
  }

  .header-actions {
    display: flex;
    gap: 10px;
    flex-wrap: wrap;
  }
}

/* 按钮组（面板内自持，不依赖 panel-shared） */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 18px;
  border-radius: 10px;
  font-size: 0.86rem;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  background: #f1f5f9;
  color: #334155;

  &:hover:not(:disabled) {
    filter: brightness(0.96);
    transform: translateY(-1px);
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.08);
  }
  &:disabled {
    opacity: 0.55;
    cursor: not-allowed;
  }
  .btn-icon {
    font-size: 1rem;
  }
}

.btn-add {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: #fff;
}
.btn-reset {
  background: #f1f5f9;
  color: #334155;
}
.btn-submit {
  background: #f1f5f9;
  color: #334155;
}
.btn-secondary {
  background: #e2e8f0;
  color: #334155;
}
.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: #fff;
}
</style>
