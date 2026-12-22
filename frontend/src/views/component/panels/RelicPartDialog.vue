<template>
  <el-dialog
      v-model="visible"
      :title="isNew ? '新增部件' : '编辑部件'"
      width="560px"
      append-to-body
      :close-on-click-modal="false"
      class="relic-part-dialog"
  >
    <!-- 编辑态表单：草稿直接修改，保存时才由父级写回/入列 -->
    <div class="edit-body">
      <div class="part-block">
        <label class="field-label">部件类型</label>
        <div class="type-options">
          <button
              v-for="type in relicTypes"
              :key="type.value"
              :class="['type-btn', { active: draft.type === type.value }]"
              @click="setDraftType(type.value)"
          >
            {{ type.label }}
          </button>
        </div>
      </div>

      <div class="part-block">
        <label class="field-label">主词条{{ getPartTypeName(draft.type) }}</label>
        <div class="stats-selector">
          <div class="selected-stats">
            <span v-for="(stat, statIndex) in draft.mainStats" :key="stat" class="stat-tag main-stat">
              {{ statLabel(stat) }}
              <button class="tag-remove" @click="removeDraftStat('mainStats', statIndex)">×</button>
            </span>
            <span v-if="!draft.mainStats.length" class="empty-hint">未选择主词条</span>
          </div>
          <div class="available-stats">
            <button
                v-for="stat in getAvailableMainStats(draft.type)"
                :key="stat.value"
                class="stat-option-btn"
                :disabled="draft.mainStats.includes(stat.value)"
                @click="addDraftStat('mainStats', stat.value)"
            >
              {{ stat.label }}
            </button>
          </div>
        </div>
      </div>

      <div class="part-block">
        <label class="field-label">副词条</label>
        <div class="stats-selector">
          <div class="selected-stats">
            <span v-for="(stat, statIndex) in draft.subStats" :key="stat" class="stat-tag sub-stat">
              {{ statLabel(stat) }}
              <button class="tag-remove" @click="removeDraftStat('subStats', statIndex)">×</button>
            </span>
            <span v-if="!draft.subStats.length" class="empty-hint">未选择副词条</span>
          </div>
          <div class="available-stats">
            <button
                v-for="stat in availableSubStats"
                :key="stat.value"
                class="stat-option-btn"
                :disabled="draft.subStats.includes(stat.value)"
                @click="addDraftStat('subStats', stat.value)"
            >
              {{ stat.label }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <button class="btn btn-ghost" @click="visible = false">取消</button>
      <button class="btn btn-save" @click="handleSave">保存</button>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed} from "vue"
import {ElMessage} from "element-plus"

const props = defineProps({
  /** 弹窗显隐 */
  modelValue: {type: Boolean, default: false},
  /** 编辑草稿（父级深拷贝生成，保存时才写回/入列） */
  draft: {type: Object, required: true},
  /** 是否新增模式 */
  isNew: {type: Boolean, default: false},
  /** 圣遗物部件类型列表 */
  relicTypes: {type: Array, default: () => []},
  /** 全部可选词条 */
  allStats: {type: Array, default: () => []},
  /** 元素伤害词条（仅杯的主词条可选，副词条一律排除） */
  elementDamageTypes: {type: Array, default: () => []},
})
const emit = defineEmits(['update:modelValue', 'save'])

const visible = computed({
  get() {
    return props.modelValue
  },
  set(val) {
    emit('update:modelValue', val)
  }
})

/** 副词条候选：固定排除元素伤害与治疗 */
const availableSubStats = computed(() =>
    props.allStats.filter((stat) => !props.elementDamageTypes.includes(stat.value) && stat.value !== "heal")
)

/** 主词条候选：按部件类型收敛 */
const getAvailableMainStats = (partType) => {
  if (partType === "flower") return props.allStats.filter((s) => s.value === "hp")
  if (partType === "feather") return props.allStats.filter((s) => s.value === "atk")

  if (partType === "goblet") {
    const extra = ["mastery", "hp_percent", "atk_percent", "def_percent"]
    return props.allStats.filter(
        (s) => props.elementDamageTypes.includes(s.value) || extra.includes(s.value)
    )
  }

  if (partType === "crown") {
    const excluded = ["recharge", "hp", "atk", "def"]
    return props.allStats.filter((s) => !props.elementDamageTypes.includes(s.value) && !excluded.includes(s.value))
  }

  // 沙：排除元素伤害、治疗、固定值、双爆
  const excluded = ["hp", "atk", "def", "crit_rate", "crit_dmg"]
  return props.allStats.filter((s) => !props.elementDamageTypes.includes(s.value) && !excluded.includes(s.value))
}

