<template>
  <div>
    <div class="page-title">システム設定</div>

    <el-card>
      <el-form :model="settings" label-width="200px" v-loading="loading">
        <el-form-item label="システム名称">
          <el-input v-model="settings['system.name']" style="max-width: 400px;" />
          <div style="font-size:12px; color:#909399; margin-top:4px;">システムの表示名称を設定します</div>
        </el-form-item>
        <el-form-item label="デフォルト単価(¥/㎡)">
          <el-input-number v-model="settings['fee.default_unit_price']" :min="0" :precision="2" :step="100" style="width: 200px;" />
          <div style="font-size:12px; color:#909399; margin-top:4px;">寮費計算時の1㎡あたりのデフォルト単価です</div>
        </el-form-item>
        <el-form-item label="インポート最大ファイルサイズ(MB)">
          <el-input-number v-model="settings['import.max_file_size']" :min="1" :max="100" style="width: 200px;" />
          <div style="font-size:12px; color:#909399; margin-top:4px;">データインポート時にアップロード可能な最大ファイルサイズ</div>
        </el-form-item>
        <el-form-item label="自動バックアップ">
          <el-switch v-model="settings['backup.enabled']" :active-value="true" :inactive-value="false" />
          <div style="font-size:12px; color:#909399; margin-top:4px;">システムデータの自動バックアップを有効にします</div>
        </el-form-item>
        <el-form-item label="バックアップ保存日数">
          <el-input-number v-model="settings['backup.retention_days']" :min="1" :max="365" style="width: 200px;" />
          <div style="font-size:12px; color:#909399; margin-top:4px;">自動バックアップを保持する日数です</div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
          <el-button @click="fetchSettings">リセット</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSettings, updateSetting } from '@/api/system'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const settings = reactive({
  'system.name': '寮管理システム',
  'fee.default_unit_price': 800,
  'import.max_file_size': 10,
  'backup.enabled': true,
  'backup.retention_days': 30
})

async function fetchSettings() {
  loading.value = true
  try {
    const res = await getSettings()
    const data = res.data || res
    if (Array.isArray(data)) {
      data.forEach(item => {
        if (item.config_key in settings) {
          settings[item.config_key] = item.config_value
        }
      })
    } else if (typeof data === 'object') {
      Object.keys(settings).forEach(key => {
        if (data[key] !== undefined) {
          settings[key] = data[key]
        }
      })
    }
  } catch (e) {
    // デフォルト値を使用
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  saving.value = true
  try {
    const promises = Object.entries(settings).map(([key, value]) =>
      updateSetting(key, { config_value: value })
    )
    await Promise.all(promises)
    ElMessage.success('設定を保存しました')
  } catch (e) { /* ignore */ }
  finally { saving.value = false }
}

onMounted(fetchSettings)
</script>
