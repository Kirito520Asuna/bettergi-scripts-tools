<template>
  <div class="panel-shell">
    <PanelHeader :item="item" :actions="headerActions" />

    <div class="panel-scroll">
      <section class="config-section">
        <h3>🎯 部件配置</h3>
        <p class="section-hint">选择要配置的圣遗物部件及其主 / 副词条</p>

        <div class="parts-container">
          <transition-group name="list">
            <div
              v-for="(part, partIndex) in parts"
              :key="partIndex"
              class="part-card"
              :class="isEditing(part) ? 'is-edit' : 'is-view'"
            >
              <div class="part-header">
                <span class="part-number">
                  部件 {{ partIndex + 1 }}
                  <em class="part-fullname">{{ getPartFullName(currentType(part)) }}</em>
                </span>
                <span v-if="!isEditing(part)" class="part-count">
                  主 {{ part.mainStats.length }} · 副 {{ part.subStats.length }}
                </span>
              </div>

              <!-- 展示态 -->
              <template v-if="!isEditing(part)">
                <div class="part-block">
                  <label class="field-label">主词条</label>
                  <div class="selected-stats">
                    <span v-for="stat in part.mainStats" :key="stat" class="stat-tag main-stat">
                      {{ statLabel(stat) }}
                    </span>
                    <span v-if="!part.mainStats.length" class="empty-hint">未设置</span>
                  </div>
                </div>

                <div class="part-block">
                  <label class="field-label">副词条</label>
                  <div class="selected-stats">
                    <span v-for="stat in part.subStats" :key="stat" class="stat-tag sub-stat">
                      {{ statLabel(stat) }}
                    </span>
                    <span v-if="!part.subStats.length" class="empty-hint">未设置</span>
                  </div>
                </div>

                <div class="part-actions">
                  <button class="btn btn-ghost" @click="startEdit(part)">编辑</button>
                  <button class="btn btn-danger" @click="removePart(partIndex)">删除</button>
                </div>
              </template>

              <!-- 编辑态 -->
              <template v-else>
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

                <div class="part-actions">
                  <button class="btn btn-save" @click="commitEdit">保存</button>
                  <button class="btn btn-ghost" @click="cancelEdit">取消</button>
                </div>
              </template>
            </div>

            <div key="add-part-placeholder" class="add-config-placeholder relic" @click="addPart">
              <div class="placeholder-icon">+</div>
              <div class="placeholder-text">添加新部件</div>
            </div>
          </transition-group>
        </div>
      </section>
    </div>

    <!-- 语法预览 -->
    <el-dialog v-model="showPreview" title="📝 生成的语法" width="600px" :close-on-click-modal="false">
      <div class="dialog-content">
        <div class="preview-box">
          <code>{{ generatedSyntax || "请先配置至少一个部件" }}</code>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn-copy" :disabled="!generatedSyntax" @click="copyAndClose">📋 复制到剪贴板</button>
          <button class="btn-close" @click="showPreview = false">关闭</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from "vue"
import { ElMessage } from "element-plus"
import { CopyToClipboard } from "@utils/local.js"
import PanelHeader from "./PanelHeader.vue"

const props = defineProps({
  /** 当前分类项：由 ConfigLayout 透传 */
  item: { type: Object, default: null },
  active: { type: [String, Number, null], default: null }
})

/** 圣遗物部件类型 */
const relicTypes = [
  { value: "flower", label: "花", fullName: "生之花" },
  { value: "feather", label: "羽", fullName: "死之羽" },
  { value: "sand", label: "沙", fullName: "时之沙" },
  { value: "goblet", label: "杯", fullName: "空之杯" },
  { value: "crown", label: "冠", fullName: "理之冠" }
]

/** 全部可选词条 */
const allStats = [
  { value: "hp", label: "生命" },
  { value: "hp_percent", label: "生命%" },
  { value: "atk", label: "攻击" },
  { value: "atk_percent", label: "攻击%" },
  { value: "def", label: "防御" },
  { value: "def_percent", label: "防御%" },
  { value: "heal", label: "治疗" },
  { value: "mastery", label: "精通" },
  { value: "crit_rate", label: "暴率" },
  { value: "crit_dmg", label: "爆伤" },
  { value: "recharge", label: "充能" },
  { value: "physical", label: "物伤" },
  { value: "anemo", label: "风伤" },
  { value: "hydro", label: "水伤" },
  { value: "electro", label: "雷伤" },
  { value: "geo", label: "岩伤" },
  { value: "dendro", label: "草伤" },
  { value: "cryo", label: "冰伤" },
  { value: "pyro", label: "火伤" }
]

/** 元素伤害词条（仅杯的主词条可选，副词条一律排除） */
const elementDamageTypes = ["physical", "anemo", "hydro", "electro", "geo", "dendro", "cryo", "pyro"]

