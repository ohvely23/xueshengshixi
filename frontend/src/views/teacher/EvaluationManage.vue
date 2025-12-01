<template>
  <div class="page-container">
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="我的评价" name="evaluator" />
        <el-tab-pane label="学生评价我" name="evaluated" />
      </el-tabs>
      
      <el-table :data="evaluationList">
        <el-table-column prop="evaluatorName" label="评价人" width="120" v-if="activeTab === 'evaluated'" />
        <el-table-column prop="evaluatedName" label="被评价人" width="120" v-if="activeTab === 'evaluator'" />
        <el-table-column label="评分" width="150">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled show-score />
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
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="loadEvaluations"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getEvaluationsByEvaluator, getEvaluationsByEvaluated } from '@/api/evaluation'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/date'

const userStore = useUserStore()

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const evaluationList = ref([])
const activeTab = ref('evaluator')

onMounted(() => {
  loadEvaluations()
})

const loadEvaluations = async () => {
  try {
    let res
    if (activeTab.value === 'evaluator') {
      // 我的评价（我评价学生的）
      res = await getEvaluationsByEvaluator(userStore.userInfo.userId, 1)
    } else {
      // 学生评价我的
      res = await getEvaluationsByEvaluated(userStore.userInfo.userId, 2)
    }
    evaluationList.value = res.data || []
    pagination.total = evaluationList.value.length
  } catch (error) {
    console.error('加载评价列表失败：', error)
  }
}

const handleTabChange = () => {
  pagination.current = 1
  loadEvaluations()
}
</script>

<style scoped lang="scss">
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
