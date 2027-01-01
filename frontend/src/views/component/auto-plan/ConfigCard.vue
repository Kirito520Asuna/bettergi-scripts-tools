<template>
  <div class="config-item">
    <el-checkbox
        :model-value="selected"
        @update:model-value="(val) => emit('select', val)"
        v-if="multiSelectEnabled"
    ></el-checkbox>
    <h3>#{{ index }} 配置</h3>
    <hr />
    <div class="view-grid">
      <!-- 展示态：只读摘要，编辑走弹窗 -->
      <div class="view-group inline-row">
        <label>执行顺序：</label>
        <div class="view-value narrow">{{ config.order }}</div>
      </div>
      <div class="view-badges full-row">
        <span class="view-badge" :class="{ on: config.enable }">{{ config.enable ? '启用计划' : '忽略计划' }}</span>
        <span class="view-badge" :class="{ on: config.record }">{{ config.record ? '记录计划' : '忽略记录' }}</span>
        <span class="view-badge" :class="{ on: config.cultivate }">{{ config.cultivate ? '培养计划' : '日常计划' }}</span>
      </div>
      <div class="view-group full-inline-row">
        <label>执行日：</label>
        <div class="view-value">
          {{ config.days?.length > 0 ? (config.dayName || '已选择 ' + config.days.length + ' 天') : '每天执行' }}
        </div>
      </div>
      <div class="view-group inline-row">
        <label>执行类型：</label>
        <div class="view-value">{{ config.runType || '未选择' }}</div>
      </div>
      <!-- 秘境摘要 -->
      <template v-if="config.runType === runTypes[0]">
        <div class="view-group inline-row">
          <label>秘境类型：</label>
          <div class="view-value">{{ config.selectedType || '未选择' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>秘境：</label>
          <div class="view-value">{{ config.autoDomain?.domainName || '未选择' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>队伍名称：</label>
          <div class="view-value">{{ config.autoDomain?.partyName || '默认队伍' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>副本轮数：</label>
          <div class="view-value narrow">{{ config.autoDomain?.domainRoundNum ?? 1 }}</div>
        </div>
        <div class="view-group full-row">
          <label>树脂使用顺序：</label>
          <div class="view-value">{{ domainPhysicalText }}</div>
        </div>
      </template>
      <!-- 地脉摘要 -->
      <template v-else-if="config.runType === runTypes[1]">
        <div class="view-group inline-row">
          <label>地脉类型：</label>
          <div class="view-value">{{ config.autoLeyLineOutcrop?.leyLineOutcropType || '未选择' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>国家/地区：</label>
          <div class="view-value">{{ config.autoLeyLineOutcrop?.country || '未选择' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>刷取次数：</label>
          <div class="view-value narrow">{{ config.autoLeyLineOutcrop?.count ?? 1 }}</div>
        </div>
        <div class="view-group inline-row">
          <label>使用队伍：</label>
          <div class="view-value">{{ config.autoLeyLineOutcrop?.team || '默认队伍' }}</div>
        </div>
        <div class="view-group inline-row" v-if="config.autoLeyLineOutcrop?.friendshipTeam">
          <label>好感队伍：</label>
          <div class="view-value">{{ config.autoLeyLineOutcrop.friendshipTeam }}</div>
        </div>
      </template>
      <!-- 幽境摘要 -->
      <template v-else-if="config.runType === runTypes[2]">
        <div class="view-group inline-row">
          <label>队伍名称：</label>
          <div class="view-value">{{ config.autoStygianOnslaught?.fightTeamName || '默认队伍' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>刷取战场：</label>
          <div class="view-value">{{ bossNumText }}</div>
        </div>
        <div class="view-group full-inline-row" v-if="config.autoStygianOnslaught?.specifyResinUse">
          <label>树脂使用顺序：</label>
          <div class="view-value">{{ stygianPhysicalText }}</div>
        </div>
      </template>
      <!-- Boss 摘要 -->
      <template v-else-if="config.runType === runTypes[3]">
        <div class="view-group inline-row">
          <label>讨伐次数：</label>
          <div class="view-value">
            {{ config.autoBoss?.specifyRunCount ? (config.autoBoss?.runCount ?? 1) + ' 次' : '刷至树脂耗尽' }}
          </div>
        </div>
        <div class="view-group full-inline-row">
          <label>Boss 名称：</label>
          <div class="view-value">{{ config.autoBoss?.bossName || '未选择' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>队伍名称：</label>
          <div class="view-value">{{ config.autoBoss?.teamName || '默认队伍' }}</div>
        </div>
      </template>
    </div>
    <div class="config-btn">
      <button class="btn danger" @click="emit('remove')">🗑️ 删除</button>
      <button class="btn btn-submit" @click="emit('copy')">拷贝一份</button>
    </div>
  </div>
</template>
<script setup>
import {computed} from 'vue'
const props = defineProps({
  /** 单条计划配置（reactive 对象，展示态只读） */
  config: {type: Object, required: true},
  /** 列表下标（仅展示用） */
  index: {type: Number, default: 0},
  /** 执行类型列表 */
  runTypes: {type: Array, default: () => []},
  /** 是否处于多选模式 */
  multiSelectEnabled: {type: Boolean, default: false},
  /** 当前配置是否被选中 */
  selected: {type: Boolean, default: false},
})
const emit = defineEmits(['select', 'remove', 'copy'])
/** 秘境树脂使用顺序摘要 */
const domainPhysicalText = computed(() =>
    props.config.autoDomain?.physical?.filter(p => p.open).map(p => p.name).join(' → ') || '未选择'
)
/** 幽境自定义树脂使用顺序摘要 */
const stygianPhysicalText = computed(() =>
    props.config.autoStygianOnslaught?.physical?.filter(p => p.open).map(p => p.name + p.count + '次').join(' → ') || '未选择'
)
/** 幽境战场编号文案 */
const bossNumText = computed(() =>
    ({1: '战场一', 2: '战场二', 3: '战场三'})[props.config.autoStygianOnslaught?.bossNum] || '未指定'
)
</script>
<style scoped lang="scss">
@use '@scss/common/common-theme' as *;
@include common-view-grid;
@include common-view-badges;
/* 隐藏所有滚动条，但保持可滚动功能 */
* {
  -ms-overflow-style: none !important;
  scrollbar-width: none !important;
}
*::-webkit-scrollbar {
  display: none !important;
  width: 0 !important;
  height: 0 !important;
}
/* 配置项卡片：压缩内边距，美化 */
.config-item {
  max-width: 300px;
  cursor: pointer;
  background: linear-gradient(135deg, #b6b2b6, #91dcd6);
  border: 1px solid #b9bcc6;
  border-radius: 10px;
  padding: 8px;
  margin-bottom: 8px;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.24s ease, box-shadow 0.24s ease;
  overflow: visible;
  display: flex;
  flex-direction: column;

  h3 {
    margin: 0 0 4px;
    color: #333;
    font-size: 0.92rem;
  }
  hr {
    margin: 4px 0 6px;
    border: none;
    border-top: 1px solid #ccc;
  }

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 3px 14px rgba(0, 0, 0, 0.12);
    border: 3px solid #409eff;
  }
}

.config-item {
  position: relative;
  border-left: 3px solid transparent;
  transition: all 0.24s ease;
  &:hover {
    border-left-color: #409eff;
  }
}

/*
.view-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 3px 6px;
  width: 100%;

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 2px 0;
  }

  .view-group {
    margin-bottom: 0;

    label {
      display: block;
      font-size: 0.78rem;
      color: #1d4ed8;
      font-weight: 700;
      margin-bottom: 1px;
      line-height: 1.2;
      flex-shrink: 0;
    }

    .view-value {
      padding: 2px 7px;
      !* 边框改柔和灰蓝，替代生硬#dcdfe6 *!
      border: 1px solid #cbd5e1;
      border-radius: 5px;
      background: #f8fafc; !* 不是纯白，浅灰底色，层次感更强 *!
      color: #1e293b;
      font-size: 0.82rem;
      min-height: unset;
      height: auto;
      display: flex;
      align-items: center;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      !* 微弱内阴影，模拟只读输入框质感 *!
      box-shadow: inset 0 1px 2px rgba(0,0,0,0.04);
      transition: background 0.2s ease;

      &:hover {
        background: #ffffff;
      }

      &.narrow {
        width: 40%;
      }
    }

    &.full-row {
      grid-column: 1 / -1;
    }

    &.full-inline-row {
      grid-column: 1 / -1;
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 5px;
      label {
        display: inline;
        margin-bottom: 0;
      }
      .view-value {
        flex: 1;
      }
    }

    &.inline-row {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 5px;
      label {
        display: inline;
        margin-bottom: 0;
      }
      .view-value {
        flex: 1;
      }
    }
  }
}*/
/* 状态徽章 */
/*.view-badges {
  &.full-row {
    grid-column: 1 / -1;
    display: flex;
    align-items: center;
    gap: 5px;
    margin-bottom: 0;
    flex-wrap: wrap;
  }
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 4px;
  flex-wrap: wrap;

  .view-badge {
    padding: 1px 8px;
    border-radius: 999px;
    background: #787878;
    color: #ffffff;
    font-size: 11px;
    font-weight: 500;
    &.on {
      background: #3b82f6;
    }
  }
}*/

/* 按钮容器，压缩高度 */
.config-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 6px;
  margin-top: auto;
  padding: 6px 0 2px;

  .btn {
    flex: 1;
    min-width: 100px;
    text-align: center;
  }
}

.btn.btn-submit {
  background-color: #18c3e8;
  color: #000000;
  padding: 6px 10px;
  border-radius: 7px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  font-size: 0.8rem;
  transition: all 0.24s ease;
  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.14);
  }
}

.btn.danger {
  background-color: #e19025;
  color: #000000;
  padding: 6px 10px;
  border-radius: 7px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  font-size: 0.8rem;
  transition: all 0.24s ease;
  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.14);
    background: #c0392b;
    transform: scale(1.03);
  }
}
/*
!* 移动端：移除多余margin‑bottom，grid已经控制间距 *!
@media (max-width: 768px) {
  .view-group {
    margin-bottom: 0;
    label {
      font-size: 0.76rem;
    }
    .view-value {
      padding: 2px 6px;
      font-size: 0.8rem;
    }
  }
}
@media (max-width: 480px) {
  .view-group {
    margin-bottom: 0;
    label {
      font-size: 0.74rem;
    }
    .view-value {
      padding: 2px 5px;
      font-size: 0.78rem;
    }
  }
}*/
</style>
