<template>
  <div>
    <div class="page-title">寮費管理</div>

    <div class="search-area">
      <el-date-picker
        v-model="queryParams.month"
        type="month"
        value-format="YYYY-MM"
        placeholder="対象月"
        style="width: 160px;"
        @change="handleSearch"
      />
      <el-input
        v-model="queryParams.q"
        placeholder="氏名/工号で検索"
        clearable
        style="width: 250px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.status" placeholder="状態" clearable style="width: 150px;" @change="handleSearch">
        <el-option label="未確認" value="unconfirmed" />
        <el-option label="確認済" value="confirmed" />
        <el-option label="異議あり" value="disputed" />
      </el-select>
      <el-button type="primary" @click="handleSearch">検索</el-button>
      <el-button type="warning" @click="handleCalculate" :loading="calculating">費用計算</el-button>
      <el-button @click="handleExport">エクスポート</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column label="氏名" width="120">
          <template #default="{ row }">{{ row.resident_name }}</template>
        </el-table-column>
        <el-table-column label="工号" width="100">
          <template #default="{ row }">{{ row.employee_id }}</template>
        </el-table-column>
        <el-table-column label="寮/部屋" min-width="180">
          <template #default="{ row }">{{ row.dormitory_name }} / {{ row.room_name }}</template>
        </el-table-column>
        <el-table-column prop="billing_month" label="対象月" width="100">
          <template #default="{ row }">{{ row.billing_year }}/{{ String(row.billing_month).padStart(2, '0') }}</template>
        </el-table-column>
        <el-table-column prop="days_count" label="計上日数" width="100" />
        <el-table-column prop="amount" label="金額" width="130">
          <template #default="{ row }">¥{{ row.amount?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状態" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">詳細</el-button>
            <el-button v-if="row.status === 'unconfirmed'" type="success" link size="small" @click="handleConfirm(row)">確認</el-button>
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
    <el-dialog v-model="detailVisible" title="請求明細" width="550px">
      <el-descriptions :column="2" border v-if="detailData.id">
        <el-descriptions-item label="氏名" :span="2">{{ detailData.resident_name }}</el-descriptions-item>
        <el-descriptions-item label="対象月">{{ detailData.billing_year }}/{{ String(detailData.billing_month).padStart(2, '0') }}</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag :type="statusTag(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="部屋面積" :span="2">{{ detailData.room_area }} ㎡</el-descriptions-item>
        <el-descriptions-item label="単価" :span="2">¥{{ detailData.unit_price?.toLocaleString() }} / ㎡</el-descriptions-item>
        <el-descriptions-item label="計上日数" :span="2">{{ detailData.days_count }} 日</el-descriptions-item>
        <el-descriptions-item label="金額" :span="2">
          <span style="font-size:18px; font-weight:bold; color:#f56c6c;">¥{{ detailData.amount?.toLocaleString() }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="計算明細" :span="2">{{ detailData.calculation_detail || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getBills, getBill, calculateBills, confirmBill, exportBills } from '@/api/billing'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const calculating = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailData = ref({})

const queryParams = reactive({
  month: '',
  q: '',
  status: undefined,
  page: 1,
  page_size: 10
})

function statusTag(s) {
  const map = { unconfirmed: 'warning', confirmed: 'success', disputed: 'danger' }
  return map[s] || 'info'
}

function statusLabel(s) {
  const map = { unconfirmed: '未確認', confirmed: '確認済', disputed: '異議あり' }
  return map[s] || s
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.month) delete params.month
    if (!params.q) delete params.q
    if (!params.status) delete params.status
    const res = await getBills(params)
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

async function handleCalculate() {
  calculating.value = true
  try {
    const params = {}
    if (queryParams.month) {
      const [year, month] = queryParams.month.split('-')
      params.year = parseInt(year)
      params.month = parseInt(month)
    }
    await calculateBills(params)
    ElMessage.success('費用計算が完了しました')
    fetchData()
  } catch (e) { /* ignore */ }
  finally { calculating.value = false }
}

async function showDetail(row) {
  try {
    const res = await getBill(row.id)
    detailData.value = res.data || res
  } catch (e) {
    detailData.value = row
  }
  detailVisible.value = true
}

async function handleConfirm(row) {
  try {
    await confirmBill(row.id, {})
    ElMessage.success('確認しました')
    fetchData()
  } catch (e) { /* ignore */ }
}

async function handleExport() {
  try {
    const params = {}
    if (queryParams.month) {
      const [year, month] = queryParams.month.split('-')
      params.year = parseInt(year)
      params.month = parseInt(month)
    }
    const res = await exportBills(params)
    const blob = res instanceof Blob ? res : new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `寮費レポート_${queryParams.month || '全期間'}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('エクスポートしました')
  } catch (e) { /* ignore */ }
}

onMounted(fetchData)
</script>
