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
            >
              <div class="part-header">
                <span class="part-number">
                  部件 {{ partIndex + 1 }}
                  <em class="part-fullname">{{ getPartFullName(part.type) }}</em>
                </span>
                <span class="part-count">
                  主 {{ part.mainStats.length }} · 副 {{ part.subStats.length }}
                </span>
              </div>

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
                <button class="btn btn-ghost" @click="openEdit(part)">编辑</button>
                <button class="btn btn-danger" @click="removePart(partIndex)">删除</button>
              </div>
            </div>

            <div key="add-part-placeholder" class="add-config-placeholder relic" @click="openAdd">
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

    <!-- 部件编辑/新增弹窗：草稿保存才写回/入列，取消直接丢弃 -->
    <RelicPartDialog
      v-if="draft"
      v-model="showEdit"
      :draft="draft"
      :is-new="isNewPart"
      :relic-types="relicTypes"
      :all-stats="allStats"
      :element-damage-types="elementDamageTypes"
      @save="saveEdit"
    />
  </div>
</template>

<script setup>
import { ref, computed, watch } from "vue"
import { ElMessage } from "element-plus"
import { CopyToClipboard } from "@utils/local.js"
import PanelHeader from "./PanelHeader.vue"
import RelicPartDialog from "./RelicPartDialog.vue"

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

/** 编辑/新增弹窗显隐 */
const showEdit = ref(false)
/** 当前编辑的部件引用（按引用判定，增删不会错位） */
const editingPart = ref(null)
/** 编辑对象是否为本次新增（保存时才入列） */
const isNewPart = ref(false)
/** 编辑草稿：弹窗内直改，保存时才写回/入列，取消直接丢弃 */
const draft = ref(null)

const parts = computed(() => configData.value.parts)

/** 词条显示名 */
const statLabel = (statValue) => allStats.find((s) => s.value === statValue)?.label ?? statValue

/** 部件语法符号 */
const getPartSymbol = (type) => relicTypes.find((t) => t.value === type)?.label ?? type

/** 部件全称 */
const getPartFullName = (type) => relicTypes.find((t) => t.value === type)?.fullName ?? type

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

/** 打开编辑弹窗：深拷贝草稿 */
const openEdit = (part) => {
  editingPart.value = part
  isNewPart.value = false
  draft.value = clone(part)
  showEdit.value = true
}

/** 打开新增弹窗：空白草稿，保存时才入列 */
const openAdd = () => {
  editingPart.value = null
  isNewPart.value = true
  draft.value = { type: "flower", mainStats: [], subStats: [] }
  showEdit.value = true
}

/** 关闭弹窗并清理草稿 */
const closeEdit = () => {
  showEdit.value = false
  draft.value = null
  editingPart.value = null
  isNewPart.value = false
}

/** 弹窗保存：新增入列，编辑写回源对象 */
const saveEdit = () => {
  if (isNewPart.value) configData.value.parts.push(draft.value)
  else Object.assign(editingPart.value, draft.value)
  closeEdit()
  ElMessage.success("已保存")
}

/** 删除指定部件 */
const removePart = (index) => {
  configData.value.parts.splice(index, 1)
}

/** 重置为默认配置 */
const resetConfig = () => {
  closeEdit()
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

/** 切换分类时重置配置并关闭编辑弹窗（须置于所有函数定义之后，避免 immediate 回调命中 TDZ） */
watch(
  () => props.active,
  () => {
    closeEdit()
    configData.value = clone(DEFAULT_CONFIG)
    showPreview.value = false
  },
  { immediate: true }
)

/** 标题栏按钮 */
const headerActions = computed(() => [
  { key: "add", title: "添加部件", icon: "+", onClick: openAdd },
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

.empty-hint {
  font-size: 0.82rem;
  font-style: italic;
  color: #a0aec0;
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
