<template>
  <el-drawer
      v-model="visible"
      direction="rtl"
      :with-header="true"
      :close-on-press-escape="true"
      :modal="true"
      class="batch-drawer"
  >
    <template #header>
      <span style="font-weight: bold; color: #409eff;">批量配置</span>
    </template>
    <div class="drawer-content">
      <div class="batch-card" style="margin-top: 24px;">
        <div class="card-header">
          <label class="result-key">通用配置</label>
        </div>
        <div class="batch-item">
          <div class="form-group switch">
            <el-tooltip
                :content="'是否启用计划'"
                placement="top"
            >
              <el-switch
                  class="switch-common"
                  v-model="batch.common.enable"
                  active-text="启用计划"
                  inactive-text="忽略计划"
                  inline-prompt
              />
            </el-tooltip>
          </div>
        </div>
      </div>
      <div class="batch-card" style="margin-top: 24px;">
        <div class="card-header">
          <label class="result-key">秘境配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoDomain.partyName"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
      </div>

      <div class="batch-card" style="margin-top: 24px;">
        <div class="card-header">
          <label class="result-key">地脉配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoLeyLineOutcrop.team"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
        <div class="batch-item">
          <label>好感队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoLeyLineOutcrop.friendshipTeam"
                 placeholder="队伍1"/>
        </div>
      </div>
      <div class="batch-card" style="margin-top: 24px;">
        <div class="card-header">
          <label class="result-key">幽境配置</label>
        </div>
        <div class="batch-item">
          <label>队伍名称（可选）：</label>
          <input class="limited-input" v-model="batch.autoStygianOnslaught.fightTeamName"
                 placeholder="队伍1 / 主C+副C+辅助"/>
        </div>
        <div class="batch-item">
          <label>指定刷取战场（可选）：</label>
          <select v-model="batch.autoStygianOnslaught.bossNum">
            <option :value="undefined">请选择</option>
            <option
                v-for="type in [{key:'战场一',value:1},{key:'战场二',value:2},{key:'战场三',value:3}] "
                :key="type.key"
                :value="type.value"
            >
              {{ type.key }}
            </option>
          </select>
        </div>
      </div>
    </div>

    <!-- 可选：底部操作 -->
    <template #footer>
      <div style="text-align: right;">
        <el-button @click="emit('submit')">📝批量修改</el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script setup>
defineProps({
  /** 批量修改表单数据（reactive 对象，直接修改字段） */
  batch: {type: Object, required: true},
})
const emit = defineEmits(['submit'])
const visible = defineModel({type: Boolean, default: false})
</script>

<style scoped lang="scss">
@use '@scss/auto_plan_config.scss';
</style>