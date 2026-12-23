<template>
  <PageLoading v-if="isLoading" :loading="isLoading" text="页面加载中"/>
  <div class="home">
    <RestartOverlay ref="restartOverlayRef"/>
    <div class="welcome-card">
      <img class="logo" src="@assets/logo.svg" alt="Logo"/>
      <h2 class="title">{{ currentRoute.meta.title || 'HOME' }}</h2>
      <p class="subtitle">欢迎使用扩展工具</p>
      <el-tooltip v-if="homeStyleTheme" content="主题设置" placement="top">
        <button class="theme-setting-btn" @click="themeDialogVisible = true">
          <el-icon><Setting/></el-icon>
        </button>
      </el-tooltip>

      <!--样式1：卡片分组-->
      <template v-if="themeConfig.switch">
        <FeatureSection
            v-for="group in featureGroup"
            :key="group.title"
            :group="group"
            @activate="handleActivate"
        />
      </template>
      <!--样式2：表格分组-->
      <template v-else>
        <div v-for="entry in tableGroups" :key="entry.group.title" class="table-section">
          <MonitorCard
              v-if="entry.group.children.length > 0"
              v-model:expand="entry.group.expand"
              :main-title="entry.group.title"
              :column="2"
              :button-list="entry.buttons"
          />
        </div>
      </template>
    </div>
    <HomeThemeDialog
        v-model="themeDialogVisible"
        v-model:config="themeConfig"
        @change="handleThemeConfig"
        @expand-change="handleThemeMeanExpandChange"
    />
    <router-view/>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from "vue";
import {Setting} from '@element-plus/icons-vue'
import router from "@router/router";
import {iconAsMapDefault} from "@utils/defaultdata.js";
import {ShowConfirm} from "@utils/global.js";
import MonitorCard from "@component/MonitorCard.vue";
import FeatureSection from "@component/home/FeatureSection.vue";
import HomeThemeDialog from "@component/home/HomeThemeDialog.vue";
import RestartOverlay from "@component/RestartOverlay.vue";
import PageLoading from "@component/PageLoading.vue";
import {dbEdit, dbGetInfo} from "@api/db/db.js";
import {Constants} from "@utils/Constants.js";

const themeConfig = ref({
  id: null,
  switch: true,
  meanExpand: true
})
const homeStyleTheme = ref(import.meta.env.VITE_HOME_STYLE_THEME === 'true')
const themeDialogVisible = ref(false)
let iconAsMap = iconAsMapDefault()

const currentRoute = ref(router.currentRoute)
// 统一管理所有功能项
const featureGroup = ref([]);

async function loadUi() {
  const env_all = ['prod', 'dev'];
  const env_dev = 'dev';
  const order_group_map_json = new Map([
    ['JS扩展功能', {order: 3, env: [...env_all]}],
    ['系统', {order: 1, env: [...env_all]}],
    ['演示', {order: 4, env: [env_dev]}],
    ['配置分析', {order: 2, env: [...env_all]}]
  ]);

  const group_list = new Array();
  let index = 1
  const list = [
    {isSwagger: true, group: "系统", name: 'Swagger 文档入口', value: 'doc.html'},
    {isLink: true, group: "系统", name: 'BGI 仓库', value: 'https://bgi.sh'},
    {name: '退出登录', group: "系统", value: 'Logout'},
    {name: '重启', group: "系统", value: 'Restart'},
  ]

  list.forEach(item => {
    group_list.push({
      group: item?.group || '扩展功能列表',
      isRote: item.isRote || false,
      isLink: item.isLink || false,
      isSwagger: item.isSwagger || false,
      icon: item.icon || iconAsMap.get(item.value),
      name: item.name,
      value: item.value
    });
    index++
  })

  router.getRoutes().filter(route => !route?.meta?.excludeInMenu).forEach(route => {
    group_list.push({
      group: route?.meta?.group || '扩展功能列表',
      isRote: true,
      isLink: false,
      isSwagger: false,
      icon: route?.meta?.icon || iconAsMap.get(route?.name),
      name: route?.meta?.title,
      value: route.path
    });
  });

  const group = [...new Set(group_list.map(item => item?.group).filter(item => item))].sort((a, b) => {
    return (order_group_map_json.get(a).order || 999) - (order_group_map_json.get(b).order || 999)
  });
  group.filter(o => order_group_map_json.get(o).env.includes(import.meta.env.VITE_BASE_ENV)).forEach((groupName) => {
    let groupJson = {
      title: groupName,
      expand: true,
      children: []
    }
    let childIndex = 1
    group_list.filter(item => item.group === groupName).forEach(item => {
      groupJson.children.push({
        id: index,
        position: childIndex % 2 === 1 ? "left" : "right",
        isRote: item.isRote,
        isLink: item.isLink,
        isSwagger: item.isSwagger,
        isUi: (item.isSwagger || item.isRote || item.isLink),
        icon: item.icon || iconAsMap.get(item.value),
        name: item.name,
        value: item.value
      })
      index++
      childIndex++
    })

    featureGroup.value.push(groupJson);
  })

  // 分组默认展开状态跟随主题配置
  featureGroup.value.forEach((group) => {
    if (group.expand !== undefined) {
      group.expand = themeConfig.value.meanExpand
    }
  });
}

