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
      <!-- 外层结构遍历 -->
      <!--样式1-->
      <div v-if="themeConfig.switch" v-for="group in featureGroup" :key="group.title" class="feature-section">
        <h3 class="section-title" v-if="group.children.length > 0">{{ group.title }}</h3>
        <div class="feature-container">
          <!-- 左侧功能列表 -->
          <div class="feature-column">
            <div
                v-for="item in getItemsByPosition(group.children, 'left')"
                :key="item.id"
                :style="{ backgroundColor: buttonBackgrounds[item.id] }"
                :class="['feature-item', getItemClass(item)]"
            >
              <!--              <span class="icon">{{ getIcon(item) }}</span>-->
              <span v-html="getIcon(item)" class="icon"></span>
              <button class="name" v-if="item.isUi" @click="togo(item)"
              >
                {{ item.name }}
              </button>
              <button class="name" v-else @click="toClick(item)"
              >{{ item.name }}
              </button>
            </div>
          </div>

          <!-- 右侧功能列表 -->
          <div class="feature-column">
            <div
                v-for="item in getItemsByPosition(group.children, 'right')"
                :key="item.id"
                :style="{ backgroundColor: buttonBackgrounds[item.id] }"
                :class="['feature-item', getItemClass(item)]"
            >
              <!--              <span class="icon">{{ getIcon(item) }}</span>-->
              <span v-html="getIcon(item)" class="icon"></span>
              <button class="name" v-if="item.isUi" @click="togo(item)"
              >{{ item.name }}
              </button>
              <button class="name" v-else @click="toClick(item)"
              >{{ item.name }}
              </button>
            </div>
          </div>
        </div>
      </div>
      <!--样式2-->
      <div v-else v-for="group in featureGroup" style="margin: 10px">
        <MonitorCard v-if="group.children.length > 0" v-model:expand="group.expand" :main-title="group.title"
                     :column="2" :button-list="group.children.map((item,index) =>{
            let data={
                name: item.name,
                isUi: item.isUi,
                isRote: item.isRote,
                isLink: item.isLink,
                isSwagger: item.isSwagger,
                value: item.value
              }
             function handleClick() { data.isUi ? togo(data) :toClick(data) }
          return {
              key: `btn${index}`,
              disabled: false,
              label: item.name,
              icon: item.icon,
              click: () =>  handleClick()
            }
        }).filter(Boolean)"/>
      </div>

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
import {ref, onMounted} from "vue";
import {Setting} from '@element-plus/icons-vue'
import router from "@router/router";
import {iconAsMapDefault} from "@utils/defaultdata.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {ShowConfirm} from "@utils/global.js";
import MonitorCard from "./component/MonitorCard.vue";
import HomeThemeDialog from "@component/home/HomeThemeDialog.vue";
import RestartOverlay from "@component/RestartOverlay.vue";
import {dbEdit, dbGetInfo} from "../api/db/db.js";
import PageLoading from "./component/PageLoading.vue";
// const switchTheme = ref(true)
// const themeMeanExpand = ref(true)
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
// 存储每个按钮的随机背景色
const buttonBackgrounds = ref({});

// 生成随机浅色函数
const getRandomLightColor = () => {
  const r = Math.floor(Math.random() * 106) + 150; // 150-255
  const g = Math.floor(Math.random() * 106) + 150; // 150-255
  const b = Math.floor(Math.random() * 106) + 150; // 150-255
  return `rgb(${r}, ${g}, ${b})`;
};
const lightColors = [
  '#f8d7da',
  '#d1ecf1',
  'rgba(116,181,181,0.56)',
  '#e1c7ba',
  'rgba(255,141,195,0.54)',
  '#ced4da',
];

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
    // {isLink: true, name: 'API 调试链接', value: 'API 调试链接'},
    {isSwagger: true, group: "系统", name: 'Swagger 文档入口', value: 'doc.html'},
    {isLink: true, group: "系统", name: 'BGI 仓库', value: 'https://bgi.sh'},
    // {isRote: true, name: '路由管理面板', value: '路由管理面板'},
    {name: '退出登录', group: "系统", value: 'Logout'},
    {name: '重启', group: "系统", value: 'Restart'},
    // {name: '设置', group: "系统", value: 'Settings'},
    // {name: '日志', group: "系统", value: 'Logs'},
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
  // console.log('group_list:'+JSON.stringify(group_list))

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


  // 初始化按钮背景色
  let colorIndex = 0;

  featureGroup.value.forEach((group) => {
    if (group.expand !== undefined) {
      group.expand = themeConfig.value.meanExpand
    }
    group.children.forEach((item) => {
      buttonBackgrounds.value[item.id] = lightColors[colorIndex % lightColors.length];
      colorIndex++;
    });
  });
}

const themeConfigKey = 'themeConfig'
const loadThemeConfig = async () => {
  if (!homeStyleTheme.value) return
  // console.log('loadThemeConfig')
  const data = await dbGetInfo(themeConfigKey)
  // console.log('loadThemeConfig data:' + data)
  themeConfig.value = data ? JSON.parse(data.json) : {id: null, switch: true, meanExpand: true}
}
const handleThemeConfig = async () => {
  // console.log('handleThemeConfig')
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
// 获取图标
const getIcon = (item) => {
  // 优先使用 meta.icon，没有则根据类型给默认 emoji
  let rawIcon = item?.icon;
  if (rawIcon) {
    // 字符串处理
    if (typeof rawIcon === "string") {
      const trimmed = rawIcon.trim();
      // 如果是 img 字符串
      if (trimmed.trim().startsWith('<img')) {
        return trimmed.trim() // 直接返回字符串
      }
      // 如果是 PNG 图片路径或 Base64 数据
      if (trimmed.endsWith('.png') || trimmed.endsWith('.jpg') || trimmed.startsWith('data:image/png')) {
        return `<img src="${trimmed}" class="icon-png" />`;
      }
      // 如果是 SVG 字符串
      if (trimmed.trim().startsWith('<svg')) {
        return trimmed.trim() // 直接返回字符串
      }
      // 优先级 2：从 iconMap 中根据别名查找（新加的部分）
      const alias = item?.icon; // 假设别名放在 meta.iconAlias，或用 key/name
      if (alias && iconAsMap.has(trimmed)) {
        const svgOrEmoji = iconAsMap.get(trimmed);

        // 如果是 SVG 字符串
        if (typeof svgOrEmoji === "string" && svgOrEmoji.trim().startsWith("<svg")) {
          return svgOrEmoji.trim() // 直接返回字符串
        }
        // 如果是 emoji 或其他字符串
        return svgOrEmoji;
      }
    }
    return rawIcon;
  }
  rawIcon = item.isLink ? "🔗" : item.isSwagger ? "📖" : item.isRote ? "🚀" : "";
  // 其他情况兜底（比如传了奇怪的东西）
  return rawIcon;
};
// 获取样式类
const getItemClass = (item) => {
  return {
    "link-item": item.isLink,
    "swagger-item": item.isSwagger,
    "routes-item": item.isRote,
  };
};
// 根据 position 分组
const getItemsByPosition = (featureGroup, position) => {
  return featureGroup.filter((item) => item.position === position);
};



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
// const RestartClick = ref(false)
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
    // await restart(RestartClick)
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
  border: 1px solid rgba(52, 152, 219, 0.35);
  background: rgba(52, 152, 219, 0.12);
  color: #3498db;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    background: rgba(52, 152, 219, 0.22);
    box-shadow: 0 4px 14px rgba(52, 152, 219, 0.35);
    transform: rotate(45deg);
  }
}
</style>