/** 默认部件配置 */
const DEFAULT_CONFIG = {
  parts: [
    { type: "flower", mainStats: [], subStats: ["crit_rate", "crit_dmg"] },
    { type: "feather", mainStats: [], subStats: ["crit_rate", "crit_dmg"] },
    { type: "sand", mainStats: [], subStats: ["crit_rate", "crit_dmg"] },
    { type: "crown", mainStats: ["crit_rate", "crit_dmg"], subStats: ["crit_rate", "crit_dmg"] },
    { type: "goblet", mainStats: [...elementDamageTypes], subStats: ["crit_rate", "crit_dmg"] }
  ]
}

const clone = (value) => JSON.parse(JSON.stringify(value))

const configData = ref({ parts: [] })
const showPreview = ref(false)

/** 当前编辑的部件引用（按引用判定，增删不会错位） */
const editingPart = ref(null)
/** 编辑对象是否为本次新增（取消时直接丢弃） */
const isNewPart = ref(false)
/** 编辑草稿：不直接改源对象，取消无需回滚 */
const draft = reactive({ type: "flower", mainStats: [], subStats: [] })

const parts = computed(() => configData.value.parts)

/** 副词条候选：固定排除元素伤害与治疗 */
const availableSubStats = computed(() =>
  allStats.filter((stat) => !elementDamageTypes.includes(stat.value) && stat.value !== "heal")
)

/** 主词条候选：按部件类型收敛 */
const getAvailableMainStats = (partType) => {
  if (partType === "flower") return allStats.filter((s) => s.value === "hp")
  if (partType === "feather") return allStats.filter((s) => s.value === "atk")

  if (partType === "goblet") {
    const extra = ["mastery", "hp_percent", "atk_percent", "def_percent"]
    return allStats.filter(
      (s) => elementDamageTypes.includes(s.value) || extra.includes(s.value)
    )
  }

  if (partType === "crown") {
    const excluded = ["recharge", "hp", "atk", "def"]
    return allStats.filter((s) => !elementDamageTypes.includes(s.value) && !excluded.includes(s.value))
  }

  // 沙：排除元素伤害、治疗、固定值、双爆
  const excluded = ["hp", "atk", "def", "crit_rate", "crit_dmg"]
  return allStats.filter((s) => !elementDamageTypes.includes(s.value) && !excluded.includes(s.value))
}

/** 词条显示名 */
const statLabel = (statValue) => allStats.find((s) => s.value === statValue)?.label ?? statValue

/** 部件语法符号 */
const getPartSymbol = (type) => relicTypes.find((t) => t.value === type)?.label ?? type

/** 部件全称 */
const getPartFullName = (type) => relicTypes.find((t) => t.value === type)?.fullName ?? type

/** 主词条标注 */
const getPartTypeName = (type) => {
  if (type === "flower") return "（固定生命）"
  if (type === "feather") return "（固定攻击）"
  return "（可选）"
}

/** 生成语法串：@部件[#主词条...]&|*副词条 */
const generatedSyntax = computed(() => {
  if (!parts.value.length) return ""

  return parts.value
    .map((part) => {
      let text = `@${getPartSymbol(part.type)}`

      if (part.mainStats?.length) {
        text += "#" + part.mainStats.map(statLabel).join("#") + "&"
      }
      if (part.subStats?.length) {
        text += part.subStats.map((stat) => `*${statLabel(stat)}`).join("")
      }
      return text
    })
    .join("|")
})

/** 判断部件是否处于编辑态 */
const isEditing = (part) => editingPart.value !== null && editingPart.value === part

/** 当前生效的部件类型：编辑态取草稿 */
const currentType = (part) => (isEditing(part) ? draft.type : part.type)

/** 进入编辑态：回填草稿副本 */
const startEdit = (part) => {
  editingPart.value = part
  isNewPart.value = false
  draft.type = part.type
  draft.mainStats = [...part.mainStats]
  draft.subStats = [...part.subStats]
}

/** 追加一个空白部件并直接进入编辑态 */
const addPart = () => {
  const part = { type: "flower", mainStats: [], subStats: [] }
  configData.value.parts.push(part)

  editingPart.value = part
  isNewPart.value = true
  draft.type = part.type
  draft.mainStats = []
  draft.subStats = []
}

/** 清理编辑态 */
const resetEditing = () => {
  editingPart.value = null
  isNewPart.value = false
  draft.type = "flower"
  draft.mainStats = []
  draft.subStats = []
}

/** 保存：至少一个词条，写回源对象 */
const commitEdit = () => {
  if (!draft.mainStats.length && !draft.subStats.length) {
    ElMessage.warning("请至少选择一个主词条或副词条")
    return
  }

  const target = editingPart.value
  target.type = draft.type
  target.mainStats = [...draft.mainStats]
  target.subStats = [...draft.subStats]
  resetEditing()
  ElMessage.success("已保存")
}

/** 取消：新增项直接丢弃，已有项保持原值 */
const cancelEdit = () => {
  if (isNewPart.value) {
    const index = configData.value.parts.indexOf(editingPart.value)
    if (index >= 0) configData.value.parts.splice(index, 1)
  }
  resetEditing()
}

