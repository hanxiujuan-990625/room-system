<template>
  <div>
    <div class="page-title">操作ログ</div>

    <div class="search-area">
      <el-select v-model="queryParams.module" placeholder="モジュール" clearable style="width: 160px;" @change="handleSearch">
        <el-option label="寮情報" value="dormitory" />
        <el-option label="部屋情報" value="room" />
        <el-option label="入居者" value="resident" />
        <el-option label="入退寮" value="occupancy" />
        <el-option label="寮費" value="billing" />
        <el-option label="備品" value="item" />
        <el-option label="インポート" value="import" />
        <el-option label="システム" value="system" />
      </el-select>
      <el-select v-model="queryParams.action" placeholder="操作タイプ" clearable style="width: 150px;" @change="handleSearch">
        <el-option label="作成" value="create" />
        <el-option label="更新" value="update" />
        <el-option label="削除" value="delete" />
        <el-option label="割当" value="assign" />
        <el-option label="インポート" value="import" />
      </el-select>
      <el-input
        v-model="queryParams.user_id"
        placeholder="操作者ID"
        clearable
        style="width: 150px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="~"
        start-placeholder="開始日"
        end-placeholder="終了日"
        value-format="YYYY-MM-DD"
        style="width: 280px;"
        @change="handleDateChange"
      />
      <el-button type="primary" @click="handleSearch">検索</el-button>
      <el-button @click="handleExport">エクスポート</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="created_at" label="時間" width="180" />
        <el-table-column label="操作者" width="120">
          <template #default="{ row }">{{ row.user_name || row.user_id }}</template>
        </el-table-column>
        <el-table-column prop="module" label="モジュール" width="120" />
        <el-table-column prop="action" label="操作" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ actionLabel(row.action) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作対象" min-width="150">
          <template #default="{ row }">{{ row.target_type }} #{{ row.target_id }}</template>
        </el-table-column>
        <el-table-column prop="detail" label="詳細" min-width="300" show-overflow-tooltip />
        <el-table-column prop="ip_address" label="IP" width="140" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">詳細</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.page_size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>

    <!-- 詳細ダイアログ -->
    <el-dialog v-model="detailVisible" title="操作ログ詳細" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="時間" :span="2">{{ detailData.created_at }}</el-descriptions-item>
        <el-descriptions-item label="操作者">{{ detailData.user_name || detailData.user_id }}</el-descriptions-item>
        <el-descriptions-item label="IP">{{ detailData.ip_address }}</el-descriptions-item>
        <el-descriptions-item label="モジュール" :span="2">{{ detailData.module }}</el-descriptions-item>
        <el-descriptions-item label="操作" :span="2">{{ actionLabel(detailData.action) }}</el-descriptions-item>
        <el-descriptions-item label="操作対象" :span="2">{{ detailData.target_type }} #{{ detailData.target_id }}</el-descriptions-item>
        <el-descriptions-item label="詳細" :span="2">
          <pre style="white-space: pre-wrap; word-break: break-all; background: #f5f7fa; padding: 12px; border-radius: 4px; max-height: 300px; overflow-y: auto;">{{ formatDetail(detailData.detail) }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAuditLogs, exportAuditLogs } from '@/api/system'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailData = ref({})
const dateRange = ref([])

const queryParams = reactive({
  module: undefined,
  action: undefined,
  user_id: undefined,
  start_date: undefined,
  end_date: undefined,
  page: 1,
  page_size: 10
})

function actionLabel(a) {
  const map = { create: '作成', update: '更新', delete: '削除', assign: '割当', import: 'インポート' }
  return map[a] || a
}

function formatDetail(detail) {
  if (!detail) return '-'
  try {
    const obj = typeof detail === 'string' ? JSON.parse(detail) : detail
    return JSON.stringify(obj, null, 2)
  } catch {
    return detail
  }
}

function handleDateChange(val) {
  if (val) {
    queryParams.start_date = val[0]
    queryParams.end_date = val[1]
  } else {
    queryParams.start_date = undefined
    queryParams.end_date = undefined
  }
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    Object.keys(params).forEach(k => { if (params[k] === undefined || params[k] === '') delete params[k] })
    const res = await getAuditLogs(params)
    const data = res.data || res
    tableData.value = data.list || []
    total.value = data.meta?.total || data.total || 0
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

function handleSearch() {
  queryParams.page = 1
  fetchData()
}

function showDetail(row) {
  detailData.value = row
  detailVisible.value = true
}

async function handleExport() {
  try {
    const params = {}
    if (queryParams.start_date) params.start_date = queryParams.start_date
    if (queryParams.end_date) params.end_date = queryParams.end_date
    const res = await exportAuditLogs(params)
    const blob = res instanceof Blob ? res : new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `操作ログ_${queryParams.start_date || 'all'}_${queryParams.end_date || 'all'}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('エクスポートしました')
  } catch (e) { /* ignore */ }
}

onMounted(fetchData)
</script>