/** 词条显示名 */
const statLabel = (statValue) => props.allStats.find((s) => s.value === statValue)?.label ?? statValue

/** 主词条标注 */
const getPartTypeName = (type) => {
  if (type === "flower") return "（固定生命）"
  if (type === "feather") return "（固定攻击）"
  return "（可选）"
}

/** 切换草稿类型，并清理不再合法的主词条 */
const setDraftType = (type) => {
  if (props.draft.type === type) return

  props.draft.type = type
  const available = getAvailableMainStats(type).map((s) => s.value)
  props.draft.mainStats = props.draft.mainStats.filter((stat) => available.includes(stat))
}

/** 添加草稿词条（去重） */
const addDraftStat = (field, stat) => {
  if (!props.draft[field].includes(stat)) props.draft[field].push(stat)
}

/** 移除草稿词条 */
const removeDraftStat = (field, index) => {
  props.draft[field].splice(index, 1)
}

/** 保存：至少一个词条，通知父级写回后关闭弹窗 */
const handleSave = () => {
  if (!props.draft.mainStats.length && !props.draft.subStats.length) {
    ElMessage.warning("请至少选择一个主词条或副词条")
    return
  }
  emit('save')
  visible.value = false
}
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

$brand: #3b82f6;
$brand-dark: #2563eb;
$line: #e2e8f0;

/* 表单滚动容器 */
.edit-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-height: 62vh;
  overflow-y: auto;
}

.part-block {
  display: flex;
  flex-direction: column;
  gap: 8px;

  + .part-block {
    padding-top: 12px;
    border-top: 1px dashed #eef1f5;
  }
}

.field-label {
  font-size: 0.78rem;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: #94a3b8;
}

.type-options {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.type-btn {
  padding: 6px 16px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background: #ffffff;
  color: #475569;
  font-size: 0.88rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: $brand;
    color: $brand;
  }
  &.active {
    background: linear-gradient(135deg, $brand, $brand-dark);
    border-color: $brand-dark;
    color: #fff;
    box-shadow: 0 4px 10px rgba(37, 99, 235, 0.22);
  }
}

.stats-selector {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.selected-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 38px;
  padding: 7px 9px;
  background: #f8fafc;
  border: 1px solid $line;
  border-radius: 8px;
}

.stat-tag {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 8px;
  border-radius: 6px;
  font-size: 0.82rem;
  font-weight: 500;
  color: #fff;

  &.main-stat {
    background: linear-gradient(135deg, #f472b6, #e11d48);
  }
  &.sub-stat {
    background: linear-gradient(135deg, $brand, $brand-dark);
  }
}

.tag-remove {
  width: 16px;
  height: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.28);
  color: #fff;
  font-size: 0.9rem;
  line-height: 1;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: rgba(255, 255, 255, 0.5);
  }
}

.empty-hint {
  font-size: 0.82rem;
  font-style: italic;
  color: #a0aec0;
}

.available-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.stat-option-btn {
  padding: 5px 11px;
  border: 1px solid $line;
  border-radius: 6px;
  background: #ffffff;
  color: #475569;
  font-size: 0.82rem;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover:not(:disabled) {
    border-color: $brand;
    color: $brand;
    background: #f0f7ff;
  }
  &:disabled {
    opacity: 0.35;
    cursor: not-allowed;
  }
}

/* footer 按钮：沿用面板浅色观感 */
.btn-ghost {
  background: #f8fafc;
  color: #475569;
  border: 1px solid #eef1f5;
}

.btn-save {
  background: $brand;
  color: #fff;
}
</style>

<style lang="scss">
@use "@scss/config-edit-light.scss" as *;

/* 浅色外壳：与面板白卡观感一致，全局暗色已按 relic-part-dialog 标记排除（global-popup） */
.el-dialog.relic-part-dialog {
  @include config-edit-shell(#ffffff, #e2e8f0);
}

/* 弹窗响应宽度 */
@media (max-width: 768px) {
  .el-dialog.relic-part-dialog {
    width: 90% !important;
  }
}

@media (max-width: 480px) {
  .el-dialog.relic-part-dialog {
    width: 95% !important;
  }
}
</style>