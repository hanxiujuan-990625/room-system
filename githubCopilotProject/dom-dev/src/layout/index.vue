<template>
  <el-container style="height: 100vh">
    <el-aside :width="sidebarWidth" class="aside-container">
      <div class="logo-area">
        <span v-if="!appStore.sidebarCollapsed" class="logo-text">寮管理システム</span>
        <span v-else class="logo-text logo-small">寮</span>
      </div>
      <Sidebar />
    </el-aside>
    <el-container>
      <el-header class="header-container">
        <Navbar />
      </el-header>
      <el-main class="main-container">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useAppStore } from '@/store/app'
import Sidebar from './Sidebar.vue'
import Navbar from './Navbar.vue'

const appStore = useAppStore()
const sidebarWidth = computed(() => appStore.sidebarCollapsed ? '64px' : '220px')
</script>

<style scoped>
.aside-container {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4a;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  white-space: nowrap;
}

.logo-small {
  font-size: 22px;
}

.header-container {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
  display: flex;
  align-items: center;
  height: 60px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.main-container {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
