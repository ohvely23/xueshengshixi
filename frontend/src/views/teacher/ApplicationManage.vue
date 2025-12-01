<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>学生求职申请</span>
      </template>
      
      <el-table :data="applicationList" style="width: 100%">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="positionName" label="申请岗位" width="200" show-overflow-tooltip />
        <el-table-column prop="companyName" label="企业名称" width="200" show-overflow-tooltip />
        <el-table-column label="申请状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="coverLetter" label="求职信" show-overflow-tooltip />
        <el-table-column label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="loadApplications"
        />
      </div>
    </el-card>
    
    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="申请详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学生姓名">{{ currentDetail.studentName }}</el-descriptions-item>
        <el-descriptions-item label="申请状态">
          <el-tag :type="getStatusType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="岗位名称" :span="2">{{ currentDetail.positionName }}</el-descriptions-item>
        <el-descriptions-item label="企业名称" :span="2">{{ currentDetail.companyName }}</el-descriptions-item>
        <el-descriptions-item label="申请时间" :span="2">
          {{ formatDateTime(currentDetail.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="求职信" :span="2">
          <div style="white-space: pre-wrap">{{ currentDetail.coverLetter || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="企业反馈" :span="2">
          <div style="white-space: pre-wrap">{{ currentDetail.companyFeedback || '暂无反馈' }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getApplicationsByTeacher } from '@/api/application'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const applicationList = ref([])
const detailDialogVisible = ref(false)
const currentDetail = ref({})

onMounted(() => {
  loadApplications()
})

const loadApplications = async () => {
  try {
    const res = await getApplicationsByTeacher({
      teacherId: userStore.userInfo.userId,
      current: pagination.current,
      size: pagination.size
    })
    applicationList.value = res.data.records || []
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载申请列表失败：', error)
    ElMessage.error('加载失败，请稍后重试')
  }
}

const viewDetail = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'primary',
    2: 'warning',
    3: 'success',
    4: 'danger',
    5: 'warning',
    6: 'success'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    0: '待审核',
    1: '已查看',
    2: '面试通知',
    3: '已录用',
    4: '已拒绝',
    5: '实习结束待确认',
    6: '实习已完成'
  }
  return texts[status] || '未知'
}
</script>

<style scoped lang="scss">
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>

