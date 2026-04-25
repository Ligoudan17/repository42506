<template>
  <div class="search-page">
    <el-card shadow="never" class="search-form-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="关键词">
              <el-input v-model="searchForm.keyword" placeholder="专利号/名称/摘要/说明书" clearable>
                <template #append>
                  <el-button type="primary" @click="handleSearch">
                    <el-icon><Search /></el-icon>
                  </el-button>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="专利号">
              <el-input v-model="searchForm.patentNumber" placeholder="请输入专利号" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="专利名称">
              <el-input v-model="searchForm.title" placeholder="请输入专利名称" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="申请人">
              <el-input v-model="searchForm.applicant" placeholder="请输入申请人" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="发明人">
              <el-input v-model="searchForm.inventor" placeholder="请输入发明人" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="IPC号">
              <el-input v-model="searchForm.ipcNumber" placeholder="请输入IPC号" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="专利类型">
              <el-select v-model="searchForm.patentType" placeholder="全部类型" clearable style="width: 100%">
                <el-option label="发明专利" value="INVENTION" />
                <el-option label="实用新型" value="UTILITY" />
                <el-option label="外观设计" value="DESIGN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="专利状态">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 100%">
                <el-option label="待审核" value="PENDING" />
                <el-option label="审核中" value="REVIEWING" />
                <el-option label="已授权" value="APPROVED" />
                <el-option label="已驳回" value="REJECTED" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="申请日期">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
                @change="handleDateChange"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item style="margin-bottom: 0;">
          <el-button type="primary" size="large" @click="handleSearch">
            <el-icon><Search /></el-icon>
            检索
          </el-button>
          <el-button size="large" @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="result-card" v-if="hasSearched">
      <template #header>
        <div class="result-header">
          <span>检索结果 <el-tag type="info">{{ total }} 条</el-tag></span>
        </div>
      </template>

      <div class="result-list" v-loading="loading">
        <div class="result-item" v-for="item in resultList" :key="item.id" @click="viewDetail(item.id)">
          <div class="item-header">
            <span class="item-title">{{ item.title }}</span>
            <el-tag :type="getStatusType(item.status)" size="small">
              {{ getStatusText(item.status) }}
            </el-tag>
          </div>
          <div class="item-meta">
            <span class="meta-item">
              <el-icon><Document /></el-icon>
              专利号：{{ item.patentNumber }}
            </span>
            <span class="meta-item">
              <el-icon><User /></el-icon>
              申请人：{{ item.applicant || '-' }}
            </span>
            <span class="meta-item">
              <el-icon><UserFilled /></el-icon>
              发明人：{{ item.inventor || '-' }}
            </span>
            <span class="meta-item">
              <el-icon><Collection /></el-icon>
              类型：{{ getPatentTypeText(item.patentType) }}
            </span>
            <span class="meta-item" v-if="item.applicationDate">
              <el-icon><Calendar /></el-icon>
              申请日期：{{ item.applicationDate }}
            </span>
          </div>
          <div class="item-summary" v-if="item.summary">
            {{ item.summary }}
          </div>
        </div>

        <el-empty v-if="resultList.length === 0" description="暂无检索结果" />
      </div>

      <el-pagination
        v-model:current-page="searchForm.page"
        v-model:page-size="searchForm.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="handleSearch"
        style="margin-top: 20px; justify-content: center; display: flex;"
      />
    </el-card>

    <div class="empty-tip" v-else>
      <el-empty description="请输入检索条件开始检索">
        <el-button type="primary" @click="showAll">查看全部专利</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { getPatentList } from '@/api/patent'

const router = useRouter()

const loading = ref(false)
const hasSearched = ref(false)
const resultList = ref([])
const total = ref(0)
const dateRange = ref([])

const searchForm = reactive({
  keyword: '',
  patentNumber: '',
  title: '',
  applicant: '',
  inventor: '',
  patentType: '',
  status: '',
  ipcNumber: '',
  applicationDateStart: null,
  applicationDateEnd: null,
  page: 1,
  size: 10
})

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

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    searchForm.applicationDateStart = val[0]
    searchForm.applicationDateEnd = val[1]
  } else {
    searchForm.applicationDateStart = null
    searchForm.applicationDateEnd = null
  }
}

const handleSearch = async () => {
  loading.value = true
  hasSearched.value = true
  try {
    const res = await getPatentList(searchForm)
    resultList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('检索失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    if (key === 'page') {
      searchForm[key] = 1
    } else if (key === 'size') {
      searchForm[key] = 10
    } else {
      searchForm[key] = null
    }
  })
  dateRange.value = []
}

const showAll = () => {
  searchForm.page = 1
  handleSearch()
}

const viewDetail = (id) => {
  router.push(`/patents/${id}`)
}
</script>

<style scoped>
.search-page {
  padding: 0;
}

.search-form-card {
  margin-bottom: 20px;
}

.result-card {
  padding: 0;
}

.result-header {
  font-weight: 600;
}

.result-list {
  min-height: 200px;
}

.result-item {
  padding: 20px;
  border-bottom: 1px solid #EBEEF5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.result-item:hover {
  background-color: #F5F7FA;
}

.result-item:last-child {
  border-bottom: none;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.item-title {
  font-size: 16px;
  font-weight: 600;
  color: #409EFF;
}

.item-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #606266;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-summary {
  font-size: 14px;
  color: #909399;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.empty-tip {
  padding: 100px 0;
}
</style>
