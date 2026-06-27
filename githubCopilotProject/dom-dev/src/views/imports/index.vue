<template>
  <div>
    <div class="page-title">データインポート</div>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>ファイルアップロード</span>
          </template>
          <el-form :model="uploadForm" label-width="100px">
            <el-form-item label="インポート種別">
              <el-select v-model="uploadForm.import_type" style="width: 100%;">
                <el-option label="寮情報" value="dormitory" />
                <el-option label="部屋情報" value="room" />
                <el-option label="入居履歴" value="occupancy" />
                <el-option label="入居者情報" value="resident" />
              </el-select>
            </el-form-item>
            <el-form-item label="ファイル">
              <el-upload
                ref="uploadRef"
                :auto-upload="false"
                :show-file-list="true"
                :limit="1"
                accept=".xlsx,.xls"
                :on-change="handleFileChange"
              >
                <el-button type="primary">ファイル選択</el-button>
                <template #tip>
                  <div style="font-size:12px; color:#909399; margin-top:8px;">
                    .xlsx ファイルのみ、最大10MB
                  </div>
                </template>
              </el-upload>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpload" :loading="uploading">アップロード</el-button>
              <el-button @click="downloadTemplate">テンプレートDL</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>
            <span>インポート履歴</span>
          </template>
          <el-table :data="jobList" border stripe v-loading="jobLoading">
            <el-table-column prop="job_id" label="JobID" width="200" show-overflow-tooltip />
            <el-table-column prop="file_name" label="ファイル名" min-width="180" show-overflow-tooltip />
            <el-table-column prop="import_type" label="種別" width="100">
              <template #default="{ row }">{{ typeLabel(row.import_type) }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状態" width="100">
              <template #default="{ row }">
                <el-tag :type="jobStatusTag(row.status)" size="small">
                  {{ jobStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="total_rows" label="総行数" width="80" />
            <el-table-column prop="success_rows" label="成功" width="80" />
            <el-table-column prop="error_rows" label="失敗" width="80" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'pending'" type="primary" link size="small" @click="handleExecute(row)">実行</el-button>
                <el-button type="info" link size="small" @click="showResult(row)">結果</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
            <el-pagination
              v-model:current-page="jobQuery.page"
              v-model:page-size="jobQuery.page_size"
              :total="jobTotal"
              :page-sizes="[5, 10, 20]"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchJobs"
              @current-change="fetchJobs"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 結果ダイアログ -->
    <el-dialog v-model="resultVisible" title="インポート結果" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ファイル名">{{ resultData.file_name }}</el-descriptions-item>
        <el-descriptions-item label="種別">{{ typeLabel(resultData.import_type) }}</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag :type="jobStatusTag(resultData.status)" size="small">{{ jobStatusLabel(resultData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="総行数">{{ resultData.total_rows }}</el-descriptions-item>
        <el-descriptions-item label="成功">{{ resultData.success_rows }}</el-descriptions-item>
        <el-descriptions-item label="失敗">{{ resultData.error_rows }}</el-descriptions-item>
      </el-descriptions>
      <el-table v-if="errors.length > 0" :data="errors" border stripe style="margin-top: 16px;" max-height="300">
        <el-table-column prop="row" label="行" width="80" />
        <el-table-column prop="column" label="列" width="120" />
        <el-table-column prop="message" label="エラー内容" min-width="300" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { uploadImportFile, getImportJobs, getImportResult, executeImport } from '@/api/imports'
import { ElMessage, ElMessageBox } from 'element-plus'

const uploading = ref(false)
const jobLoading = ref(false)
const uploadRef = ref(null)
const selectedFile = ref(null)
const jobList = ref([])
const jobTotal = ref(0)
const resultVisible = ref(false)
const resultData = ref({})
const errors = ref([])

const uploadForm = reactive({ import_type: 'dormitory' })
const jobQuery = reactive({ page: 1, page_size: 10 })

function typeLabel(t) {
  const map = { dormitory: '寮情報', room: '部屋情報', occupancy: '入居履歴', resident: '入居者情報' }
  return map[t] || t
}

function jobStatusTag(s) {
  const map = { pending: 'info', processing: 'warning', done: 'success', failed: 'danger' }
  return map[s] || 'info'
}

function jobStatusLabel(s) {
  const map = { pending: '待機中', processing: '処理中', done: '完了', failed: '失敗' }
  return map[s] || s
}

function handleFileChange(file) {
  selectedFile.value = file.raw
}

async function handleUpload() {
  if (!selectedFile.value) {
    ElMessage.warning('ファイルを選択してください')
    return
  }
  if (!uploadForm.import_type) {
    ElMessage.warning('インポート種別を選択してください')
    return
  }
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    formData.append('import_type', uploadForm.import_type)
    await uploadImportFile(formData)
    ElMessage.success('アップロードしました')
    selectedFile.value = null
    uploadRef.value?.clearFiles()
    fetchJobs()
  } catch (e) { /* ignore */ }
  finally { uploading.value = false }
}

function downloadTemplate() {
  ElMessage.info('テンプレートダウンロード機能は準備中です')
}

async function fetchJobs() {
  jobLoading.value = true
  try {
    const res = await getImportJobs({ ...jobQuery })
    const data = res.data || res
    jobList.value = data.list || []
    jobTotal.value = data.meta?.total || data.total || 0
  } catch (e) { /* ignore */ }
  finally { jobLoading.value = false }
}

async function handleExecute(row) {
  try {
    await ElMessageBox.confirm('インポートを実行しますか？', '確認', {
      confirmButtonText: '実行',
      cancelButtonText: 'キャンセル',
      type: 'warning'
    })
    await executeImport(row.job_id)
    ElMessage.success('インポートを開始しました')
    fetchJobs()
  } catch (e) { /* ignore */ }
}

async function showResult(row) {
  try {
    const res = await getImportResult(row.job_id)
    const data = res.data || res
    resultData.value = data
    try {
      errors.value = data.error_detail ? (typeof data.error_detail === 'string' ? JSON.parse(data.error_detail).errors : data.error_detail.errors || []) : []
    } catch (e) {
      errors.value = []
    }
    resultVisible.value = true
  } catch (e) { /* ignore */ }
}

onMounted(fetchJobs)
</script>
