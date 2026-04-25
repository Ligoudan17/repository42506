<template>
  <div class="patent-detail">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <el-button text @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <span>专利详情</span>
          <div>
            <el-button type="primary" @click="handleEdit">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="primary" @click="createTask">
              <el-icon><Plus /></el-icon>
              新建审查任务
            </el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border v-loading="loading">
        <el-descriptions-item label="专利号" :span="1">
          {{ patent.patentNumber }}
        </el-descriptions-item>
        <el-descriptions-item label="专利类型" :span="1">
          {{ getPatentTypeText(patent.patentType) }}
        </el-descriptions-item>
        <el-descriptions-item label="专利名称" :span="2">
          <span class="patent-title">{{ patent.title }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="当前状态" :span="1">
          <el-tag :type="getStatusType(patent.status)">
            {{ getStatusText(patent.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分配人" :span="1">
          {{ patent.assignedToName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="申请人" :span="1">
          {{ patent.applicant || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="发明人" :span="1">
          {{ patent.inventor || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="IPC号" :span="1">
          {{ patent.ipcNumber || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="优先权号" :span="1">
          {{ patent.priorityNumber || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="申请日期" :span="1">
          {{ patent.applicationDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="公开日期" :span="1">
          {{ patent.publicationDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="授权日期" :span="1">
          {{ patent.grantDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="优先权日" :span="1">
          {{ patent.priorityDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="摘要" :span="2">
          <div class="text-content">{{ patent.summary || '暂无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="说明书" :span="2">
          <div class="text-content">{{ patent.description || '暂无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="权利要求" :span="2">
          <div class="text-content">{{ patent.claims || '暂无' }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>相关审查任务</span>
          <el-button type="primary" text @click="createTask">
            <el-icon><Plus /></el-icon>
            新建
          </el-button>
        </div>
      </template>
      <el-table :data="taskList" v-loading="taskLoading" style="width: 100%">
        <el-table-column prop="taskName" label="任务名称" min-width="200" />
        <el-table-column prop="assignedByName" label="分配人" width="120" />
        <el-table-column prop="assignedToName" label="负责人" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getTaskStatusType(scope.row.status)" size="small">
              {{ getTaskStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="scope">
            <span :class="getPriorityClass(scope.row.priority)">
              {{ getPriorityText(scope.row.priority) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止日期" width="120">
          <template #default="scope">
            {{ scope.row.deadline ? formatDate(scope.row.deadline) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" link @click="viewTask(scope.row.id)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="taskDialogVisible"
      title="新建审查任务"
      width="600px"
    >
      <el-form :model="taskForm" :rules="taskRules" label-width="100px">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="taskForm.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input v-model="taskForm.description" type="textarea" :rows="3" placeholder="请输入任务描述" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-radio-group v-model="taskForm.priority">
            <el-radio :label="1">高</el-radio>
            <el-radio :label="2">中</el-radio>
            <el-radio :label="3">低</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker
            v-model="taskForm.deadline"
            type="datetime"
            placeholder="选择截止日期"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="taskSubmitLoading" @click="submitTask">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPatentById } from '@/api/patent'
import { getTasksByPatentId, createReviewTask } from '@/api/reviewTask'

const route = useRoute()
const router = useRouter()

const patentId = computed(() => {
  const id = route.params.id
  if (!id) {
    return null
  }
  const numId = Number(id)
  if (isNaN(numId) || numId <= 0) {
    return null
  }
  return numId
})

const isValidPatentId = computed(() => patentId.value !== null)

const loading = ref(false)
const taskLoading = ref(false)
const taskSubmitLoading = ref(false)
const taskDialogVisible = ref(false)
const patent = ref({})
const taskList = ref([])

const taskForm = reactive({
  patentId: null,
  taskName: '',
  description: '',
  priority: 2,
  deadline: null
})

const taskRules = {
  taskName: [
    { required: true, message: '请输入任务名称', trigger: 'blur' }
  ]
}

const getPatentTypeText = (type) => {
  const texts = {
    INVENTION: '发明专利',
    UTILITY: '实用新型',
    DESIGN: '外观设计'
  }
  return texts[type] || type
}

const getStatusType = (status) => {
  const types = {
    PENDING: 'info',
    REVIEWING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待审核',
    REVIEWING: '审核中',
    APPROVED: '已授权',
    REJECTED: '已驳回'
  }
  return texts[status] || status
}

const getTaskStatusType = (status) => {
  const types = {
    PENDING: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success'
  }
  return types[status] || 'info'
}

const getTaskStatusText = (status) => {
  const texts = {
    PENDING: '待处理',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成'
  }
  return texts[status] || status
}

const getPriorityText = (priority) => {
  const texts = { 1: '高', 2: '中', 3: '低' }
  return texts[priority] || '中'
}

const getPriorityClass = (priority) => {
  const classes = { 1: 'priority-high', 2: 'priority-medium', 3: 'priority-low' }
  return classes[priority] || 'priority-medium'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const goBack = () => {
  router.back()
}

const handleEdit = () => {
  ElMessage.info('功能开发中')
}

const createTask = () => {
  if (!isValidPatentId.value) {
    ElMessage.warning('无效的专利ID')
    return
  }
  if (!patent.value.id) {
    ElMessage.warning('专利数据尚未加载完成，请稍后重试')
    return
  }
  taskForm.patentId = patentId.value
  taskForm.taskName = patent.value.title ? `审查专利：${patent.value.title}` : ''
  taskForm.description = ''
  taskForm.priority = 2
  taskForm.deadline = null
  taskDialogVisible.value = true
}

const viewTask = (id) => {
  router.push(`/review-tasks/${id}`)
}

const submitTask = async () => {
  taskSubmitLoading.value = true
  try {
    await createReviewTask(taskForm)
    ElMessage.success('任务创建成功')
    taskDialogVisible.value = false
    fetchTasks()
  } catch (error) {
    console.error('创建任务失败:', error)
    ElMessage.error(error.message || '创建任务失败')
  } finally {
    taskSubmitLoading.value = false
  }
}

const fetchPatent = async () => {
  if (!isValidPatentId.value) {
    ElMessage.error('无效的专利ID参数')
    router.push('/patents')
    return
  }
  loading.value = true
  try {
    const res = await getPatentById(patentId.value)
    patent.value = res.data || {}
  } catch (error) {
    console.error('获取专利详情失败:', error)
    ElMessage.error(error.message || '获取专利详情失败')
  } finally {
    loading.value = false
  }
}

const fetchTasks = async () => {
  if (!isValidPatentId.value) {
    return
  }
  taskLoading.value = true
  try {
    const res = await getTasksByPatentId(patentId.value, 1, 100)
    taskList.value = res.data?.records || []
  } catch (error) {
    console.error('获取任务列表失败:', error)
    ElMessage.error(error.message || '获取任务列表失败')
  } finally {
    taskLoading.value = false
  }
}

onMounted(() => {
  if (!isValidPatentId.value) {
    ElMessage.error('无效的专利ID参数')
    router.push('/patents')
    return
  }
  fetchPatent()
  fetchTasks()
})
</script>

<style scoped>
.patent-detail {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.patent-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.text-content {
  white-space: pre-wrap;
  line-height: 1.6;
  color: #606266;
}

.priority-high {
  color: #F56C6C;
  font-weight: 600;
}

.priority-medium {
  color: #E6A23C;
  font-weight: 500;
}

.priority-low {
  color: #909399;
}
</style>