// 表格样式的按钮映射（保留原 group 引用以支持 expand 双向绑定）
const tableGroups = computed(() => featureGroup.value.map(group => ({
  group,
  buttons: group.children.map((item, index) => ({
    key: `btn${index}`,
    disabled: false,
    label: item.name,
    icon: item.icon,
    click: () => handleActivate(item),
  })),
})))

// 功能项点击入口：UI 类跳转 / 动作类执行
const handleActivate = (item) => item.isUi ? togo(item) : toClick(item)

const themeConfigKey = Constants.keyJson.themeConfig
const loadThemeConfig = async () => {
  if (!homeStyleTheme.value) return
  const data = await dbGetInfo(themeConfigKey)
  themeConfig.value = {...themeConfig.value, ...(data ? JSON.parse(data.json) : {id: null, switch: true, meanExpand: true})}
}
const handleThemeConfig = async () => {
  const {id} = await dbEdit({
    id: themeConfig.value.id,
    key: themeConfigKey,
    type: themeConfigKey,
    json: JSON.stringify(themeConfig.value)
  })
  themeConfig.value.id = id
}
const handleThemeMeanExpandChange = async () => {
  featureGroup.value.forEach((group) => {
    group.expand = Boolean(themeConfig.value.meanExpand)
  })
  await handleThemeConfig()
}
const isLoading = ref(false)

onMounted(async () => {
  try {
    isLoading.value = true
    await loadUi()
    await loadThemeConfig()
  } catch (error) {
    console.error('页面加载失败:', error);
  } finally {
    isLoading.value = false
  }
})

// 点击跳转
const togo = async (item) => {
  if (item?.isRote) {
    await ShowConfirm(`确定要访问${item.name}吗？`);
    try {
      isLoading.value = true
      await router.push(item.value);
    } catch (error) {
      console.error('路由跳转失败:', error);
    } finally {
      isLoading.value = false
    }
  } else if (item?.isSwagger) {
    const basePath = import.meta.env.VITE_BASE_API_PATH || '/bgi/';
    await ShowConfirm(`确定要访问文档吗？`);
    window.open(`${basePath}${item.value}`, '_blank');
  } else if (item?.isLink) {
    await ShowConfirm(`确定要访问[${item.name}]:${item.value}吗？`);
    window.open(item.value, '_blank');
  }
};
const restartOverlayRef = ref()
const toClick = async (item) => {
  const value = item.value;
  if (value === 'Logout') {
    await ShowConfirm('确定要退出登录吗？');
    const token_name = import.meta.env.VITE_BASE_TOKEN_NAME || 'bgi_tools_token'
    localStorage.removeItem(token_name)
    router.push('/login')
  } else if (value === 'Settings') {
    isLoading.value = true
    await ShowConfirm('确定要前往设置吗？');
    try {
      await router.push('/settings')
    } catch (error) {
      console.error('路由跳转失败:', error);
    } finally {
      isLoading.value = false
    }
  } else if (value === 'Restart') {
    await restartOverlayRef.value?.start()
  } else {
    await ShowConfirm(`确定要前往${item.name}吗？`);
    isLoading.value = true
    try {
      await router.push(value)
    } catch (error) {
      console.error('路由跳转失败:', error);
    } finally {
      isLoading.value = false
    }
  }
}
</script>

<style scoped lang="scss">
@use '@scss/home.scss';

/* 主题设置入口：卡片右上角圆形图标按钮 */
.theme-setting-btn {
  position: absolute;
  top: 18px;
  right: 18px;
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 1px solid rgba(125, 211, 252, 0.35);
  background: rgba(64, 158, 255, 0.12);
  color: #7dd3fc;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    background: rgba(64, 158, 255, 0.22);
    box-shadow: 0 4px 14px rgba(64, 158, 255, 0.35);
    transform: rotate(45deg);
  }
}

.table-section {
  margin: 10px;
}
</style>