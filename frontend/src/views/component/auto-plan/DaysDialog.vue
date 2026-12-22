<template>
  <el-dialog
      v-model="visible"
      title="选择执行日期"
      width="480px"
      :close-on-click-modal="false"
      append-to-body
  >
    <div class="dialog-content">
      <div class="checkbox-group">
        <label v-for="(dayName, idx) in weekDays" :key="idx" class="checkbox-label">
          <el-checkbox :label="idx" v-model="config.days">
            {{ dayName }}
          </el-checkbox>
        </label>
      </div>

      <div class="dialog-actions">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="emit('confirm')">确定</el-button>
        <el-button type="danger" plain size="small" @click="emit('clear')">清空</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
defineProps({
  /** 当前操作的计划配置（reactive 对象，直接修改 days 字段） */
  config: {type: Object, required: true},
  /** 星期名称列表 */
  weekDays: {type: Array, default: () => []},
})
const emit = defineEmits(['confirm', 'clear'])
const visible = defineModel({type: Boolean, default: false})
</script>

<style scoped lang="scss">
@use '@scss/auto_plan_config.scss';
</style>