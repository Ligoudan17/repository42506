<template>
  <div class="patent-list">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" label-position="right" label-width="80px">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="专利号/名称/摘要" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.patentType" placeholder="全部类型" clearable style="width: 120px">
            <el-option label="发明专利" value="INVENTION" />
            <el-option label="实用新型" value="UTILITY" />
            <el-option label="外观设计" value="DESIGN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="审核中" value="REVIEWING" />
            <el-option label="已授权" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span>专利列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增专利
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
        <el-table-column prop="patentNumber" label="专利号" width="160" />
        <el-table-column prop="title" label="专利名称" min-width="250" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="150" show-overflow-tooltip />
        <el-table-column prop="inventor" label="发明人" width="120" show-overflow-tooltip />
        <el-table-column prop="patentType" label="类型" width="100">
          <template #default="scope">
            <span>{{ getPatentTypeText(scope.row.patentType) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applicationDate" label="申请日期" width="110">
          <template #default="scope">
            {{ scope.row.applicationDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click.stop="viewDetail(scope.row.id)">查看</el-button>
            <el-button type="primary" link @click.stop="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click.stop="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="searchForm.page"
        v-model:page-size="searchForm.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end; display: flex;"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="patentFormRef"
        :model="patentForm"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专利号" prop="patentNumber">
              <el-input v-model="patentForm.patentNumber" placeholder="请输入专利号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专利名称" prop="title">
              <el-input v-model="patentForm.title" placeholder="请输入专利名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="patentForm.summary" type="textarea" :rows="2" placeholder="请输入摘要" />
        </el-form-item>
        <el-form-item label="说明书" prop="description">
          <el-input v-model="patentForm.description" type="textarea" :rows="4" placeholder="请输入说明书内容" />
        </el-form-item>
        <el-form-item label="权利要求" prop="claims">
          <el-input v-model="patentForm.claims" type="textarea" :rows="3" placeholder="请输入权利要求" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="申请人" prop="applicant">
              <el-input v-model="patentForm.applicant" placeholder="请输入申请人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发明人" prop="inventor">
              <el-input v-model="patentForm.inventor" placeholder="请输入发明人" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专利类型" prop="patentType">
              <el-select v-model="patentForm.patentType" placeholder="请选择专利类型" style="width: 100%">
                <el-option label="发明专利" value="INVENTION" />
                <el-option label="实用新型" value="UTILITY" />
                <el-option label="外观设计" value="DESIGN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="patentForm.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="待审核" value="PENDING" />
                <el-option label="审核中" value="REVIEWING" />
                <el-option label="已授权" value="APPROVED" />
                <el-option label="已驳回" value="REJECTED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="申请日期" prop="applicationDate">
              <el-date-picker
                v-model="patentForm.applicationDate"
                type="date"
                placeholder="选择申请日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公开日期" prop="publicationDate">
              <el-date-picker
                v-model="patentForm.publicationDate"
                type="date"
                placeholder="选择公开日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="IPC号" prop="ipcNumber">
              <el-input v-model="patentForm.ipcNumber" placeholder="请输入IPC号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先权号" prop="priorityNumber">
              <el-input v-model="patentForm.priorityNumber" placeholder="请输入优先权号" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, getCurrentInstance, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPatentList, createPatent, updatePatent, deletePatent } from '@/api/patent'

const router = useRouter()
const { proxy } = getCurrentInstance()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const total = ref(0)

const searchForm = reactive({
  keyword: '',
  patentType: '',
  status: '',
  page: 1,
  size: 10
})

const patentForm = reactive({
  id: null,
  patentNumber: '',
  title: '',
  summary: '',
  description: '',
  claims: '',
  applicant: '',
  inventor: '',
  patentType: '',
  status: 'PENDING',
  applicationDate: null,
  publicationDate: null,
  grantDate: null,
  ipcNumber: '',
  priorityNumber: '',
  priorityDate: null
})

const rules = {
  patentNumber: [
    { required: true, message: '请输入专利号', trigger: 'blur' }
  ],
  title: [
    { required: true, message: '请输入专利名称', trigger: 'blur' }
  ],
  patentType: [
    { required: true, message: '请选择专利类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const dialogTitle = () => isEdit.value ? '编辑专利' : '新增专利'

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

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getPatentList(searchForm)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('获取专利列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.page = 1
  fetchData()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.patentType = ''
  searchForm.status = ''
  searchForm.page = 1
  fetchData()
}

const handleSizeChange = () => {
  fetchData()
}

const handleCurrentChange = () => {
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.keys(patentForm).forEach(key => {
    patentForm[key] = key === 'status' ? 'PENDING' : null
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(patentForm, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该专利吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deletePatent(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleRowClick = (row) => {
  viewDetail(row.id)
}

const viewDetail = (id) => {
  router.push(`/patents/${id}`)
}

const handleSubmit = async () => {
  const valid = await proxy.$refs.patentFormRef.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updatePatent(patentForm.id, patentForm)
      ElMessage.success('更新成功')
    } else {
      await createPatent(patentForm)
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
.patent-list {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}
</style>
