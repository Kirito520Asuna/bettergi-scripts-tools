<template>
  <div class="config-item">
    <el-checkbox
        :model-value="selected"
        @update:model-value="(val) => emit('select', val)"
        v-if="multiSelectEnabled"
    ></el-checkbox>
    <h3>#{{ index }} 配置</h3>
    <hr/>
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
        <div class="view-group full-row" v-if="config.autoStygianOnslaught?.specifyResinUse">
          <label>树脂使用顺序：</label>
          <div class="view-value">{{ stygianPhysicalText }}</div>
        </div>
      </template>

      <!-- Boss 摘要 -->
      <template v-else-if="config.runType === runTypes[3]">
        <div class="view-group inline-row">
          <label>Boss 名称：</label>
          <div class="view-value">{{ config.autoBoss?.bossName || '未选择' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>队伍名称：</label>
          <div class="view-value">{{ config.autoBoss?.teamName || '默认队伍' }}</div>
        </div>
        <div class="view-group inline-row">
          <label>讨伐次数：</label>
          <div class="view-value">
            {{ config.autoBoss?.specifyRunCount ? (config.autoBoss?.runCount ?? 1) + ' 次' : '刷至树脂耗尽' }}
          </div>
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

/* 配置项卡片：点击空白区进入编辑弹窗 */
.config-item {
  max-width: 300px;
  cursor: pointer;
  background: linear-gradient(135deg, #b6b2b6, #91dcd6);
  border: 1px solid #b9bcc6;
  border-radius: 12px;
  padding: 10px;
  margin-bottom: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  /* 禁止超出框限制*/
  overflow: visible;

  display: flex;
  flex-direction: column;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
    /*选中时 卡片变边框环绕亮色*/
    border: 4px solid #409eff;
  }

  /* 配置标题 */
  h3 {
    margin-top: 0;
    color: #333;
    font-size: 1rem;
  }
}

.config-item {
  position: relative;
  border-left: 3px solid transparent;
  transition: all 0.3s ease;

  &:hover {
    border-left-color: #409eff;
  }
}

/* 展示态只读行：label + 白色值盒（沿用编辑态输入框观感） */
/* 展示态只读行：压缩高度，仅展示，不占用大量页面空间 */
.view-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 4px 8px; // 行间距、列间距
  width: 100%;

  // 窄屏自动切回单列
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 3px 0;
  }

  .view-group {
    &.full-row {
      grid-column: 1 / -1;
    }
    &.full-inline-row {
      grid-column: 1 / -1; /* 跨满两列 */
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 6px;
      label {
        display: inline;
        margin-bottom: 0;
        flex-shrink: 0;
      }
      .view-value {
        flex: 1;
      }
    }
    // ===== 新增 inline‑row：label 和 value 同行（用于执行顺序）=====
    &.inline-row {
      display: flex;
      flex-direction: row;
      align-items: center;
      gap: 6px;
      label {
        display: inline;
        margin-bottom: 0;
        flex-shrink: 0;
      }
      .view-value {
        flex: 1;
      }
    }
    margin-bottom: 0; // 放到 grid 里，取消原来的 margin-bottom，交给 gap 控制
    label {
      display: block;
      font-size: 0.8rem;
      color: #606266;
      margin-bottom: 2px;
      line-height: 1.2;
    }
    .view-value {
      padding: 3px 8px;
      border: 1px solid #dcdfe6;
      border-radius: 4px;
      background: #fff;
      color: #333;
      font-size: 0.85rem;
      min-height: unset;
      height: auto;
      display: flex;
      align-items: center;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }


}

/* 状态徽章：沿用开关药丸观感的静态 chip */
.view-badges {
  // 徽章栏：单独占满整行，跨两列
  &.full-row {
    grid-column: 1 / -1;
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 0;
    flex-wrap: wrap;
  }
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;

  .view-badge {
    padding: 2px 10px;
    border-radius: 999px;
    background: #787878;
    color: #ffffff;
    font-size: 12px;
    font-weight: 600;

    &.on {
      background: #3b82f6;
    }
  }
}

/* 配置按钮容器 - 均匀分布 */
.config-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  margin-top: auto;
  padding: 8px 0;

  /* 两按钮均分卡片宽度 */
  .btn {
    flex: 1;
    min-width: 120px;
    text-align: center;
  }
}

.btn.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn.btn-submit {
  background-color: #18c3e8;
  color: #000000;
  padding: 10px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn.danger {
  background-color: #e19025;
  color: #000000;
  padding: 10px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  border: none;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn.danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn.danger:hover {
  background: #c0392b;
  transform: scale(1.05);
}

/* 响应式设计 */
/* 响应式设计 */
@media (max-width: 768px) {
  .view-group {
    margin-bottom: 3px;
    label {
      font-size: 0.78rem;
    }
    .view-value {
      padding: 2px 6px;
      font-size: 0.8rem;
    }
  }
}
@media (max-width: 480px) {
  .view-group {
    margin-bottom: 2px;
    label {
      font-size: 0.75rem;
    }
    .view-value {
      padding: 2px 5px;
      font-size: 0.78rem;
    }
  }
}
</style>
