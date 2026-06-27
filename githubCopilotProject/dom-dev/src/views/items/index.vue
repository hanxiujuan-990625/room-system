<template>
  <div>
    <div class="page-title">備品管理</div>

    <div class="search-area">
      <el-select v-model="queryParams.category" placeholder="分類" clearable style="width: 150px;" @change="handleSearch">
        <el-option label="家具" value="家具" />
        <el-option label="家電" value="家電" />
        <el-option label="寝具" value="寝具" />
        <el-option label="その他" value="その他" />
      </el-select>
      <el-input
        v-model="queryParams.q"
        placeholder="備品名で検索"
        clearable
        style="width: 250px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" @click="handleSearch">検索</el-button>
      <el-button type="success" @click="openDialog()">新規作成</el-button>
      <el-button type="warning" @click="showLowStock">在庫警告</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading" :row-class-name="rowClassName">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="id" label="備品ID" width="80" />
        <el-table-column prop="name" label="備品名" min-width="180" />
        <el-table-column prop="category" label="分類" width="100" />
        <el-table-column prop="unit" label="単位" width="80" />
        <el-table-column prop="total_quantity" label="総数" width="80" />
        <el-table-column prop="available_quantity" label="在庫数" width="100">
          <template #default="{ row }">
            <el-tag :type="row.available_quantity < row.total_quantity * 0.2 ? 'danger' : 'success'" size="small">
              {{ row.available_quantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link size="small" @click="openStockDialog(row, 'in')">入庫</el-button>
            <el-button type="warning" link size="small" @click="openStockDialog(row, 'out')">出庫</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '備品編集' : '新規備品'" width="480px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="備品名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分類" prop="category">
          <el-select v-model="form.category" style="width: 100%;">
            <el-option label="家具" value="家具" />
            <el-option label="家電" value="家電" />
            <el-option label="寝具" value="寝具" />
            <el-option label="その他" value="その他" />
          </el-select>
        </el-form-item>
        <el-form-item label="単位" prop="unit">
          <el-input v-model="form.unit" placeholder="例: 個, 台, セット" />
        </el-form-item>
        <el-form-item label="総数" prop="total_quantity">
          <el-input-number v-model="form.total_quantity" :min="1" :max="99999" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 入出庫ダイアログ -->
    <el-dialog v-model="stockVisible" :title="stockType === 'in' ? '入庫' : '出庫'" width="420px">
      <el-form :model="stockForm" :rules="stockRules" ref="stockFormRef" label-width="100px">
        <el-form-item label="備品">
          <el-tag>{{ stockItem?.name }}</el-tag>
        </el-form-item>
        <el-form-item label="現在の在庫">
          <span>{{ stockItem?.available_quantity }} / {{ stockItem?.total_quantity }}</span>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="stockForm.quantity" :min="1" :max="99999" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="stockForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="stocking" @click="handleStock">実行</el-button>
      </template>
    </el-dialog>

    <!-- 在庫警告ダイアログ -->
    <el-dialog v-model="lowStockVisible" title="在庫警告" width="650px">
      <el-table :data="lowStockData" border stripe>
        <el-table-column prop="name" label="備品名" min-width="180" />
        <el-table-column prop="category" label="分類" width="100" />
        <el-table-column prop="total_quantity" label="総数" width="80" />
        <el-table-column prop="available_quantity" label="在庫数" width="100">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.available_quantity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="警告閾値" width="100">
          <template #default="{ row }">{{ Math.round(row.total_quantity * 0.2) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getItems, createItem, updateItem, deleteItem, stockIn, stockOut, getLowStockItems } from '@/api/item'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const stocking = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const stockVisible = ref(false)
const lowStockVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const stockFormRef = ref(null)
const editId = ref(null)
const stockItem = ref({})
const stockType = ref('in')
const lowStockData = ref([])

const queryParams = reactive({
  category: undefined,
  q: '',
  page: 1,
  page_size: 10
})

const form = reactive({
  name: '',
  category: '',
  unit: '',
  total_quantity: 1,
  remark: ''
})

const rules = {
  name: [{ required: true, message: '備品名を入力してください', trigger: 'blur' }],
  category: [{ required: true, message: '分類を選択してください', trigger: 'change' }],
  unit: [{ required: true, message: '単位を入力してください', trigger: 'blur' }],
  total_quantity: [{ required: true, message: '総数を入力してください', trigger: 'blur' }]
}

const stockForm = reactive({ quantity: 1, remark: '' })
const stockRules = {
  quantity: [{ required: true, message: '数量を入力してください', trigger: 'blur' }]
}

function rowClassName({ row }) {
  if (row.available_quantity < row.total_quantity * 0.2) {
    return 'warning-row'
  }
  return ''
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.category) delete params.category
    if (!params.q) delete params.q
    const res = await getItems(params)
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

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      name: row.name,
      category: row.category,
      unit: row.unit,
      total_quantity: row.total_quantity,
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
  form.category = ''
  form.unit = ''
  form.total_quantity = 1
  form.remark = ''
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateItem(editId.value, { ...form })
      ElMessage.success('更新しました')
    } else {
      await createItem({ ...form })
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { saving.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('本当に削除しますか？', '確認', {
      confirmButtonText: '削除',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
    await deleteItem(row.id)
    ElMessage.success('削除しました')
    fetchData()
  } catch (e) { /* ignore */ }
}

function openStockDialog(row, type) {
  stockItem.value = row
  stockType.value = type
  stockForm.quantity = 1
  stockForm.remark = ''
  stockFormRef.value?.resetFields()
  stockVisible.value = true
}

async function handleStock() {
  const valid = await stockFormRef.value.validate().catch(() => false)
  if (!valid) return
  stocking.value = true
  try {
    if (stockType.value === 'in') {
      await stockIn(stockItem.value.id, { quantity: stockForm.quantity, remark: stockForm.remark })
      ElMessage.success('入庫しました')
    } else {
      await stockOut(stockItem.value.id, { quantity: stockForm.quantity, remark: stockForm.remark })
      ElMessage.success('出庫しました')
    }
    stockVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { stocking.value = false }
}

async function showLowStock() {
  try {
    const res = await getLowStockItems()
    const data = res.data || res
    lowStockData.value = data.list || data || []
    lowStockVisible.value = true
  } catch (e) { /* ignore */ }
}

onMounted(fetchData)
</script>

<style>
.el-table .warning-row {
  background-color: #fef0f0;
}
.el-table .warning-row:hover > td {
  background-color: #fde2e2;
}
</style>
