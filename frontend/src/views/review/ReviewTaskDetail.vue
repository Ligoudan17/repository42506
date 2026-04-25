<template>
  <div class="review-task-detail">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <el-button text @click="goBack">
                <el-icon><ArrowLeft /></el-icon>
                返回
              </el-button>
              <span>任务详情</span>
              <div>
                <template v-if="task.status === 'PENDING'">
                  <el-button type="primary" @click="handleStart">
                    <el-icon><Play /></el-icon>
                    开始任务
                  </el-button>
                </template>
                <template v-if="task.status === 'IN_PROGRESS'">
                  <el-button type="success" @click="handleComplete">
                    <el-icon><CircleCheck /></el-icon>
                    完成任务
                  </el-button>
                </template>
              </div>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="任务名称" :span="2">
              <span class="task-name">{{ task.taskName }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="状态" :span="1">
              <el-tag :type="getStatusType(task.status)" size="large">
                {{ getStatusText(task.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="优先级" :span="1">
              <span :class="getPriorityClass(task.priority)">
                {{ getPriorityText(task.priority) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="关联专利" :span="2">
              <el-button type="primary" link @click="viewPatent(task.patentId)">
                {{ task.patentNumber }} - {{ task.patentTitle }}
              </el-button>
            </el-descriptions-item>
            <el-descriptions-item label="分配人" :span="1">
              {{ task.assignedByName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="负责人" :span="1">
              {{ task.assignedToName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间" :span="1">
              {{ formatDate(task.createTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="截止日期" :span="1">
              <span :class="getDeadlineClass(task.deadline, task.status)">
                {{ task.deadline ? formatDate(task.deadline) : '-' }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="开始时间" :span="1">
              {{ task.startTime ? formatDate(task.startTime) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="完成时间" :span="1">
              {{ task.completeTime ? formatDate(task.completeTime) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="任务描述" :span="2">
              <div class="text-content">{{ task.description || '暂无' }}</div>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card shadow="never" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>审查意见交流</span>
              <el-badge :value="comments.length" class="item" />
            </div>
          </template>

          <div class="comment-form">
            <el-input
              v-model="commentForm.content"
              type="textarea"
              :rows="3"
              placeholder="输入您的意见..."
              maxlength="2000"
              show-word-limit
            />
            <div class="comment-actions">
              <el-switch
                v-model="commentForm.isPublic"
                active-text="公开"
                inactive-text="私密"
              />
              <el-button type="primary" :loading="commentLoading" @click="submitComment">
                <el-icon><ChatDotRound /></el-icon>
                发表意见
              </el-button>
            </div>
          </div>

          <div class="comments-list">
            <div
              class="comment-item"
              v-for="comment in comments"
              :key="comment.id"
            >
              <div class="comment-header">
                <el-avatar :size="40" icon="UserFilled" />
                <div class="comment-user-info">
                  <span class="user-name">{{ comment.userName }}</span>
                  <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                  <el-tag v-if="!comment.isPublic" type="info" size="small">私密</el-tag>
                </div>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-footer">
                <el-button type="primary" link size="small" @click="replyTo(comment)">
                  <el-icon><ChatLineRound /></el-icon>
                  回复
                </el-button>
              </div>

              <div class="replies" v-if="comment.replies && comment.replies.length > 0">
                <div
                  class="reply-item"
                  v-for="reply in comment.replies"
                  :key="reply.id"
                >
                  <el-avatar :size="32" icon="UserFilled" />
                  <div class="reply-content">
                    <span class="user-name">{{ reply.userName }}</span>
                    <span class="reply-text">{{ reply.content }}</span>
                    <span class="comment-time">{{ formatDate(reply.createTime) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <el-empty v-if="comments.length === 0" description="暂无审查意见" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span>任务进度</span>
          </template>
          <el-steps :active="getStep()" direction="vertical">
            <el-step title="创建任务" :description="formatDate(task.createTime)" />
            <el-step title="开始任务" :description="task.startTime ? formatDate(task.startTime) : ''" />
            <el-step title="完成任务" :description="task.completeTime ? formatDate(task.completeTime) : ''" />
          </el-steps>
        </el-card>

        <el-card shadow="never" style="margin-top: 20px;">
          <template #header>
            <span>操作记录</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(action, index) in actionList"
              :key="index"
              :type="action.type"
              :timestamp="action.time"
              placement="top"
            >
              <h4>{{ action.title }}</h4>
              <p style="color: #909399; font-size: 12px;">{{ action.description }}</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="replyDialogVisible"
      title="回复意见"
      width="500px"
    >
      <div class="reply-to-info">
        <el-tag type="info">回复 @{{ replyToComment.userName }}</el-tag>
        <div class="quote-content">{{ replyToComment.content }}</div>
      </div>
      <el-input
        v-model="replyForm.content"
        type="textarea"
        :rows="3"
        placeholder="输入回复内容..."
        style="margin-top: 15px;"
      />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="replyLoading" @click="submitReply">回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getReviewTaskById, startTask, completeTask } from '@/api/reviewTask'
import { getCommentsByTaskId, createComment } from '@/api/reviewComment'

const route = useRoute()
const router = useRouter()

const taskId = computed(() => {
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

const isValidTaskId = computed(() => taskId.value !== null)

const loading = ref(false)
const commentLoading = ref(false)
const replyLoading = ref(false)
const replyDialogVisible = ref(false)
const task = ref({})
const comments = ref([])
const replyToComment = ref({})

const commentForm = reactive({
  reviewTaskId: null,
  content: '',
  isPublic: true,
  parentId: null
})

const replyForm = reactive({
  reviewTaskId: null,
  content: '',
  isPublic: true,
  parentId: null
})

const actionList = computed(() => {
  const actions = []
  if (task.value.createTime) {
    actions.push({
      title: '任务创建',
      description: `由 ${task.value.assignedByName || '系统'} 创建`,
      time: formatDate(task.value.createTime),
      type: 'primary'
    })
  }
  if (task.value.startTime) {
    actions.push({
      title: '任务开始',
      description: `由 ${task.value.assignedToName || '系统'} 开始执行`,
      time: formatDate(task.value.startTime),
      type: 'warning'
    })
  }
  if (task.value.completeTime) {
    actions.push({
      title: '任务完成',
      description: '任务已完成',
      time: formatDate(task.value.completeTime),
      type: 'success'
    })
  }
  return actions.reverse()
})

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

const getStep = () => {
  const s = task.value.status
  if (s === 'COMPLETED') return 3
  if (s === 'IN_PROGRESS') return 2
  return 1
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const goBack = () => {
  router.back()
}

const viewPatent = (id) => {
  router.push(`/patents/${id}`)
}

const handleStart = async () => {
  if (!isValidTaskId.value) {
    ElMessage.warning('无效的任务ID')
    return
  }
  try {
    await startTask(taskId.value)
    ElMessage.success('任务已开始')
    fetchTask()
  } catch (error) {
    console.error('开始任务失败:', error)
    ElMessage.error(error.message || '开始任务失败')
  }
}

const handleComplete = async () => {
  if (!isValidTaskId.value) {
    ElMessage.warning('无效的任务ID')
    return
  }
  try {
    await completeTask(taskId.value)
    ElMessage.success('任务已完成')
    fetchTask()
  } catch (error) {
    console.error('完成任务失败:', error)
    ElMessage.error(error.message || '完成任务失败')
  }
}

const submitComment = async () => {
  if (!isValidTaskId.value) {
    ElMessage.warning('无效的任务ID')
    return
  }
  if (!commentForm.content.trim()) {
    ElMessage.warning('请输入意见内容')
    return
  }
  commentForm.reviewTaskId = taskId.value
  commentLoading.value = true
  try {
    await createComment(commentForm)
    ElMessage.success('发表成功')
    commentForm.content = ''
    fetchComments()
  } catch (error) {
    console.error('发表失败:', error)
    ElMessage.error(error.message || '发表失败')
  } finally {
    commentLoading.value = false
  }
}

const replyTo = (comment) => {
  if (!isValidTaskId.value) {
    ElMessage.warning('无效的任务ID')
    return
  }
  replyToComment.value = comment
  replyForm.reviewTaskId = taskId.value
  replyForm.parentId = comment.id
  replyForm.content = ''
  replyDialogVisible.value = true
}

const submitReply = async () => {
  if (!replyForm.content.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replyLoading.value = true
  try {
    await createComment(replyForm)
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    fetchComments()
  } catch (error) {
    console.error('回复失败:', error)
    ElMessage.error(error.message || '回复失败')
  } finally {
    replyLoading.value = false
  }
}

const fetchTask = async () => {
  if (!isValidTaskId.value) {
    ElMessage.error('无效的任务ID参数')
    router.push('/review-tasks')
    return
  }
  loading.value = true
  try {
    const res = await getReviewTaskById(taskId.value)
    task.value = res.data || {}
  } catch (error) {
    console.error('获取任务详情失败:', error)
    ElMessage.error(error.message || '获取任务详情失败')
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  if (!isValidTaskId.value) {
    return
  }
  try {
    const res = await getCommentsByTaskId(taskId.value)
    comments.value = res.data || []
  } catch (error) {
    console.error('获取评论失败:', error)
    ElMessage.error(error.message || '获取评论失败')
  }
}

onMounted(() => {
  if (!isValidTaskId.value) {
    ElMessage.error('无效的任务ID参数')
    router.push('/review-tasks')
    return
  }
  fetchTask()
  fetchComments()
})
</script>

<style scoped>
.review-task-detail {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.task-name {
  font-size: 18px;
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

.deadline-overdue {
  color: #F56C6C;
  font-weight: 600;
}

.deadline-urgent {
  color: #E6A23C;
  font-weight: 500;
}

.comment-form {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #EBEEF5;
}

.comment-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.comments-list {
  min-height: 100px;
}

.comment-item {
  margin-bottom: 25px;
}

.comment-header {
  display: flex;
  align-items: flex-start;
  margin-bottom: 10px;
}

.comment-user-info {
  margin-left: 12px;
  flex: 1;
}

.user-name {
  font-weight: 600;
  color: #303133;
  margin-right: 8px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  margin-left: 52px;
  padding: 12px;
  background-color: #F5F7FA;
  border-radius: 4px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.comment-footer {
  margin-left: 52px;
  margin-top: 5px;
}

.replies {
  margin-left: 52px;
  margin-top: 10px;
}

.reply-item {
  display: flex;
  align-items: flex-start;
  padding: 10px;
  background-color: #FAFAFA;
  border-left: 3px solid #409EFF;
  margin-bottom: 10px;
}

.reply-content {
  margin-left: 10px;
  flex: 1;
}

.reply-text {
  color: #606266;
  margin: 0 8px;
}

.reply-to-info {
  margin-bottom: 10px;
}

.quote-content {
  margin-top: 8px;
  padding: 10px;
  background-color: #F5F7FA;
  border-radius: 4px;
  color: #606266;
  font-size: 13px;
}
</style>
