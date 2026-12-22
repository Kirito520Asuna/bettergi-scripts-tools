<template>
  <div class="leyLineOutcrop-section">
    <div class="form-group leyLineOutcrop">
      <label>地脉类型：</label>
      <el-select
          v-model="config.autoLeyLineOutcrop.leyLineOutcropType"
          placeholder="请选择地脉类型"
          clearable style="width: 80%"
      >
        <el-option
            v-for="item in leyLineOutcropTypes"
            :key="item.value"
            :label="item.name+'-'+item.value"
            :value="item.name"
        />
      </el-select>
    </div>
    <div class="form-group leyLineOutcrop">
      <label>国家/地区：</label>
      <el-select
          v-model="config.autoLeyLineOutcrop.country"
          placeholder="请(选择/输入)国家/地区"
          clearable
          filterable
          allow-create
          style="width: 80%"
      >
        <el-option
            v-for="item in countryList"
            :key="item"
            :label="item"
            :value="item"
        />
      </el-select>
    </div>
    <div class="form-group leyLineOutcrop">
      <label>刷取次数：</label>
      <input
          class="limited-input"
          v-model.number="config.autoLeyLineOutcrop.count"
          type="number"
          default="1"
          min="0"
      />
    </div>

    <div class="form-group leyLineOutcrop">
      <label>使用队伍：</label>
      <input
          class="limited-input"
          v-model="config.autoLeyLineOutcrop.team"
          placeholder="队伍ID / 队伍名称"
      />
    </div>

    <div class="form-group leyLineOutcrop">
      <label>好感队伍（可选）：</label>
      <input
          class="limited-input"
          v-model="config.autoLeyLineOutcrop.friendshipTeam"
          placeholder="好感刷取队伍"
      />
    </div>

    <div class="form-group leyLineOutcrop">
      <label>更多配置：</label>
      <el-button
          size="small"
          type="primary"
          @click="emit('more-settings')"
      >
        高级选项
      </el-button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** 地脉类型选项列表 */
  leyLineOutcropTypes: {type: Array, default: () => []},
  /** 国家/地区列表 */
  countryList: {type: Array, default: () => []},
})
const emit = defineEmits(['more-settings'])
</script>

<style scoped lang="scss">
@use '@scss/auto_plan_config.scss';
</style>