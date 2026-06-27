<template>
  <div>
    <div class="page-title">費用規則管理</div>

    <div class="table-toolbar">
      <div></div>
      <el-button type="success" @click="openDialog()">新規作成</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="rule_name" label="規則名称" min-width="180" />
        <el-table-column prop="room_type" label="適用部屋種類" width="140" />
        <el-table-column prop="base_price_per_sqm" label="単価(¥/㎡)" width="130">
          <template #default="{ row }">¥{{ row.base_price_per_sqm?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="dormitory_type" label="適用寮種別" width="130">
          <template #default="{ row }">{{ row.dormitory_type || '全部' }}</template>
        </el-table-column>
        <el-table-column prop="effective_from" label="生效日" width="120" />
        <el-table-column prop="effective_to" label="失效日" width="120">
          <template #default="{ row }">{{ row.effective_to || '永久' }}</template>
        </el-table-column>
        <el-table-column label="状態" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_active ? 'success' : 'danger'" size="small">
              {{ row.is_active ? '有効' : '無効' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">編集</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '規則編集' : '新規規則'" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="規則名称" prop="rule_name">
          <el-input v-model="form.rule_name" />
        </el-form-item>
        <el-form-item label="適用部屋種類">
          <el-input v-model="form.room_type" placeholder="空欄の場合は全部屋対象" />
        </el-form-item>
        <el-form-item label="単価(¥/㎡)" prop="base_price_per_sqm">
          <el-input-number v-model="form.base_price_per_sqm" :min="0" :precision="2" :step="100" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="適用寮種別">
          <el-select v-model="form.dormitory_type" clearable style="width: 100%;">
            <el-option label="全部" value="" />
            <el-option label="男性寮" value="男性寮" />
            <el-option label="女性寮" value="女性寮" />
          </el-select>
        </el-form-item>
        <el-form-item label="生效日" prop="effective_from">
          <el-date-picker v-model="form.effective_from" type="date" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="失效日">
          <el-date-picker v-model="form.effective_to" type="date" value-format="YYYY-MM-DD" style="width: 100%;" clearable />
        </el-form-item>
        <el-form-item label="有効">
          <el-switch v-model="form.is_active" :active-value="1" :inactive-value="0" />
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
import { getFeeRules, createFeeRule, updateFeeRule } from '@/api/billing'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const editId = ref(null)

const queryParams = reactive({ page: 1, page_size: 10 })

const form = reactive({
  rule_name: '',
  room_type: '',
  base_price_per_sqm: null,
  dormitory_type: '',
  effective_from: '',
  effective_to: '',
  is_active: 1
})

const rules = {
  rule_name: [{ required: true, message: '規則名称を入力してください', trigger: 'blur' }],
  base_price_per_sqm: [{ required: true, message: '単価を入力してください', trigger: 'blur' }],
  effective_from: [{ required: true, message: '生效日を選択してください', trigger: 'change' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getFeeRules({ ...queryParams })
    const data = res.data || res
    tableData.value = data.list || []
    total.value = data.meta?.total || data.total || 0
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    Object.assign(form, {
      rule_name: row.rule_name,
      room_type: row.room_type || '',
      base_price_per_sqm: row.base_price_per_sqm,
      dormitory_type: row.dormitory_type || '',
      effective_from: row.effective_from,
      effective_to: row.effective_to || '',
      is_active: row.is_active
    })
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.rule_name = ''
  form.room_type = ''
  form.base_price_per_sqm = null
  form.dormitory_type = ''
  form.effective_from = ''
  form.effective_to = ''
  form.is_active = 1
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const submitData = { ...form }
    if (!submitData.effective_to) delete submitData.effective_to
    if (isEdit.value) {
      await updateFeeRule(editId.value, submitData)
      ElMessage.success('更新しました')
    } else {
      await createFeeRule(submitData)
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { saving.value = false }
}

onMounted(fetchData)
</script>
