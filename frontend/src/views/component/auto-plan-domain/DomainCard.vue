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
@use "@scss/auto_plan_domain.scss";
</style>