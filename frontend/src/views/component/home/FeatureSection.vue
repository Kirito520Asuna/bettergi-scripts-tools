<template>
  <div class="feature-section">
    <h3 class="section-title" v-if="group.children.length > 0">{{ group.title }}</h3>
    <div class="feature-container">
      <!-- 左侧功能列表 -->
      <div class="feature-column">
        <FeatureItem
            v-for="item in leftItems"
            :key="item.id"
            :item="item"
            @activate="emit('activate', $event)"
        />
      </div>

      <!-- 右侧功能列表 -->
      <div class="feature-column">
        <FeatureItem
            v-for="item in rightItems"
            :key="item.id"
            :item="item"
            @activate="emit('activate', $event)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed} from "vue";
import FeatureItem from "./FeatureItem.vue";

const props = defineProps({
  /** 功能分组：{ title, children } */
  group: {type: Object, required: true},
})
const emit = defineEmits(['activate'])

// 根据 position 分左右两列
const leftItems = computed(() => props.group.children.filter(item => item.position === 'left'))
const rightItems = computed(() => props.group.children.filter(item => item.position === 'right'))
</script>

<style scoped lang="scss">
.section-title {
  font-size: 22px;
  font-weight: 700;
  margin: 18px 0 14px;
  color: transparent;
  background: linear-gradient(90deg, #ff7575, #ff4791, #ff9160);
  -webkit-background-clip: text;
  background-clip: text;
  text-align: center;
  transition: all 0.3s ease;

  &:hover {
    transform: scale(1.05);
  }
}

.feature-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.feature-column {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

@media (max-width: 768px) {
  .section-title {
    font-size: 20px;
    margin-bottom: 18px;
  }

  .feature-container {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}

@media (max-width: 480px) {
  .section-title {
    font-size: 18px;
    margin-bottom: 15px;
  }

  .feature-container {
    gap: 10px;
  }

  .feature-column {
    gap: 8px;
  }
}
</style>