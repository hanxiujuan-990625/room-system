<template>
  <div>
    <div class="page-title">寮情報管理</div>

    <div class="search-area">
      <el-input
        v-model="queryParams.q"
        placeholder="寮名称/住所で検索"
        clearable
        style="width: 300px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">検索</el-button>
      <el-button type="success" @click="openDialog()">新規作成</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="name" label="寮名称" min-width="150" />
        <el-table-column prop="address" label="住所" min-width="200" show-overflow-tooltip />
        <el-table-column prop="layout" label="間取り" width="100" />
        <el-table-column prop="dormitory_type" label="寮種別" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.dormitory_type)" size="small">
              {{ row.dormitory_type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="備考" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '寮情報編集' : '寮新規作成'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="寮名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="住所" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="間取り" prop="layout">
          <el-input v-model="form.layout" placeholder="例: 1K, 2DK" />
        </el-form-item>
        <el-form-item label="寮種別" prop="dormitory_type">
          <el-select v-model="form.dormitory_type" style="width: 100%;">
            <el-option label="男性寮" value="男性寮" />
            <el-option label="女性寮" value="女性寮" />
          </el-select>
        </el-form-item>
        <el-form-item label="備考" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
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
import { getDormitories, createDormitory, updateDormitory, deleteDormitory } from '@/api/dormitory'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editId = ref(null)

const queryParams = reactive({
  q: '',
  page: 1,
  page_size: 10
})

const form = reactive({
  name: '',
  address: '',
  layout: '',
  dormitory_type: '',
  remark: ''
})

const rules = {
  name: [{ required: true, message: '寮名称を入力してください', trigger: 'blur' }],
  address: [{ required: true, message: '住所を入力してください', trigger: 'blur' }],
  dormitory_type: [{ required: true, message: '寮種別を選択してください', trigger: 'change' }]
}

function typeTag(type) {
  const map = { '男性寮': 'primary', '女性寮': 'success' }
  return map[type] || 'info'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getDormitories({ ...queryParams })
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

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      name: row.name,
      address: row.address,
      layout: row.layout || '',
      dormitory_type: row.dormitory_type,
      remark: row.remark || ''
    })
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.name = ''
  form.address = ''
  form.layout = ''
  form.dormitory_type = ''
  form.remark = ''
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateDormitory(editId.value, { ...form })
      ElMessage.success('更新しました')
    } else {
      await createDormitory({ ...form })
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
    await deleteDormitory(row.id)
    ElMessage.success('削除しました')
    fetchData()
  } catch (e) {
    // cancel or error
  }
}

onMounted(fetchData)
</script>
