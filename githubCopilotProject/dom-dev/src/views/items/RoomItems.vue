<template>
  <div>
    <div class="page-title">部屋備品管理 - {{ roomName }}</div>

    <div class="table-toolbar">
      <el-button @click="goBack">戻る</el-button>
      <el-button type="success" @click="openAssignDialog">備品割当</el-button>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="番号" width="60" />
        <el-table-column label="備品名" min-width="200">
          <template #default="{ row }">{{ row.item_name }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="status" label="状態" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEditStatusDialog(row)">状態更新</el-button>
            <el-button type="danger" link size="small" @click="handleRemove(row)">削除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 備品割当ダイアログ -->
    <el-dialog v-model="assignVisible" title="備品割当" width="450px">
      <el-form :model="assignForm" :rules="assignRules" ref="assignFormRef" label-width="80px">
        <el-form-item label="備品" prop="item_id">
          <el-select v-model="assignForm.item_id" filterable placeholder="備品を選択" style="width: 100%;">
            <el-option v-for="item in itemOptions" :key="item.id" :label="`${item.name} (在庫: ${item.available_quantity})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="assignForm.quantity" :min="1" :max="999" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="assigning" @click="handleAssign">割当</el-button>
      </template>
    </el-dialog>

    <!-- 状態更新ダイアログ -->
    <el-dialog v-model="statusVisible" title="状態更新" width="400px">
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="状態">
          <el-select v-model="statusForm.status" style="width: 100%;">
            <el-option label="使用中" value="active" />
            <el-option label="廃棄" value="discarded" />
            <el-option label="保管中" value="stored" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="updating" @click="handleUpdateStatus">更新</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRoomItems, assignRoomItem, updateRoomItem, removeRoomItem } from '@/api/room'
import { getItems } from '@/api/item'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const roomId = route.params.id
const roomName = ref('')
const loading = ref(false)
const assigning = ref(false)
const updating = ref(false)
const tableData = ref([])
const itemOptions = ref([])
const assignVisible = ref(false)
const statusVisible = ref(false)
const assignFormRef = ref(null)
const statusTarget = ref(null)

const assignForm = reactive({ item_id: null, quantity: 1 })
const assignRules = {
  item_id: [{ required: true, message: '備品を選択してください', trigger: 'change' }]
}
const statusForm = reactive({ status: 'active' })

async function fetchData() {
  loading.value = true
  try {
    const res = await getRoomItems(roomId)
    const data = res.data || res
    tableData.value = data.list || []
    roomName.value = data.room_name || `部屋 #${roomId}`
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

async function fetchItems() {
  try {
    const res = await getItems({ page: 1, page_size: 9999 })
    const data = res.data || res
    itemOptions.value = (data.list || []).filter(i => i.available_quantity > 0)
  } catch (e) { /* ignore */ }
}

function goBack() {
  router.push('/items')
}

function openAssignDialog() {
  assignForm.item_id = null
  assignForm.quantity = 1
  assignFormRef.value?.resetFields()
  fetchItems()
  assignVisible.value = true
}

async function handleAssign() {
  const valid = await assignFormRef.value.validate().catch(() => false)
  if (!valid) return
  assigning.value = true
  try {
    await assignRoomItem(roomId, { ...assignForm })
    ElMessage.success('割当しました')
    assignVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { assigning.value = false }
}

function openEditStatusDialog(row) {
  statusTarget.value = row
  statusForm.status = row.status || 'active'
  statusVisible.value = true
}

async function handleUpdateStatus() {
  updating.value = true
  try {
    await updateRoomItem(roomId, statusTarget.value.item_id || statusTarget.value.id, { status: statusForm.status })
    ElMessage.success('更新しました')
    statusVisible.value = false
    fetchData()
  } catch (e) { /* ignore */ }
  finally { updating.value = false }
}

async function handleRemove(row) {
  try {
    await ElMessageBox.confirm('本当に削除しますか？', '確認', {
      confirmButtonText: '削除',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
    await removeRoomItem(roomId, row.item_id || row.id)
    ElMessage.success('削除しました')
    fetchData()
  } catch (e) { /* ignore */ }
}

onMounted(fetchData)
</script>
