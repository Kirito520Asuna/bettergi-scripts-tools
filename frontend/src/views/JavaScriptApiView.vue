<script setup>
import router from "@router/router.js";
import {computed, onMounted, ref} from "vue";
import {Search} from '@element-plus/icons-vue'
import {getHostPrefix} from "@utils/ApiRequest.js";
import {getTokenInfo} from "@api/auth/token.js";
import Fixed from "@component/Fixed.vue";
import ApiGroupCard from "@component/js-api/ApiGroupCard.vue";
import ApiGroupDialog from "@component/js-api/ApiGroupDialog.vue";
import {ShowConfirm} from "@utils/global.js";

const currentRoute = ref(router.currentRoute)
const hostPrefix = getHostPrefix();
const JsApiList = ref([])
const expandMode = ref('dialog'/*click,dialog*/)

onMounted(async () => {
  const response = await getTokenInfo()
  let tokenInfo = {
    name: undefined,
    value: undefined,
  }
  if (response.code === 200) {
    tokenInfo.name = response.data.name || '';
    tokenInfo.value = response.data.value || '';
  }
  let token = (tokenInfo?.name && tokenInfo?.value) ? tokenInfo?.name + "=" + tokenInfo?.value : "未设置,如需请前往设置配置";
  const autoPlanJsUrl = 'https://bgi.sh/?type=js&path=AutoPlan'
  const auto_plan_json = {
    name: "自动体力计划API",
    list: [
      {
        name: '体力计划JS',
        auth_copy: false,
        value: autoPlanJsUrl,
        click: async (value) => {
          await ShowConfirm('确定前往bgi仓库订阅体力计划JS吗？');
          window.open(value, '_blank');
        }
      },
      {
        name: '拉取配置API',
        auth_copy: true,
        value: hostPrefix + 'auto/plan/json',
      },
      {
        name: '推送秘境常量API',
        auth_copy: true,
        value: hostPrefix + 'auto/plan/domain/json/all',
      },
      {
        name: '推送国家常量API',
        auth_copy: true,
        value: hostPrefix + 'auto/plan/country/json/all',
      },
      {
        name: '推送Boss常量API',
        auth_copy: true,
        value: hostPrefix + 'auto/plan/boss/json/all',
      },
      {
        name: '授权Token',
        auth_copy: true,
        value: token,
        to: {
          text: '前往设置',
          desc: '点击前往设置授权Token',
          value: 'settings',
          click: async (value) => {
            await ShowConfirm('确定前往设置吗？');
            router.push({name: value})
          }
        }
      },
    ]
  };
  JsApiList.value.push(auto_plan_json)
  const toolJsUrl = 'https://bgi.sh/?type=js&path=FullyAutoAndSemiAutoTools'
  let auto_tool_json = {
    name: "全自动或半自动工具箱API",
    list: [
      {
        name: '全自动或半自动工具箱JS',
        auth_copy: false,
        value: toolJsUrl,
        click: async (value) => {
          await ShowConfirm('确定前往bgi仓库订阅全自动或半自动工具箱JS吗？');
          window.open(value, '_blank');
        }
      },
      {
        name: "CD算法API",
        auth_copy: true,
        value: hostPrefix + "cron/next-timestamp/all",
      }
    ]
  };
  JsApiList.value.push(auto_tool_json)

})

const searchKeyword = ref('')
const filteredGroups = computed(() => {
  if (!searchKeyword.value.trim()) {
    return JsApiList.value
  }
  const keyword = searchKeyword.value.toLowerCase()
  return JsApiList.value.filter(group =>
      group.name.toLowerCase().includes(keyword)
  )
})

const expandedGroups = ref(new Set())
const dialogVisible = ref(false)
const currentGroup = ref(null)

const toggleGroup = (idx, group) => {
  if (expandMode.value === 'click') {
    if (expandedGroups.value.has(idx)) {
      expandedGroups.value.delete(idx)
    } else {
      expandedGroups.value.add(idx)
    }
  } else {
    currentGroup.value = group
    dialogVisible.value = true
  }
}

const isExpanded = (idx) => {
  return expandedGroups.value.has(idx)
}

