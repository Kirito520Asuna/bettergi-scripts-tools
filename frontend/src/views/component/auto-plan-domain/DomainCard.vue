<template>
  <div class="card" @click="emit('edit')">
    <div class="card-header">
      <h3>{{ item.name }}</h3>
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
const emit = defineEmits(['edit'])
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
  padding: 16px 20px;
  background: linear-gradient(135deg, #b6b2b6, #00ffff);
  color: #ffffff;
  font-weight: 600;
  font-size: 18px;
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