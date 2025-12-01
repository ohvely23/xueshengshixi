<template>
  <div class="page-container">
    <el-card>
      <el-table :data="applicationList" style="width: 100%">
        <el-table-column prop="positionName" label="岗位名称" width="200" />
        <el-table-column prop="companyName" label="公司名称" width="200" />
        <el-table-column label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="companyFeedback" label="企业反馈" show-overflow-tooltip />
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
import { getApplicationsByStudent } from '@/api/application'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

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
    const res = await getApplicationsByStudent({
      current: pagination.current,
      size: pagination.size
    })
    applicationList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载申请列表失败：', error)
  }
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
  return texts[status] || '未知状态'
}

</script>

