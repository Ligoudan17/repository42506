<template>
  <div class="review-task-list">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="我负责的" name="assignedToMe" />
            <el-tab-pane label="我分配的" name="assignedByMe" />
          </el-tabs>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建任务
          </el-button>
        </div>
      </template>

      <el-table
        :data="tableData"
        v-loading="loading"
        style="width: 100%"
        @row-click="handleRowClick"
        :row-style="{ cursor: 'pointer' }"
      >
        <el-table-column prop="taskName" label="任务名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="patentNumber" label="专利号" width="150">
          <template #default="scope">
            <el-button type="primary" link @click.stop="viewPatent(scope.row.patentId)">
              {{ scope.row.patentNumber }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="patentTitle" label="专利名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="assignedByName" label="分配人" width="100" />
        <el-table-column prop="assignedToName" label="负责人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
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
        <el-table-column prop="deadline" label="截止日期" width="160">
          <template #default="scope">
            <span :class="getDeadlineClass(scope.row.deadline, scope.row.status)">
              {{ scope.row.deadline ? formatDate(scope.row.deadline) : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click.stop="viewDetail(scope.row.id)">查看</el-button>
            <template v-if="scope.row.status === 'PENDING'">
              <el-button type="success" link @click.stop="startTask(scope.row.id)">开始</el-button>
            </template>
            <template v-if="scope.row.status === 'IN_PROGRESS'">
              <el-button type="success" link @click.stop="completeTask(scope.row.id)">完成</el-button>
            </template>
            <el-button type="danger" link @click.stop="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end; display: flex;"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
    >
      <el-form
        ref="taskFormRef"
        :model="taskForm"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="关联专利" prop="patentId">
          <el-select
            v-model="taskForm.patentId"
            placeholder="请选择专利"
            filterable
            style="width: 100%"
            @change="handlePatentChange"
          >
            <el-option
              v-for="patent in patentOptions"
              :key="patent.id"
              :label="`${patent.patentNumber} - ${patent.title}`"
              :value="patent.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="taskForm.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="taskForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入任务描述"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人" prop="assignedToId">
              <el-select
                v-model="taskForm.assignedToId"
                placeholder="请选择负责人"
                filterable
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="user in userOptions"
                  :key="user.id"
                  :label="user.realName"
                  :value="user.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-radio-group v-model="taskForm.priority">
                <el-radio :label="1">高</el-radio>
                <el-radio :label="2">中</el-radio>
                <el-radio :label="3">低</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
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
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, getCurrentInstance, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAssignedToMe, getAssignedByMe, createReviewTask, updateReviewTask, deleteReviewTask, startTask, completeTask } from '@/api/reviewTask'
import { getPatentList } from '@/api/patent'

const router = useRouter()
const { proxy } = getCurrentInstance()

const activeTab = ref('assignedToMe')
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const patentOptions = ref([])
const userOptions = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const taskForm = reactive({
  id: null,
  patentId: null,
  taskName: '',
  description: '',
  assignedToId: null,
  priority: 2,
  deadline: null
})

const rules = {
  patentId: [
    { required: true, message: '请选择关联专利', trigger: 'change' }
  ],
  taskName: [
    { required: true, message: '请输入任务名称', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑任务' : '新建任务')

const getStatusType = (status) => {
  const types = {
    PENDING: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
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

const getDeadlineClass = (deadline, status) => {
  if (status === 'COMPLETED') return ''
  if (!deadline) return ''
  const now = new Date()
  const d = new Date(deadline)
  const diff = d - now
  if (diff < 0) return 'deadline-overdue'
  if (diff < 3 * 24 * 60 * 60 * 1000) return 'deadline-urgent'
  return ''
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const fetchData = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'assignedToMe') {
      res = await getAssignedToMe(pagination.page, pagination.size)
    } else {
      res = await getAssignedByMe(pagination.page, pagination.size)
    }
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('获取任务列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchPatents = async () => {
  try {
    const res = await getPatentList({ page: 1, size: 100 })
    patentOptions.value = res.data?.records || []
  } catch (error) {
    console.error('获取专利列表失败:', error)
  }
}

const handleTabChange = () => {
  pagination.page = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.keys(taskForm).forEach(key => {
    if (key === 'priority') {
      taskForm[key] = 2
    } else {
      taskForm[key] = null
    }
  })
  fetchPatents()
  dialogVisible.value = true
}

const handlePatentChange = (patentId) => {
  const patent = patentOptions.value.find(p => p.id === patentId)
  if (patent) {
    taskForm.taskName = `审查专利：${patent.title}`
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该任务吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteReviewTask(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const startTask = async (id) => {
  try {
    await startTask(id)
    ElMessage.success('任务已开始')
    fetchData()
  } catch (error) {
    console.error('开始任务失败:', error)
  }
}

const completeTask = async (id) => {
  try {
    await completeTask(id)
    ElMessage.success('任务已完成')
    fetchData()
  } catch (error) {
    console.error('完成任务失败:', error)
  }
}

const handleRowClick = (row) => {
  viewDetail(row.id)
}

const viewDetail = (id) => {
  router.push(`/review-tasks/${id}`)
}

const viewPatent = (id) => {
  router.push(`/patents/${id}`)
}

const handleSubmit = async () => {
  const valid = await proxy.$refs.taskFormRef.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateReviewTask(taskForm.id, taskForm)
      ElMessage.success('更新成功')
    } else {
      await createReviewTask(taskForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.review-task-list {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.deadline-overdue {
  color: #F56C6C;
  font-weight: 600;
}

.deadline-urgent {
  color: #E6A23C;
  font-weight: 500;
}
</style>