const handleExpandModeChange = (mode) => {
  expandMode.value = mode
  expandedGroups.value.clear()
}

</script>

<template>
  <div class="home">
    <div class="container">
      <div class="header-section">
        <h2 class="title">{{ currentRoute.meta.title }}</h2>
        <p class="subtitle">快速访问和管理脚本接口</p>

        <div class="controls-box">
          <div class="search-box">
            <el-input
                v-model="searchKeyword"
                placeholder="搜索 API 分组名称..."
                :prefix-icon="Search"
                clearable
                class="search-input"
            />
          </div>

          <div class="mode-switch">
            <el-radio-group v-model="expandMode" @change="handleExpandModeChange" size="small">
              <el-radio-button label="click">点击展开</el-radio-button>
              <el-radio-button label="dialog">弹窗查看</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </div>

      <div class="api-groups">
        <ApiGroupCard
            v-for="(group, idx) in filteredGroups"
            :key="idx"
            :group="group"
            :expand-mode="expandMode"
            :expanded="isExpanded(idx)"
            @toggle="toggleGroup(idx, group)"
        />

        <div v-if="filteredGroups.length === 0" class="no-result">
          <el-empty description="未找到匹配的 API 分组" :image-size="120"/>
        </div>
      </div>
    </div>

    <ApiGroupDialog v-model="dialogVisible" :group="currentGroup"/>
    <Fixed/>
  </div>
</template>

<style scoped lang="scss">
.container {
  width: 80vw;
  height: 80vh;
  background: rgba(16, 19, 26, 0.88);
  backdrop-filter: blur(24px) saturate(1.4);
  -webkit-backdrop-filter: blur(24px) saturate(1.4);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: 0 24px 72px rgba(0, 0, 0, 0.4),
  inset 0 0 0 1px rgba(255, 255, 255, 0.08);
  padding: 40px;
  overflow-y: auto;
  position: relative;
  scrollbar-width: none;
  -ms-overflow-style: none;

  &::-webkit-scrollbar {
    display: none;
  }

  &::before {
    width: 80vw;
    height: 80vh;
    content: '';
    position: absolute;
    top: -2px;
    left: -2px;
    right: -2px;
    bottom: -2px;
    background: linear-gradient(45deg, #fbfdfb, #959191, #00ccff, #faa76c);
    border-radius: 26px;
    z-index: -1;
    opacity: 0.18;
    filter: blur(20px);
  }
}

.header-section {
  text-align: center;
  margin-bottom: 30px;
}

/* 标题沿用全局 .title 渐变字（main.scss），此处不再覆盖 */

.subtitle {
  color: rgba(255, 255, 255, 0.75);
  font-size: 1.1rem;
  margin: 0 0 20px 0;
}

.controls-box {
  display: flex;
  gap: 16px;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
}

.search-box {
  flex: 1;
  max-width: 500px;
  min-width: 280px;
}

.search-input {
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.06);
    box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.15) inset;
    border-radius: 12px;
    padding: 12px 16px;
  }

  :deep(.el-input__inner) {
    font-size: 1rem;
    color: #e5e7eb;

    &::placeholder {
      color: #6b7280;
    }
  }

  :deep(.el-input__prefix .el-icon) {
    color: #9ca3af;
  }
}

.mode-switch {
  flex-shrink: 0;

  :deep(.el-radio-button__inner) {
    background: rgba(255, 255, 255, 0.06);
    border-color: rgba(255, 255, 255, 0.15);
    color: #d1d5db;
    box-shadow: -1px 0 0 0 rgba(255, 255, 255, 0.15);
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: #409eff;
    border-color: #409eff;
    color: #fff;
    box-shadow: -1px 0 0 0 #409eff;
  }
}

.api-groups {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(380px, 1fr));
  gap: 20px;
  max-height: calc(100% - 180px);
  overflow-y: auto;
  padding-right: 10px;
  scrollbar-width: none;
  -ms-overflow-style: none;

  &::-webkit-scrollbar {
    display: none;
  }
}

.no-result {
  padding: 60px 0;
  text-align: center;

  :deep(.el-empty__description p) {
    color: #9ca3af;
  }
}
</style>