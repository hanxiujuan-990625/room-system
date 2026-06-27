<template>
  <div>
    <div class="page-title">ユーザー管理</div>

    <div class="table-toolbar">
      <el-input
        v-model="queryParams.q"
        placeholder="ユーザー名/表示名で検索"
        clearable
        style="width: 250px;"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      />
      <div>
        <el-button type="primary" @click="handleSearch">検索</el-button>
        <el-button type="success" @click="openDialog()">新規作成</el-button>
      </div>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="username" label="ユーザー名" width="150" />
        <el-table-column prop="display_name" label="表示名" width="150" />
        <el-table-column prop="role_name" label="ロール" width="150" />
        <el-table-column prop="email" label="メール" min-width="200" />
        <el-table-column prop="last_login_at" label="最終ログイン" width="180" />
        <el-table-column label="状態" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_active ? 'success' : 'danger'" size="small">
              {{ row.is_active ? '有効' : '無効' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">編集</el-button>
            <el-button type="warning" link size="small" @click="handleResetPassword(row)">パスワードリセット</el-button>
            <el-button :type="row.is_active ? 'warning' : 'success'" link size="small" @click="handleToggleActive(row)">
              {{ row.is_active ? '無効化' : '有効化' }}
            </el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'ユーザー編集' : '新規ユーザー'" width="480px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="ユーザー名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="パスワード" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="表示名" prop="display_name">
          <el-input v-model="form.display_name" />
        </el-form-item>
        <el-form-item label="ロール" prop="role_id">
          <el-select v-model="form.role_id" style="width: 100%;">
            <el-option v-for="r in roleOptions" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="メール">
          <el-input v-model="form.email" type="email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- パスワードリセットダイアログ -->
    <el-dialog v-model="resetPwdVisible" title="パスワードリセット" width="420px">
      <el-form :model="resetPwdForm" :rules="resetPwdRules" ref="resetPwdFormRef" label-width="120px">
        <el-form-item label="新しいパスワード" prop="new_password">
          <el-input v-model="resetPwdForm.new_password" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetPwdVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="resetting" @click="handleResetPwdSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUsers, createUser, updateUser, toggleUserActive } from '@/api/system'
import { getRoles } from '@/api/system'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const resetting = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const resetPwdVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const resetPwdFormRef = ref(null)
const editId = ref(null)
const resetTarget = ref(null)
const roleOptions = ref([])

const queryParams = reactive({ q: '', page: 1, page_size: 10 })

const form = reactive({
  username: '',
  password: '',
  display_name: '',
  role_id: null,
  email: ''
})

const resetPwdForm = reactive({ new_password: '' })
const resetPwdRules = {
  new_password: [
    { required: true, message: '新しいパスワードを入力してください', trigger: 'blur' },
    { min: 8, message: 'パスワードは8文字以上必要です', trigger: 'blur' }
  ]
}

const rules = {
  username: [{ required: true, message: 'ユーザー名を入力してください', trigger: 'blur' }],
  password: [{ required: true, message: 'パスワードを入力してください', trigger: 'blur' }],
  display_name: [{ required: true, message: '表示名を入力してください', trigger: 'blur' }],
  role_id: [{ required: true, message: 'ロールを選択してください', trigger: 'change' }]
}

async function fetchRoles() {
  try {
    const res = await getRoles({ page: 1, page_size: 9999 })
    const data = res.data || res
    roleOptions.value = data.list || []
  } catch (e) { /* ignore */ }
}

async function fetchData() {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.q) delete params.q
    const res = await getUsers(params)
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
    form.username = row.username
    form.display_name = row.display_name
    form.role_id = row.role_id
    form.email = row.email || ''
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.username = ''
  form.password = ''
  form.display_name = ''
  form.role_id = null
  form.email = ''
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const submitData = { ...form }
    if (isEdit.value) {
      delete submitData.password
      delete submitData.username
      await updateUser(editId.value, submitData)
      ElMessage.success('更新しました')
    } else {
      await createUser(submitData)
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { saving.value = false }
}

async function handleToggleActive(row) {
  try {
    const action = row.is_active ? '無効化' : '有効化'
    await ElMessageBox.confirm(`本当に${action}しますか？`, '確認', {
      confirmButtonText: action,
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
    await toggleUserActive(row.id)
    ElMessage.success(`${action}しました`)
    fetchData()
  } catch (e) { /* ignore */ }
}

function handleResetPassword(row) {
  resetTarget.value = row
  resetPwdForm.new_password = ''
  resetPwdFormRef.value?.resetFields()
  resetPwdVisible.value = true
}

async function handleResetPwdSave() {
  const valid = await resetPwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  resetting.value = true
  try {
    await updateUser(resetTarget.value.id, { password: resetPwdForm.new_password })
    ElMessage.success('パスワードをリセットしました')
    resetPwdVisible.value = false
  } catch (e) { /* ignore */ }
  finally { resetting.value = false }
}

onMounted(() => {
  fetchRoles()
  fetchData()
})
</script>
