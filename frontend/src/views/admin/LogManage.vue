<template>
  <div class="page-container">
    <el-card>
      <el-table :data="logList">
        <el-table-column prop="operatorName" label="操作人" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="120" />
        <el-table-column prop="description" label="操作描述" />
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOperationLogList } from '@/api/log'
import { formatDateTime } from '@/utils/date'

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const logList = ref([])

onMounted(() => {
  loadLogs()
})

const loadLogs = async () => {
  try {
    const res = await getOperationLogList({
      current: pagination.current,
      size: pagination.size
    })
    logList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载操作日志失败：', error)
  }
}
</script>

