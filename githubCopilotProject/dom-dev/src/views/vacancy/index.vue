<template>
  <div>
    <div class="page-title">空室管理</div>

    <div class="search-area">
      <el-select v-model="queryParams.dormitory_id" placeholder="寮を選択" clearable style="width: 200px;" @change="handleSearch">
        <el-option v-for="d in dormitoryList" :key="d.id" :label="d.name" :value="d.id" />
      </el-select>
      <el-select v-model="queryParams.dormitory_type" placeholder="寮種別" clearable style="width: 150px;" @change="handleSearch">
        <el-option label="男性寮" value="男性寮" />
        <el-option label="女性寮" value="女性寮" />
      </el-select>
      <el-select v-model="queryParams.gender" placeholder="入居者性別" clearable style="width: 150px;" @change="handleSearch">
        <el-option label="男性" value="male" />
        <el-option label="女性" value="female" />
      </el-select>
      <el-select v-model="queryParams.has_aircon" placeholder="エアコン" clearable style="width: 130px;" @change="handleSearch">
        <el-option label="あり" :value="1" />
        <el-option label="なし" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch">検索</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="name" label="部屋名" width="100" />
        <el-table-column prop="floor" label="階数" width="80" />
        <el-table-column prop="area" label="面積(㎡)" width="100" />
        <el-table-column prop="capacity" label="定員" width="80" />
        <el-table-column prop="current_occupied" label="在住人数" width="100" />
        <el-table-column prop="available_beds" label="空床数" width="100">
          <template #default="{ row }">
            <el-tag :type="row.available_beds > 0 ? 'success' : 'danger'">
              {{ row.available_beds }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dormitory_name" label="所属寮" min-width="150" />
        <el-table-column label="エアコン" width="100" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.has_aircon" color="#67c23a"><CircleCheck /></el-icon>
            <el-icon v-else color="#909399"><CircleClose /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="monthly_fee_estimate" label="月額費用(概算)" width="150">
          <template #default="{ row }">
            {{ row.monthly_fee_estimate ? `¥${row.monthly_fee_estimate.toLocaleString()}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleAssign(row)">割当</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getVacantRooms } from '@/api/room'
import { getDormitories } from '@/api/dormitory'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dormitoryList = ref([])

const queryParams = reactive({
  dormitory_id: undefined,
  dormitory_type: undefined,
  gender: undefined,
  has_aircon: undefined,
  page: 1,
  page_size: 10
})

async function fetchDormitories() {
  try {
    const res = await getDormitories({ page: 1, page_size: 9999 })
    const data = res.data || res
    dormitoryList.value = data.list || []
  } catch (e) {
    // ignore
  }
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.dormitory_id) delete params.dormitory_id
    if (!params.dormitory_type) delete params.dormitory_type
    if (!params.gender) delete params.gender
    if (params.has_aircon === undefined || params.has_aircon === '') delete params.has_aircon
    const res = await getVacantRooms(params)
    const data = res.data || res
    tableData.value = data.list || []
    total.value = data.meta?.total || data.total || 0
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.page = 1
  fetchData()
}

function handleAssign(row) {
  ElMessage.info('割当機能は入退寮管理ページでご利用ください')
  router.push('/occupancy')
}

onMounted(() => {
  fetchDormitories()
  fetchData()
})
</script>
