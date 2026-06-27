<template>
  <div>
    <div class="page-title">部屋情報管理</div>

    <div class="search-area">
      <el-select v-model="queryParams.dormitory_id" placeholder="寮を選択" clearable style="width: 200px;" @change="handleSearch">
        <el-option v-for="d in dormitoryList" :key="d.id" :label="d.name" :value="d.id" />
      </el-select>
      <el-select v-model="queryParams.status" placeholder="状態" clearable style="width: 150px;" @change="handleSearch">
        <el-option label="空室" value="available" />
        <el-option label="入居中" value="occupied" />
        <el-option label="メンテナンス中" value="maintenance" />
      </el-select>
      <el-button type="primary" @click="handleSearch">検索</el-button>
      <el-button type="success" @click="openDialog()">新規作成</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="name" label="部屋番号" width="120" />
        <el-table-column prop="area" label="面積(㎡)" width="100" />
        <el-table-column prop="capacity" label="定員" width="80" />
        <el-table-column prop="rent" label="家賃" width="110">
          <template #default="{ row }">
            {{ row.rent ? '¥' + Number(row.rent).toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="room_type" label="部屋詳細" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.room_type || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状態" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ statusLabel(row.status) }}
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
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">編集</el-button>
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

    <!-- 新規/編集ダイアログ -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '部屋情報編集' : '部屋新規作成'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属寮" prop="dormitory_id">
          <el-select v-model="form.dormitory_id" style="width: 100%;">
            <el-option v-for="d in dormitoryList" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋番号" prop="name">
          <el-input v-model="form.name" placeholder="例: 101, 201" />
        </el-form-item>
        <el-form-item label="面積(㎡)" prop="area">
          <el-input-number v-model="form.area" :min="1" :max="999" :precision="2" :step="0.5" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="定員" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="20" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="家賃" prop="rent">
          <el-input-number v-model="form.rent" :min="0" :max="999999" :step="1000" :precision="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="部屋詳細" prop="room_type">
          <el-select v-model="form.room_type" style="width: 100%;" clearable>
            <el-option label="洋室" value="洋室" />
            <el-option label="中和室" value="中和室" />
            <el-option label="小和室" value="小和室" />
          </el-select>
        </el-form-item>
        <el-form-item label="状態" prop="status">
          <el-select v-model="form.status" style="width: 100%;">
            <el-option label="空室" value="available" />
            <el-option label="入居中" value="occupied" />
            <el-option label="メンテナンス中" value="maintenance" />
          </el-select>
        </el-form-item>
        <el-form-item label="エアコン">
          <el-switch v-model="form.has_aircon" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRooms, createRoom, updateRoom, deleteRoom } from '@/api/room'
import { getDormitories } from '@/api/dormitory'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editId = ref(null)
const dormitoryList = ref([])

const queryParams = reactive({
  dormitory_id: undefined,
  status: undefined,
  page: 1,
  page_size: 10
})

const form = reactive({
  dormitory_id: null,
  name: '',
  area: null,
  capacity: 1,
  rent: null,
  room_type: '',
  status: 'available',
  has_aircon: 0
})

const rules = {
  dormitory_id: [{ required: true, message: '所属寮を選択してください', trigger: 'change' }],
  name: [{ required: true, message: '部屋番号を入力してください', trigger: 'blur' }],
  area: [{ required: true, message: '面積を入力してください', trigger: 'blur' }],
  capacity: [{ required: true, message: '定員を入力してください', trigger: 'blur' }]
}

function statusTag(status) {
  const map = { available: 'success', occupied: 'primary', maintenance: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { available: '空室', occupied: '入居中', maintenance: 'メンテナンス中' }
  return map[status] || status
}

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
    if (!params.status) delete params.status
    const res = await getRooms(params)
    const data = res.data || res
    tableData.value = (data.list || []).map(item => ({
      ...item,
      dormitory_name: item.dormitory_name || ''
    }))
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

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      dormitory_id: row.dormitory_id,
      name: row.name,
      area: row.area,
      capacity: row.capacity,
      rent: row.rent || null,
      room_type: row.room_type || '',
      status: row.status,
      has_aircon: row.has_aircon || 0
    })
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.dormitory_id = null
  form.name = ''
  form.area = null
  form.capacity = 1
  form.rent = null
  form.room_type = ''
  form.status = 'available'
  form.has_aircon = 0
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateRoom(editId.value, { ...form })
      ElMessage.success('更新しました')
    } else {
      await createRoom({ ...form })
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('本当に削除しますか？', '確認', {
      confirmButtonText: '削除',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
    await deleteRoom(row.id)
    ElMessage.success('削除しました')
    fetchData()
  } catch (e) {
    // cancel or error
  }
}

onMounted(() => {
  fetchDormitories()
  fetchData()
})
</script>
