<template>
  <el-menu
    :default-active="activeMenu"
    :collapse="appStore.sidebarCollapsed"
    :collapse-transition="false"
    background-color="#304156"
    text-color="#bfcbd9"
    active-text-color="#409eff"
    router
  >
    <template v-for="item in menuList" :key="item.path">
      <el-menu-item v-if="!item.children && !item.meta?.hidden" :index="item.path">
        <el-icon v-if="item.meta?.icon">
          <component :is="item.meta.icon" />
        </el-icon>
        <template #title>
          <span>{{ item.meta?.title }}</span>
        </template>
      </el-menu-item>
      <el-sub-menu v-else-if="item.children && !item.meta?.hidden" :index="item.path">
        <template #title>
          <el-icon v-if="item.meta?.icon">
            <component :is="item.meta.icon" />
          </el-icon>
          <span>{{ item.meta?.title }}</span>
        </template>
        <el-menu-item
          v-for="child in item.children"
          :key="child.path"
          :index="child.path"
          v-show="!child.meta?.hidden"
        >
          <template #title>
            <span>{{ child.meta?.title }}</span>
          </template>
        </el-menu-item>
      </el-sub-menu>
    </template>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/store/app'

const route = useRoute()
const appStore = useAppStore()

const activeMenu = computed(() => route.path)

const menuList = [
  {
    path: '/dashboard',
    meta: { title: 'ダッシュボード', icon: 'Odometer' }
  },
  {
    path: '/dormitory',
    meta: { title: '寮情報管理', icon: 'HomeFilled' }
  },
  {
    path: '/room',
    meta: { title: '部屋情報管理', icon: 'OfficeBuilding' }
  },
  {
    path: '/resident',
    meta: { title: '入居者情報', icon: 'UserFilled' }
  },
  {
    path: '/occupancy',
    meta: { title: '入退寮管理', icon: 'SwitchFilled' }
  },
  {
    path: '/billing',
    meta: { title: '寮費管理', icon: 'Money' }
  },
  {
    path: '/imports',
    meta: { title: 'データインポート', icon: 'Upload' }
  },
  {
    path: '/system',
    meta: { title: 'システム管理', icon: 'Tools' },
    children: [
      { path: '/system/users', meta: { title: 'ユーザー管理' } },
      { path: '/system/roles', meta: { title: 'ロール権限管理' } },
      { path: '/system/audit-logs', meta: { title: '操作ログ' } },
      { path: '/system/settings', meta: { title: 'システム設定' } }
    ]
  }
]
</script>

<style scoped>
.el-menu {
  border-right: none;
}
.el-menu-item, .el-sub-menu__title {
  font-size: 14px;
}
</style>
