<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card card-patent">
          <div class="card-content">
            <div>
              <div class="stat-value">{{ stats.patentCount }}</div>
              <div class="stat-label">专利总数</div>
            </div>
            <el-icon size="48" class="card-icon"><Document /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card card-pending">
          <div class="card-content">
            <div>
              <div class="stat-value">{{ stats.pendingTasks }}</div>
              <div class="stat-label">待处理任务</div>
            </div>
            <el-icon size="48" class="card-icon"><Clock /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card card-progress">
          <div class="card-content">
            <div>
              <div class="stat-value">{{ stats.inProgressTasks }}</div>
              <div class="stat-label">进行中任务</div>
            </div>
            <el-icon size="48" class="card-icon"><Loading /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card card-completed">
          <div class="card-content">
            <div>
              <div class="stat-value">{{ stats.completedTasks }}</div>
              <div class="stat-label">已完成任务</div>
            </div>
            <el-icon size="48" class="card-icon"><CircleCheck /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近专利</span>
              <el-button type="primary" text @click="$router.push('/patents')">
                查看全部
              </el-button>
            </div>
          </template>
          <el-table :data="recentPatents" v-loading="patentLoading" style="width: 100%">
            <el-table-column prop="patentNumber" label="专利号" width="150" />
            <el-table-column prop="title" label="专利名称" min-width="200" show-overflow-tooltip />
            <el-table-column prop="patentType" label="类型" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button type="primary" link @click="viewPatent(scope.row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的任务</span>
              <el-button type="primary" text @click="$router.push('/review-tasks')">
                查看全部
              </el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="task in myTasks"
              :key="task.id"
              :type="getTaskType(task.status)"
              :timestamp="formatDate(task.createTime)"
              placement="top"
            >
              <h4>{{ task.taskName }}</h4>
              <p style="color: #606266; font-size: 13px;">
                状态：<el-tag size="small" :type="getTaskTagType(task.status)">{{ getTaskStatusText(task.status) }}</el-tag>
              </p>
              <p style="color: #909399; font-size: 12px; margin-top: 5px;">
                专利：{{ task.patentTitle }}
              </p>
            </el-timeline-item>
            <el-timeline-item v-if="myTasks.length === 0" type="info">
              <p>暂无任务</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPatentList } from '@/api/patent'
import { getAssignedToMe } from '@/api/reviewTask'

const router = useRouter()

const patentLoading = ref(false)
const recentPatents = ref([])
const myTasks = ref([])

const stats = reactive({
  patentCount: 0,
  pendingTasks: 0,
  inProgressTasks: 0,
  completedTasks: 0
})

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

const getTaskType = (status) => {
  const types = {
    PENDING: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success'
  }
  return types[status] || 'info'
}

const getTaskTagType = (status) => {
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

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const viewPatent = (id) => {
  router.push(`/patents/${id}`)
}

const fetchData = async () => {
  patentLoading.value = true
  try {
    const patentRes = await getPatentList({ page: 1, size: 5 })
    recentPatents.value = patentRes.data?.records || []
    stats.patentCount = patentRes.data?.total || 0

    const taskRes = await getAssignedToMe(1, 10)
    myTasks.value = taskRes.data?.records || []
    
    const tasks = taskRes.data?.records || []
    stats.pendingTasks = tasks.filter(t => t.status === 'PENDING').length
    stats.inProgressTasks = tasks.filter(t => t.status === 'IN_PROGRESS').length
    stats.completedTasks = tasks.filter(t => t.status === 'COMPLETED').length
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    patentLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.card-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.card-icon {
  opacity: 0.5;
}

.card-patent .stat-value {
  color: #409EFF;
}

.card-pending .stat-value {
  color: #E6A23C;
}

.card-progress .stat-value {
  color: #67C23A;
}

.card-completed .stat-value {
  color: #909399;
}

.content-row {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}
</style>
