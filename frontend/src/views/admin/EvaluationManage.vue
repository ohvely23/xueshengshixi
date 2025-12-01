<template>
  <div class="page-container">
    <el-card class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="评价类型">
          <el-select v-model="searchForm.evaluationType" clearable placeholder="选择类型" style="width: 180px">
            <el-option label="导师评价学生" :value="1" />
            <el-option label="学生评价导师" :value="2" />
            <el-option label="企业评价学生" :value="3" />
            <el-option label="学生评价企业" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <el-alert
        title="管理员权限"
        type="warning"
        description="管理员可以查看所有评价，并有权删除违规评价"
        :closable="false"
        style="margin-bottom: 20px"
      />
      
      <el-table :data="evaluationList">
        <el-table-column label="评价类型" width="150">
          <template #default="{ row }">
            <el-tag>{{ getEvaluationType(row.evaluationType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="evaluatorName" label="评价人" width="120" />
        <el-table-column prop="evaluatedName" label="被评价人" width="120" />
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column label="是否匿名" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isAnonymous ? 'warning' : 'info'">
              {{ row.isAnonymous ? '匿名' : '实名' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="deleteEvaluation(row)">
              删除
            </el-button>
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
import { getEvaluationList, deleteEvaluation as deleteEvaluationApi } from '@/api/evaluation'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/date'

const searchForm = reactive({
  evaluationType: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const evaluationList = ref([])

onMounted(() => {
  loadEvaluations()
})

const loadEvaluations = async () => {
  try {
    const res = await getEvaluationList({
      current: pagination.current,
      size: pagination.size,
      evaluationType: searchForm.evaluationType
    })
    evaluationList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载评价列表失败：', error)
  }
}

const getEvaluationType = (type) => {
  const types = {
    1: '导师评价学生',
    2: '学生评价导师',
    3: '企业评价学生',
    4: '学生评价企业'
  }
  return types[type]
}

const handleSearch = () => {
  pagination.current = 1
  loadEvaluations()
}

const handleReset = () => {
  searchForm.evaluationType = null
  handleSearch()
}

const deleteEvaluation = (row) => {
  ElMessageBox.confirm('确定要删除该评价吗？删除后不可恢复', '警告', {
    type: 'warning',
    confirmButtonText: '确定删除',
    cancelButtonText: '取消'
  }).then(async () => {
    try {
      await deleteEvaluationApi(row.id)
      ElMessage.success('评价已删除')
      loadEvaluations()
    } catch (error) {
      console.error('删除评价失败：', error)
    }
  }).catch(() => {})
}
</script>

