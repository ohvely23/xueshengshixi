<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实习结束确认</span>
        </div>
      </template>
      
      <el-table :data="applicationList" style="width: 100%">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="positionName" label="实习岗位" width="180" />
        <el-table-column prop="companyName" label="实习企业" width="200" />
        <el-table-column label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="companyFeedback" label="企业反馈" show-overflow-tooltip />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleConfirm(row)">确认完成</el-button>
            <el-button size="small" type="warning" @click="handleReject(row)">驳回</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getApplicationsByTeacher, updateApplicationStatus } from '@/api/application'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/date'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const applicationList = ref([])

onMounted(() => {
  loadApplications()
})

const loadApplications = async () => {
  try {
    const res = await getApplicationsByTeacher({
      teacherId: userStore.userInfo.userId,
      status: 5, // 只查询实习结束待确认的申请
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

const handleConfirm = async (row) => {
  ElMessageBox.confirm('确认该学生已完成实习吗？', '提示', {
    type: 'success',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    try {
      await updateApplicationStatus(row.id, 6, '导师已确认实习完成')
      ElMessage.success('已确认完成')
      loadApplications()
    } catch (error) {
      console.error('操作失败：', error)
      ElMessage.error('操作失败')
    }
  })
}

const handleReject = async (row) => {
  ElMessageBox.prompt('请输入驳回原因', '驳回', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async ({ value }) => {
    try {
      // 驳回后恢复为已录用状态
      await updateApplicationStatus(row.id, 3, value || '导师驳回实习结束申请')
      ElMessage.success('已驳回')
      loadApplications()
    } catch (error) {
      console.error('操作失败：', error)
      ElMessage.error('操作失败')
    }
  })
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>

