<template>
  <div class="card" @click="emit('edit')">
    <div class="card-header">
      <h3>{{ item.name }}</h3>
      <span class="card-tag">{{ item.type }}</span>
      <button class="card-delete" title="删除" @click.stop="emit('delete')">
        <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor"
             stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M3 6h18"/>
          <path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
          <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/>
          <path d="M10 11v6M14 11v6"/>
        </svg>
        <span>删除</span>
      </button>
    </div>
    <div class="card-body">
      <ul class="card-list-items">
        <li v-for="(entry, idx) in item.list" :key="idx">{{ entry }}</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 单个秘境数据：{ name, type, list } */
  item: {type: Object, required: true},
})
const emit = defineEmits(['edit', 'delete'])
</script>

<style scoped lang="scss">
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

.card-header {
  position: relative;
  padding: 16px 20px;
  background: linear-gradient(135deg, #b6b2b6, #00ffff);
  color: #ffffff;
  font-weight: 600;
  font-size: 18px;
}

/* 删除按钮：常驻标题栏右上角，磨砂玻璃胶囊 + 垃圾桶图标，hover 转红 */
.card-delete {
  position: absolute;
  top: 12px;
  right: 12px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 12px;
  border: 1px solid rgba(255, 255, 255, 0.45);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(6px);
  color: #ffffff;
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.02em;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.12);
  transition: all 0.25s ease;

  &:hover {
    background: linear-gradient(135deg, #ef4444, #dc2626);
    border-color: transparent;
    box-shadow: 0 4px 14px rgba(220, 38, 38, 0.45);
    transform: translateY(-1px);
  }
}

.card-header h3 {
  padding-right: 76px;
}

/* 类型标签：磨砂玻璃胶囊 + 渐变小圆点，与删除按钮同一套玻璃质感 */
.card-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  max-width: 100%;
  padding: 4px 12px 4px 10px;
  border: 1px solid rgba(255, 255, 255, 0.7);
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.88), rgba(255, 255, 255, 0.58));
  backdrop-filter: blur(8px);
  color: #0e7490;
  font-size: 0.74rem;
  font-weight: 700;
  line-height: 1.45;
  letter-spacing: 0.05em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  transition: transform 0.25s ease, box-shadow 0.25s ease;

  &::before {
    content: "";
    flex-shrink: 0;
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: linear-gradient(135deg, #14b8a6, #0ea5e9);
    box-shadow: 0 0 0 2px rgba(20, 184, 166, 0.18);
  }
}

.card:hover .card-tag {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.16),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.card-body {
  padding: 16px 20px;
}

.card-list-items {
  list-style: none;
  padding: 0;
  margin: 0;

  li {
    padding: 8px 0;
    border-bottom: 1px solid #f1f5f9;

    color: transparent;
    background: linear-gradient(90deg, #ff6b6b, #ef006a); /* 渐变色方向和颜色 */
    -webkit-background-clip: text; /* 兼容 WebKit 内核浏览器 */
    background-clip: text; /* 将背景裁剪为文字形状 */
    font-size: 1.2rem;
    font-weight: 600;

    &:last-child {
      border-bottom: none;
    }
  }
}
</style>