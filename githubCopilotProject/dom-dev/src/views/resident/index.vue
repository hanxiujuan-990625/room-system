<template>
  <div>
    <div class="page-title">入居者情報</div>

    <div class="search-area">
      <el-input
        v-model="queryParams.q"
        placeholder="氏名/工号で検索"
        clearable
        style="width: 250px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.gender" placeholder="性別" clearable style="width: 120px;" @change="handleSearch">
        <el-option label="男性" value="male" />
        <el-option label="女性" value="female" />
      </el-select>
      <el-input
        v-model="queryParams.department"
        placeholder="部門"
        clearable
        style="width: 200px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">検索</el-button>
      <el-button type="success" @click="openCreateDialog">新規作成</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%;">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="employee_id" label="工号" width="100" />
        <el-table-column prop="name" label="氏名" width="120" />
        <el-table-column prop="name_en" label="氏名(英)" width="120" />
        <el-table-column prop="room_name" label="部屋番号" width="80" />
        <el-table-column prop="room_type" label="部屋詳細" width="80" />
        <el-table-column prop="gender" label="性別" width="60">
          <template #default="{ row }">
            {{ row.gender === 'male' ? '男性' : '女性' }}
          </template>
        </el-table-column>
        <el-table-column prop="department" label="部門" width="100" show-overflow-tooltip />
        <el-table-column prop="employee_type" label="社員種別" width="100" />
        <el-table-column prop="phone" label="電話番号" width="120" />
        <el-table-column prop="email" label="メール" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="130">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEditDialog(row)">編集</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">削除</el-button>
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
    <el-dialog v-model="detailVisible" title="入居者詳細" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工号">{{ detailData.employee_id }}</el-descriptions-item>
        <el-descriptions-item label="氏名">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="氏名(英)">{{ detailData.name_en || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性別">{{ detailData.gender === 'male' ? '男性' : '女性' }}</el-descriptions-item>
        <el-descriptions-item label="部門">{{ detailData.department || '-' }}</el-descriptions-item>
        <el-descriptions-item label="社員種別">{{ detailData.employee_type || '-' }}</el-descriptions-item>
        <el-descriptions-item label="電話番号">{{ detailData.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="メール">{{ detailData.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag type="success" size="small">在職</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新規/編集ダイアログ -->
    <el-dialog v-model="syncVisible" :title="isEdit ? '入居者編集' : '入居者新規作成'" width="450px">
      <el-form :model="syncForm" :rules="syncRules" ref="syncFormRef" label-width="100px">
        <el-form-item label="工号" prop="employee_id">
          <el-input v-model="syncForm.employee_id" />
        </el-form-item>
        <el-form-item label="氏名" prop="name">
          <el-input v-model="syncForm.name" />
        </el-form-item>
        <el-form-item label="氏名(英)">
          <el-input v-model="syncForm.name_en" />
        </el-form-item>
        <el-form-item label="性別" prop="gender">
          <el-select v-model="syncForm.gender" style="width: 100%;">
            <el-option label="男性" value="male" />
            <el-option label="女性" value="female" />
          </el-select>
        </el-form-item>
        <el-form-item label="部門">
          <el-input v-model="syncForm.department" />
        </el-form-item>
        <el-form-item label="社員種別">
          <el-select v-model="syncForm.employee_type" style="width: 100%;">
            <el-option label="日本社員" value="日本社員" />
            <el-option label="中国出張社員" value="中国出張社員" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋番号">
          <el-select v-model="syncForm.room_id" style="width: 100%;" clearable @change="onRoomChange">
            <el-option v-for="r in roomList" :key="r.id" :label="r.name + ' (' + (r.room_type||'-') + ')'" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋詳細">
          <el-select v-model="syncForm.room_type" style="width: 100%;">
            <el-option label="洋室" value="洋室" />
            <el-option label="中和室" value="中和室" />
            <el-option label="小和室" value="小和室" />
          </el-select>
        </el-form-item>
        <el-form-item label="電話番号">
          <el-input v-model="syncForm.phone" />
        </el-form-item>
        <el-form-item label="メール">
          <el-input v-model="syncForm.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="syncVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="syncing" @click="handleSync">{{ isEdit ? '保存' : '作成' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getResidents, getResident, syncResident, deleteResident } from '@/api/resident'
import { getRooms } from '@/api/room'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const syncing = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const syncVisible = ref(false)
const detailData = ref({})
const syncFormRef = ref(null)

const queryParams = reactive({
  q: '',
  gender: undefined,
  department: undefined,
  page: 1,
  page_size: 10
})

const isEdit = ref(false)
const editId = ref(null)
const roomList = ref([])

const syncForm = reactive({
  employee_id: '',
  name: '',
  name_en: '',
  gender: 'male',
  department: '',
  employee_type: '日本社員',
  room_id: null,
  room_type: '',
  phone: '',
  email: ''
})

const syncRules = {
  employee_id: [{ required: true, message: '工号を入力してください', trigger: 'blur' }],
  name: [{ required: true, message: '氏名を入力してください', trigger: 'blur' }],
  gender: [{ required: true, message: '性別を選択してください', trigger: 'change' }]
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.gender) delete params.gender
    if (!params.department) delete params.department
    const res = await getResidents(params)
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

async function showDetail(row) {
  try {
    const res = await getResident(row.id)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch (e) {
    detailData.value = row
    detailVisible.value = true
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('本当に削除しますか？', '確認', {
      confirmButtonText: '削除', cancelButtonText: 'キャンセル', type: 'warning'
    })
    await deleteResident(row.id)
    ElMessage.success('削除しました')
    fetchData()
  } catch (e) {
    // キャンセル or エラー
  }
}

async function fetchRooms() {
  try {
    const res = await getRooms({ page: 1, page_size: 9999 })
    const data = res.data || res
    roomList.value = data.list || []
  } catch (e) {}
}

function onRoomChange(val) {
  if (!val) { syncForm.room_type = ''; return }
  const room = roomList.value.find(r => r.id === val)
  if (room) syncForm.room_type = room.room_type || ''
}

function openCreateDialog() {
  isEdit.value = false
  editId.value = null
  const maxEmpNo = tableData.value.reduce((max, r) => {
    const num = parseInt((r.employee_id || '').replace('EMP', ''), 10)
    return num > max ? num : max
  }, 0)
  syncForm.employee_id = 'EMP' + String(maxEmpNo + 1).padStart(3, '0')
  syncForm.name = ''
  syncForm.name_en = ''
  syncForm.gender = 'male'
  syncForm.department = ''
  syncForm.employee_type = '日本社員'
  syncForm.room_id = null
  syncForm.room_type = ''
  syncForm.phone = ''
  syncForm.email = ''
  syncFormRef.value?.resetFields()
  syncVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  editId.value = row.id
  syncForm.employee_id = row.employee_id
  syncForm.name = row.name
  syncForm.name_en = row.name_en || ''
  syncForm.gender = row.gender
  syncForm.department = row.department || ''
  syncForm.employee_type = row.employee_type || '日本社員'
  syncForm.room_id = row.room_id || null
  syncForm.room_type = row.room_type || ''
  syncForm.phone = row.phone || ''
  syncForm.email = row.email || ''
  syncFormRef.value?.resetFields()
  syncVisible.value = true
}

async function handleSync() {
  const valid = await syncFormRef.value.validate().catch(() => false)
  if (!valid) return
  syncing.value = true
  try {
    await syncResident({ ...syncForm })
    ElMessage.success(isEdit.value ? '保存しました' : '作成しました')
    syncVisible.value = false
    fetchData()
  } catch (e) {
    // ignore
  } finally {
    syncing.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchRooms()
})
</script>
