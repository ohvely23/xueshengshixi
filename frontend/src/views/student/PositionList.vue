<template>
  <div class="page-container">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索岗位名称、地点" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8" v-for="position in positionList" :key="position.id">
        <el-card class="position-card custom-card" @click="viewDetail(position)">
          <template #header>
            <div class="position-header">
              <h3>{{ position.positionName }}</h3>
              <el-tag :type="getStatusType(position.status)">
                {{ getStatusText(position.status) }}
              </el-tag>
            </div>
          </template>
          
          <div class="position-content">
            <div class="info-row">
              <el-icon><Location /></el-icon>
              <span>{{ position.workLocation }}</span>
            </div>
            <div class="info-row">
              <el-icon><Money /></el-icon>
              <span class="salary">{{ position.salaryRange }}</span>
            </div>
            <div class="info-row">
              <el-icon><User /></el-icon>
              <span>招聘{{ position.recruitNumber }}人，已招{{ position.hiredNumber }}人</span>
            </div>
            <el-divider />
            <div class="position-footer">
              <span class="company-name">{{ position.companyName }}</span>
              <el-button
                type="primary"
                size="small"
                :disabled="position.status !== 0"
                @click.stop="handleApply(position)"
              >
                立即申请
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next, jumper"
        @current-change="loadPositions"
      />
    </div>
    
    <!-- 申请对话框 -->
    <el-dialog v-model="applyDialogVisible" title="申请岗位" width="600px">
      <el-form :model="applicationForm" label-width="100px">
        <el-form-item label="岗位名称">
          <el-input :value="currentPosition?.positionName" disabled />
        </el-form-item>
        <el-form-item label="求职信">
          <el-input
            v-model="applicationForm.coverLetter"
            type="textarea"
            :rows="5"
            placeholder="请简要介绍自己，说明为什么适合这个岗位"
          />
        </el-form-item>
        <el-form-item label="同步导师">
          <el-switch v-model="applicationForm.sendToTeacher" />
          <span style="margin-left: 10px; color: #909399">是否同时发送给导师</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApply">确定申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPositionList } from '@/api/position'
import { submitApplication } from '@/api/application'
import { ElMessage } from 'element-plus'

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 9,
  total: 0
})

const positionList = ref([])
const applyDialogVisible = ref(false)
const currentPosition = ref(null)

const applicationForm = reactive({
  coverLetter: '',
  sendToTeacher: false
})

onMounted(() => {
  loadPositions()
})

const loadPositions = async () => {
  try {
    const res = await getPositionList({
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword,
      status: 0 // 只显示招聘中的
    })
    positionList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载岗位列表失败：', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadPositions()
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

const viewDetail = (position) => {
  ElMessage.info('查看岗位详情功能')
}

const handleApply = (position) => {
  currentPosition.value = position
  applicationForm.coverLetter = ''
  applicationForm.sendToTeacher = false
  applyDialogVisible.value = true
}

const confirmApply = async () => {
  try {
    await submitApplication({
      positionId: currentPosition.value.id,
      companyId: currentPosition.value.companyId,
      coverLetter: applicationForm.coverLetter,
      sendToTeacher: applicationForm.sendToTeacher ? 1 : 0
    })
    ElMessage.success('申请提交成功！')
    applyDialogVisible.value = false
  } catch (error) {
    console.error('申请失败：', error)
    ElMessage.error(error.response?.data?.message || error.message || '申请失败，请稍后重试')
  }
}

const getStatusType = (status) => {
  const types = { 0: 'success', 1: 'warning', 2: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '招聘中', 1: '暂停投递', 2: '已下架' }
  return texts[status] || '未知'
}
</script>

<style scoped lang="scss">
.position-card {
  margin-bottom: 20px;
  
  .position-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      margin: 0;
      font-size: 18px;
      color: #303133;
    }
  }
  
  .position-content {
    .info-row {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
      color: #606266;
      
      .el-icon {
        margin-right: 8px;
        color: #909399;
      }
      
      .salary {
        color: #f56c6c;
        font-weight: 600;
      }
    }
    
    .position-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .company-name {
        color: #409eff;
        font-weight: 500;
      }
    }
  }
}
</style>