/** 删除指定部件，并同步退出其编辑态 */
const removePart = (index) => {
  const part = configData.value.parts[index]
  configData.value.parts.splice(index, 1)
  if (editingPart.value === part) resetEditing()
}

/** 切换草稿类型，并清理不再合法的主词条 */
const setDraftType = (type) => {
  if (draft.type === type) return

  draft.type = type
  const available = getAvailableMainStats(type).map((s) => s.value)
  draft.mainStats = draft.mainStats.filter((stat) => available.includes(stat))
}

/** 添加草稿词条（去重） */
const addDraftStat = (field, stat) => {
  if (!draft[field].includes(stat)) draft[field].push(stat)
}

/** 移除草稿词条 */
const removeDraftStat = (field, index) => {
  draft[field].splice(index, 1)
}

/** 重置为默认配置 */
const resetConfig = () => {
  resetEditing()
  configData.value = clone(DEFAULT_CONFIG)
  ElMessage.success("已重置为默认配置 ✨")
}

/** 打开语法预览 */
const openPreview = () => {
  if (!generatedSyntax.value) {
    ElMessage.warning("暂无可生成的语法")
    return
  }
  showPreview.value = true
}

/** 复制语法并关闭弹窗 */
const copyAndClose = async () => {
  await CopyToClipboard(generatedSyntax.value)
  showPreview.value = false
}

/** 切换分类时重置配置并退出编辑态（须置于所有函数定义之后，避免 immediate 回调命中 TDZ） */
watch(
  () => props.active,
  () => {
    resetEditing()
    configData.value = clone(DEFAULT_CONFIG)
    showPreview.value = false
  },
  { immediate: true }
)

/** 标题栏按钮 */
const headerActions = computed(() => [
  { key: "add", title: "添加部件", icon: "+", onClick: addPart },
  { key: "reset", title: "重置", icon: "↺", onClick: resetConfig },
  { key: "primary", title: "查看语法", icon: "👁️", onClick: openPreview }
])
</script>

<style scoped lang="scss">
@import "@scss/panel/panel-shared.scss";

$brand: #3b82f6;
$brand-dark: #2563eb;
$line: #e2e8f0;
$ink: #2d3748;
$muted: #718096;

.config-section {
  background: #ffffff;
  border: 1px solid $line;
  border-radius: 12px;
  padding: 20px 22px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);

  h3 {
    margin: 0 0 6px;
    font-size: 1.2rem;
    font-weight: 700;
    color: $ink;
  }
  .section-hint {
    margin: 0 0 18px;
    font-size: 0.88rem;
    color: $muted;
  }
}

.parts-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 16px;
  align-items: stretch;
}

.part-card {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 16px 18px;
  background: linear-gradient(180deg, #ffffff, #fcfdff);
  border: 1px solid $line;
  border-radius: 12px;
  min-width: 0;
  transition: all 0.2s ease;

  &:hover {
    border-color: $brand;
    box-shadow: 0 6px 16px rgba(59, 130, 246, 0.12);
  }
}

.part-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eef1f5;

  .part-number {
    font-size: 0.95rem;
    font-weight: 700;
    color: $ink;

    /* 部件名称高亮 */
    .part-fullname {
      margin-left: 8px;
      padding: 2px 9px;
      border-radius: 6px;
      font-size: 0.82rem;
      font-style: normal;
      font-weight: 600;
      letter-spacing: 0.02em;
      color: #1d4ed8;
      background: #eff6ff;
      border: 1px solid #dbeafe;
    }
  }
}

.part-count {
  flex: none;
  font-size: 0.76rem;
  color: #94a3b8;
  font-variant-numeric: tabular-nums;
}

/* 底部操作栏：始终固定在卡片最下方 */
.part-actions {
  flex: none;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid #eef1f5;
  display: flex;
  gap: 8px;

  .btn {
    flex: 1;
    justify-content: center;
    padding: 6px 0;
    font-size: 0.8rem;
    border-radius: 8px;
  }
}

.btn-ghost {
  background: #f8fafc;
  color: #475569;
  border: 1px solid #eef1f5;
}

.btn-save {
  background: $brand;
  color: #fff;
}

.btn-danger {
  background: #fff5f5;
  color: #dc2626;
  border: 1px solid #fee2e2;

  &:hover {
    background: #fee2e2;
    filter: none;
  }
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

.add-config-placeholder.relic {
  width: auto;
  height: auto;
  min-height: 120px;
}

.dialog-content {
  padding: 4px 0;
}

.preview-box {
  background: #1a202c;
  padding: 16px 18px;
  border-radius: 10px;
  overflow-x: auto;

  code {
    color: #68d391;
    font-family: "Courier New", monospace;
    font-size: 0.92rem;
    word-break: break-all;
    line-height: 1.7;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn-copy {
  padding: 8px 18px;
  border: 1px solid $brand;
  border-radius: 8px;
  background: #ffffff;
  color: $brand;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover:not(:disabled) {
    background: $brand;
    color: #fff;
  }
  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}

.btn-close {
  padding: 8px 18px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background: #ffffff;
  color: #475569;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: #f1f5f9;
  }
}
</style>
