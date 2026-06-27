<template>
  <div>
    <div class="page-title">入退寮管理</div>

    <el-tabs v-model="activeTab">
      <!-- 入退申請 -->
      <el-tab-pane label="入退申請" name="application">
        <div class="search-area">
          <el-button type="success" @click="openApplyDialog">新規申請</el-button>
        </div>
        <div class="table-container">
          <el-table :data="applicationData" border stripe v-loading="appLoading">
            <el-table-column type="index" label="番号" width="60" />
            <el-table-column label="申請者" width="120">
              <template #default="{ row }">{{ row.resident_name || row.employee_name }}</template>
            </el-table-column>
            <el-table-column label="申請区分" width="100">
              <template #default="{ row }">{{ row.application_type || '入居' }}</template>
            </el-table-column>
            <el-table-column prop="expected_date" label="希望入居日" width="120" />
            <el-table-column prop="expected_check_out_date" label="希望退居日" width="120">
              <template #default="{ row }">{{ row.expected_check_out_date || '-' }}</template>
            </el-table-column>
            <el-table-column prop="reason" label="申請理由" min-width="160" show-overflow-tooltip />
            <el-table-column label="部屋番号" width="100">
              <template #default="{ row }">{{ row.preferred_room_name || '-' }}</template>
            </el-table-column>
            <el-table-column label="部屋詳細" width="100">
              <template #default="{ row }">
                {{ row.preferred_room_name ? (row.preferred_room_type || '-') : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状態" width="100">
              <template #default="{ row }">
                <el-tag :type="appStatusTag(row.status)" size="small">
                  {{ appStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220">
              <template #default="{ row }">
                <el-button v-if="row.status === 'pending'" type="success" link size="small" @click="handleApprove(row)">承認</el-button>
                <el-button v-if="row.status === 'pending'" type="danger" link size="small" @click="handleReject(row)">却下</el-button>
                <el-button type="primary" link size="small" @click="openEditApply(row)">編集</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteApply(row)">削除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
            <el-pagination
              v-model:current-page="appQuery.page"
              v-model:page-size="appQuery.page_size"
              :total="appTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchApplications"
              @current-change="fetchApplications"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 入退履歴 -->
      <el-tab-pane label="入退履歴" name="history">
        <div class="search-area">
          <el-input v-model="historyQuery.q" placeholder="氏名/工号で検索" clearable style="width: 200px;" @clear="searchHistory" @keyup.enter="searchHistory" />
          <el-select v-model="historyQuery.status" placeholder="状態" clearable style="width: 130px;" @change="searchHistory">
            <el-option label="在住中" value="active" />
            <el-option label="退居済" value="ended" />
          </el-select>
          <el-button type="primary" @click="searchHistory">検索</el-button>
          <el-button type="danger" @click="handleDeleteAll">全データ削除</el-button>
        </div>
        <div class="table-container">
          <el-table :data="historyData" border stripe v-loading="histLoading">
            <el-table-column type="index" label="番号" width="60" />
            <el-table-column label="氏名" width="120">
              <template #default="{ row }">{{ row.resident_name }}</template>
            </el-table-column>
            <el-table-column label="工号" width="100">
              <template #default="{ row }">{{ row.resident_employee_id || '-' }}</template>
            </el-table-column>
            <el-table-column label="寮/部屋番号/部屋詳細" min-width="220">
              <template #default="{ row }">{{ row.dormitory_name }} / {{ row.room_name }} / {{ row.room_type || '-' }}</template>
            </el-table-column>
            <el-table-column prop="check_in_date" label="入居日" width="120" />
            <el-table-column prop="check_out_date" label="退居日" width="120">
              <template #default="{ row }">{{ row.check_out_date || '-' }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状態" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">
                  {{ row.status === 'active' ? '在住中' : '退居済' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
            <el-pagination
              v-model:current-page="historyQuery.page"
              v-model:page-size="historyQuery.page_size"
              :total="histTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchHistory"
              @current-change="fetchHistory"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 入居申請ダイアログ -->
    <el-dialog v-model="applyVisible" :title="editApplyId ? '入居申請編集' : '入居申請'" width="500px">
      <el-form :model="applyForm" :rules="applyRules" ref="applyFormRef" label-width="120px">
        <el-form-item label="入居者" prop="resident_id">
          <el-select v-model="applyForm.resident_id" filterable remote :remote-method="searchResident" placeholder="氏名/工号で検索" style="width: 100%;">
            <el-option v-for="r in residentOptions" :key="r.id" :label="`${r.name} (${r.employee_id})`" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="申請区分">
          <el-select v-model="applyForm.application_type" style="width: 100%;">
            <el-option label="入居" value="入居" />
            <el-option label="退居" value="退居" />
          </el-select>
        </el-form-item>
        <el-form-item label="希望寮種別">
          <el-select v-model="applyForm.preferred_dormitory_type" :disabled="isCheckout" clearable style="width: 100%;" @change="onDormitoryTypeChange">
            <el-option v-for="opt in dormitoryTypeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋番号">
          <el-select v-model="applyForm.preferred_room_id" :disabled="isCheckout" clearable style="width: 100%;" @change="onRoomChange">
            <el-option v-for="r in availableRooms" :key="r.id" :label="`${r.name} (${r.dormitory_name || ''})`" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋詳細">
          <el-input v-model="selectedRoomType" disabled />
        </el-form-item>
        <el-form-item label="希望入居日" prop="expected_date">
          <el-date-picker v-model="applyForm.expected_date" type="date" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="希望退居日">
          <el-date-picker v-model="applyForm.expected_check_out_date" type="date" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="申請理由">
          <el-input v-model="applyForm.reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="applying" @click="handleSubmitApply">申請</el-button>
      </template>
    </el-dialog>

    <!-- 審査コメントダイアログ -->
    <el-dialog v-model="reviewVisible" :title="reviewAction === 'approve' ? '承認' : '却下'" width="420px">
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="審査コメント">
          <el-input v-model="reviewForm.comment" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">キャンセル</el-button>
        <el-button :type="reviewAction === 'approve' ? 'success' : 'danger'" :loading="reviewing" @click="handleReview">
          {{ reviewAction === 'approve' ? '承認' : '却下' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 退居処理ダイアログ -->
    <el-dialog v-model="checkoutVisible" title="退居処理" width="420px">
      <el-form :model="checkoutForm" :rules="checkoutRules" ref="checkoutFormRef" label-width="100px">
        <el-form-item label="退居日" prop="check_out_date">
          <el-date-picker v-model="checkoutForm.check_out_date" type="date" value-format="YYYY-MM-DD" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="退居理由" prop="check_out_reason">
          <el-input v-model="checkoutForm.check_out_reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkoutVisible = false">キャンセル</el-button>
        <el-button type="warning" :loading="checkingOut" @click="handleCheckout">退居処理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import {
  getApplications, createApplication, updateApplication, deleteApplication,
  approveApplication, rejectApplication,
  getOccupancyHistory, assignRoom, checkoutOccupancy, deleteAllHistory,
  getActiveOccupancy
} from '@/api/occupancy'
import { getResidents } from '@/api/resident'
import { getRooms } from '@/api/room'
import { getDormitories } from '@/api/dormitory'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('application')

// 申請
const appLoading = ref(false)
const applicationData = ref([])
const appTotal = ref(0)
const appQuery = reactive({ page: 1, page_size: 10 })
const applyVisible = ref(false)
const applying = ref(false)
const applyFormRef = ref(null)
const residentOptions = ref([])
const availableRooms = ref([])
const selectedRoomType = ref('')
const dormitoryList = ref([])
const dormitoryTypeOptions = ref([
  { label: '男性寮', value: '男性寮' },
  { label: '女性寮', value: '女性寮' }
])
const applyForm = reactive({
  resident_id: null,
  application_type: '入居',
  preferred_dormitory_type: '',
  preferred_room_id: null,
  expected_date: '',
  expected_check_out_date: '',
  reason: ''
})
const applyRules = {
  resident_id: [{ required: true, message: '入居者を選択してください', trigger: 'change' }],
  expected_date: [{
    validator: (_rule, value, callback) => {
      if (applyForm.application_type === '入居' && !value) {
        callback(new Error('希望入居日を選択してください'))
      } else {
        callback()
      }
    },
    trigger: 'change'
  }]
}

// 審査
const reviewVisible = ref(false)
const reviewing = ref(false)
const reviewAction = ref('approve')
const reviewTarget = ref(null)
const reviewForm = reactive({ comment: '' })

// 在住
const occLoading = ref(false)
const activeData = ref([])
const occTotal = ref(0)
const occQuery = reactive({ page: 1, page_size: 10 })

// 履歴
const histLoading = ref(false)
const historyData = ref([])
const histTotal = ref(0)
const historyQuery = reactive({ q: '', status: '', page: 1, page_size: 10 })

// 退居
const checkoutVisible = ref(false)
const checkingOut = ref(false)
const checkoutTarget = ref(null)
const checkoutFormRef = ref(null)
const checkoutForm = reactive({ check_out_date: '', check_out_reason: '' })
const checkoutRules = {
  check_out_date: [{ required: true, message: '退居日を選択してください', trigger: 'change' }],
  check_out_reason: [{ required: true, message: '退居理由を入力してください', trigger: 'blur' }]
}

// 退居申請時の自動入力
const isCheckout = ref(false)

watch(() => applyForm.application_type, (val) => {
  if (val === '退居' && applyForm.resident_id) {
    fetchResidentActiveOccupancy(applyForm.resident_id)
  } else if (val !== '退居') {
    isCheckout.value = false
    applyForm.preferred_dormitory_type = ''
    applyForm.preferred_room_id = null
    selectedRoomType.value = ''
  }
})

watch(() => applyForm.resident_id, (val) => {
  if (!val) return
  if (applyForm.application_type === '退居') {
    fetchResidentActiveOccupancy(val)
  } else {
    // 入居の場合、入居者の性別に応じて希望寮種別を制限
    const resident = residentOptions.value.find(r => r.id === val)
    if (resident && resident.gender) {
      let dormType = ''
      if (resident.gender === 'male') {
        dormType = '男性寮'
        dormitoryTypeOptions.value = [{ label: '男性寮', value: '男性寮' }]
      } else if (resident.gender === 'female') {
        dormType = '女性寮'
        dormitoryTypeOptions.value = [{ label: '女性寮', value: '女性寮' }]
      }
      applyForm.preferred_dormitory_type = dormType
      applyForm.preferred_room_id = null
      selectedRoomType.value = ''
      fetchAvailableRooms(dormType)
    }
  }
})

async function fetchResidentActiveOccupancy(residentId) {
  try {
    const res = await getActiveOccupancy(residentId)
    const data = res.data || res
    if (data) {
      isCheckout.value = true
      // 寮種別をDBの値から設定
      applyForm.preferred_dormitory_type = data.dormitory_type || ''
      // 部屋番号を設定
      applyForm.preferred_room_id = data.room_id
      selectedRoomType.value = data.room_type || ''
      // 在住中の部屋をavailableRoomsに追加（セレクト表示のため）
      const exists = availableRooms.value.some(r => r.id === data.room_id)
      if (!exists && data.room_id && data.room_name) {
        availableRooms.value.push({
          id: data.room_id,
          name: data.room_name,
          dormitory_name: data.dormitory_name || ''
        })
      }
    }
  } catch (e) {
    // 在住情報がない場合
    isCheckout.value = false
  }
}

function appStatusTag(s) {
  const map = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return map[s] || 'info'
}
function appStatusLabel(s) {
  const map = { pending: '審査中', approved: '承認済', rejected: '却下' }
  return map[s] || s
}

async function fetchApplications() {
  appLoading.value = true
  try {
    const res = await getApplications({ ...appQuery })
    const data = res.data || res
    applicationData.value = data.list || []
    appTotal.value = data.meta?.total || data.total || 0
  } catch (e) { /* ignore */ }
  finally { appLoading.value = false }
}

async function fetchActive() {
  occLoading.value = true
  try {
    const res = await getOccupancyHistory({ status: 'active', ...occQuery })
    const data = res.data || res
    activeData.value = data.list || []
    occTotal.value = data.meta?.total || data.total || 0
  } catch (e) { /* ignore */ }
  finally { occLoading.value = false }
}

async function fetchHistory() {
  histLoading.value = true
  try {
    const params = { ...historyQuery }
    if (!params.q) delete params.q
    if (!params.status) delete params.status
    const res = await getOccupancyHistory(params)
    const data = res.data || res
    historyData.value = data.list || []
    histTotal.value = data.meta?.total || data.total || 0
  } catch (e) { /* ignore */ }
  finally { histLoading.value = false }
}

function searchHistory() {
  historyQuery.page = 1
  fetchHistory()
}

async function fetchAvailableRooms(dormitoryType) {
  try {
    const res = await getRooms({ status: 'available', page: 1, page_size: 9999 })
    const data = res.data || res
    let rooms = (data.data?.list) || data.list || []
    // 寮種別でフィルタリング
    if (dormitoryType) {
      const dormIds = dormitoryList.value
        .filter(d => d.dormitory_type === dormitoryType)
        .map(d => d.id)
      rooms = rooms.filter(r => dormIds.includes(r.dormitoryId))
    }
    availableRooms.value = rooms
  } catch (e) { /* ignore */ }
}

async function fetchDormitories() {
  try {
    const res = await getDormitories({ page: 1, page_size: 9999 })
    const data = res.data || res
    dormitoryList.value = (data.data?.list) || data.list || []
  } catch (e) { /* ignore */ }
}

function onDormitoryTypeChange(val) {
  applyForm.preferred_room_id = null
  selectedRoomType.value = ''
  if (val) {
    fetchAvailableRooms(val)
  } else {
    fetchAvailableRooms()
  }
}

function onRoomChange(val) {
  if (!val) { selectedRoomType.value = ''; return }
  const room = availableRooms.value.find(r => r.id === val)
  selectedRoomType.value = room ? (room.room_type || '-') : ''
}

function openApplyDialog() {
  editApplyId.value = null
  isCheckout.value = false
  dormitoryTypeOptions.value = [
    { label: '男性寮', value: '男性寮' },
    { label: '女性寮', value: '女性寮' }
  ]
  applyForm.resident_id = null
  applyForm.application_type = '入居'
  applyForm.preferred_dormitory_type = ''
  applyForm.preferred_room_id = null
  applyForm.expected_date = ''
  applyForm.expected_check_out_date = ''
  applyForm.reason = ''
  selectedRoomType.value = ''
  applyFormRef.value?.resetFields()
  searchResident('')
  fetchAvailableRooms()
  fetchDormitories()
  applyVisible.value = true
}

async function searchResident(query) {
  try {
    const params = query ? { q: query, page: 1, page_size: 20 } : { page: 1, page_size: 50 }
    const res = await getResidents(params)
    // res = response body after interceptor: { code, message, data: { list, meta } }
    const body = res.data || res
    residentOptions.value = body.list || (Array.isArray(body) ? body : [])
  } catch (e) { /* ignore */ }
}

async function handleSubmitApply() {
  const valid = await applyFormRef.value.validate().catch(() => false)
  if (!valid) return
  applying.value = true
  try {
    if (editApplyId.value) {
      await updateApplication(editApplyId.value, { ...applyForm })
      ElMessage.success('更新しました')
    } else {
      await createApplication({ ...applyForm })
      ElMessage.success('申請しました')
    }
    applyVisible.value = false
    fetchApplications()
  } catch (e) { /* ignore */ }
  finally { applying.value = false }
}

function handleApprove(row) {
  reviewAction.value = 'approve'
  reviewTarget.value = row
  reviewForm.comment = ''
  reviewVisible.value = true
}

function handleReject(row) {
  reviewAction.value = 'reject'
  reviewTarget.value = row
  reviewForm.comment = ''
  reviewVisible.value = true
}

async function handleReview() {
  reviewing.value = true
  try {
    if (reviewAction.value === 'approve') {
      await approveApplication(reviewTarget.value.id, { reviewer_comment: reviewForm.comment })
      ElMessage.success('承認しました')
    } else {
      await rejectApplication(reviewTarget.value.id, { reviewer_comment: reviewForm.comment })
      ElMessage.success('却下しました')
    }
    reviewVisible.value = false
    fetchApplications()
  } catch (e) { /* ignore */ }
  finally { reviewing.value = false }
}

function showAppDetail(row) {
  ElMessage.info(`申請詳細: ID=${row.id}, 状態=${appStatusLabel(row.status)}`)
}

function openEditApply(row) {
  applyForm.resident_id = row.resident_id
  applyForm.application_type = row.application_type || '入居'
  applyForm.preferred_dormitory_type = row.preferred_dormitory_type || ''
  applyForm.preferred_room_id = row.preferred_room_id || null
  applyForm.expected_date = row.expected_date
  applyForm.expected_check_out_date = row.expected_check_out_date || ''
  applyForm.reason = row.reason || ''
  selectedRoomType.value = row.preferred_room_name || ''
  applyFormRef.value?.resetFields()
  editApplyId.value = row.id
  fetchAvailableRooms()
  applyVisible.value = true
}

const editApplyId = ref(null)

async function handleDeleteApply(row) {
  try {
    await ElMessageBox.confirm('この申請を削除しますか？', '確認', { type: 'warning' })
    await deleteApplication(row.id)
    ElMessage.success('削除しました')
    fetchApplications()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('削除に失敗しました')
  }
}

function showOccDetail(row) {
  ElMessage.info(`入居詳細: ${row.resident_name} - ${row.dormitory_name}/${row.room_name}`)
}

function openCheckout(row) {
  checkoutTarget.value = row
  checkoutForm.check_out_date = ''
  checkoutForm.check_out_reason = ''
  checkoutFormRef.value?.resetFields()
  checkoutVisible.value = true
}

async function handleCheckout() {
  const valid = await checkoutFormRef.value.validate().catch(() => false)
  if (!valid) return
  checkingOut.value = true
  try {
    await checkoutOccupancy(checkoutTarget.value.id, { ...checkoutForm })
    ElMessage.success('退居処理しました')
    checkoutVisible.value = false
    fetchActive()
    fetchHistory()
  } catch (e) { /* ignore */ }
  finally { checkingOut.value = false }
}

async function handleDeleteAll() {
  try {
    await ElMessageBox.confirm(
      '全ての入退履歴データを削除しますか？この操作は元に戻せません。',
      '全データ削除',
      { type: 'warning', confirmButtonText: '削除する', cancelButtonText: 'キャンセル' }
    )
    await deleteAllHistory()
    ElMessage.success('全ての入退履歴を削除しました')
    historyQuery.page = 1
    fetchHistory()
    fetchActive()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('削除に失敗しました')
  }
}

onMounted(() => {
  fetchApplications()
  fetchActive()
  fetchHistory()
  fetchDormitories()
})
</script>
