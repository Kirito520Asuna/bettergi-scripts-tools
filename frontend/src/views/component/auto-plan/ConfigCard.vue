<template>
  <div class="config-item">
    <el-checkbox
        :model-value="selected"
        @update:model-value="(val) => emit('select', val)"
        v-if="multiSelectEnabled"
    ></el-checkbox>
    <h3>#{{ index }} 配置</h3>
    <hr/>
    <CommonSection
        :config="config"
        :run-types="runTypes"
        @sort="emit('sort')"
        @open-days="emit('open-days')"
    />

    <DomainSection
        v-if="config.runType === runTypes[0]"
        :config="config"
        :domain-types="domainTypes"
        :exclude-domain-types="excludeDomainTypes"
        :domains="domains"
        :materials="materials"
        @specify-date="emit('specify-date')"
        @open-physical="emit('open-physical-domain')"
    />
    <LeyLineSection
        v-else-if="config.runType === runTypes[1]"
        :config="config"
        :ley-line-outcrop-types="leyLineOutcropTypes"
        :country-list="countryList"
        @more-settings="emit('open-more-settings')"
    />
    <StygianSection
        v-else-if="config.runType === runTypes[2]"
        :config="config"
        @open-physical="emit('open-physical-stygian')"
    />
    <BossSection
        v-else-if="config.runType === runTypes[3]"
        :config="config"
        :boss-list="bossList"
        @more-settings="emit('open-more-settings')"
    />

    <div class="config-btn">
      <!-- 删除按钮 -->
      <button class="btn danger" @click="emit('remove')">🗑️ 删除</button>
      <button class="btn btn-submit" @click="emit('copy')">拷贝一份</button>
    </div>
  </div>
</template>

<script setup>
import CommonSection from "@component/auto-plan/CommonSection.vue";
import DomainSection from "@component/auto-plan/DomainSection.vue";
import LeyLineSection from "@component/auto-plan/LeyLineSection.vue";
import StygianSection from "@component/auto-plan/StygianSection.vue";
import BossSection from "@component/auto-plan/BossSection.vue";

defineProps({
  /** 单条计划配置（reactive 对象，直接修改字段） */
  config: {type: Object, required: true},
  /** 列表下标（仅展示用） */
  index: {type: Number, default: 0},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
  /** 是否处于多选模式 */
  multiSelectEnabled: {type: Boolean, default: false},
  /** 当前配置是否被选中 */
  selected: {type: Boolean, default: false},
  /** 秘境类型选项列表 */
  domainTypes: {type: Array, default: () => []},
  /** 排除限时材料逻辑的秘境类型 */
  excludeDomainTypes: {type: Array, default: () => []},
  /** 全部秘境数据 */
  domains: {type: Array, default: () => []},
  /** 全部限时/周日材料数据 */
  materials: {type: Array, default: () => []},
  /** 地脉类型选项列表 */
  leyLineOutcropTypes: {type: Array, default: () => []},
  /** 国家/地区列表 */
  countryList: {type: Array, default: () => []},
  /** Boss 列表 */
  bossList: {type: Array, default: () => []},
})
const emit = defineEmits([
  'select', 'remove', 'copy', 'sort',
  'open-days', 'open-physical-domain', 'open-physical-stygian',
  'open-more-settings', 'specify-date',
])
</script>

<style scoped lang="scss">
@use '@scss/auto_plan_config.scss';
</style>