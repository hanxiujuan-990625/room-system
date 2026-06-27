<template>
  <div>
    <div class="page-title">ロール権限管理</div>

    <div class="table-toolbar">
      <div></div>
      <el-button type="success" @click="openDialog()">新規作成</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column prop="name" label="ロール名" min-width="200" />
        <el-table-column prop="description" label="説明" min-width="300" show-overflow-tooltip />
        <el-table-column label="システムロール" width="130">
          <template #default="{ row }">
            <el-tag :type="row.is_system ? 'danger' : 'info'" size="small">
              {{ row.is_system ? 'システム' : 'カスタム' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">編集</el-button>
            <el-button type="success" link size="small" @click="openPermissionDialog(row)">権限</el-button>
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

    <!-- ロール編集ダイアログ -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'ロール編集' : '新規ロール'" width="420px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="ロール名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="説明">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 権限割当ダイアログ -->
    <el-dialog v-model="permVisible" :title="`権限割当 - ${permRole?.name}`" width="600px">
      <el-tree
        ref="treeRef"
        :data="permissionTree"
        show-checkbox
        node-key="code"
        default-expand-all
        :props="{ label: 'name', children: 'children' }"
      />
      <template #footer>
        <el-button @click="permVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="assigning" @click="handleAssignPermissions">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRoles, createRole, updateRole, assignPermissions } from '@/api/system'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const assigning = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const permVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const treeRef = ref(null)
const editId = ref(null)
const permRole = ref({})
const permissionTree = ref([])

const queryParams = reactive({ page: 1, page_size: 10 })

const form = reactive({ name: '', description: '' })
const rules = {
  name: [{ required: true, message: 'ロール名を入力してください', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getRoles({ ...queryParams })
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
    form.name = row.name
    form.description = row.description || ''
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  form.name = ''
  form.description = ''
  formRef.value?.resetFields()
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateRole(editId.value, { ...form })
      ElMessage.success('更新しました')
    } else {
      await createRole({ ...form })
      ElMessage.success('作成しました')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { saving.value = false }
}

function openPermissionDialog(row) {
  permRole.value = row
  permVisible.value = true
  // 権限ツリーデータ（実際のAPIから取得することを推奨）
  permissionTree.value = [
    {
      code: 'dormitory',
      name: '寮情報管理',
      children: [
        { code: 'dormitory:create', name: '作成' },
        { code: 'dormitory:edit', name: '編集' },
        { code: 'dormitory:delete', name: '削除' },
        { code: 'dormitory:view', name: '閲覧' }
      ]
    },
    {
      code: 'room',
      name: '部屋情報管理',
      children: [
        { code: 'room:create', name: '作成' },
        { code: 'room:edit', name: '編集' },
        { code: 'room:delete', name: '削除' },
        { code: 'room:view', name: '閲覧' }
      ]
    },
    {
      code: 'occupancy',
      name: '入退寮管理',
      children: [
        { code: 'occupancy:assign', name: '部屋割当' },
        { code: 'occupancy:checkout', name: '退居処理' },
        { code: 'occupancy:view', name: '閲覧' }
      ]
    },
    {
      code: 'billing',
      name: '寮費管理',
      children: [
        { code: 'billing:calculate', name: '費用計算' },
        { code: 'billing:confirm', name: '費用確認' },
        { code: 'billing:export', name: 'エクスポート' },
        { code: 'billing:view', name: '閲覧' }
      ]
    },
    {
      code: 'item',
      name: '備品管理',
      children: [
        { code: 'item:create', name: '作成' },
        { code: 'item:edit', name: '編集' },
        { code: 'item:delete', name: '削除' },
        { code: 'item:stock', name: '入出庫' },
        { code: 'item:view', name: '閲覧' }
      ]
    },
    {
      code: 'import',
      name: 'データインポート',
      children: [
        { code: 'import:execute', name: '実行' },
        { code: 'import:view', name: '閲覧' }
      ]
    },
    {
      code: 'system',
      name: 'システム管理',
      children: [
        { code: 'system:users', name: 'ユーザー管理' },
        { code: 'system:roles', name: 'ロール管理' },
        { code: 'system:settings', name: 'システム設定' },
        { code: 'system:audit', name: '操作ログ閲覧' }
      ]
    }
  ]
}

async function handleAssignPermissions() {
  assigning.value = true
  try {
    const checkedCodes = treeRef.value.getCheckedKeys()
    const halfCheckedCodes = treeRef.value.getHalfCheckedKeys()
    await assignPermissions(permRole.value.id, {
      permissions: [...checkedCodes, ...halfCheckedCodes]
    })
    ElMessage.success('権限を更新しました')
    permVisible.value = false
  } catch (e) { /* ignore */ }
  finally { assigning.value = false }
}

onMounted(fetchData)
</script>
